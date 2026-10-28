import test from 'node:test'
import assert from 'node:assert/strict'
import net from 'node:net'
import os from 'node:os'
import path from 'node:path'
import { promises as fs } from 'node:fs'
import { database, requireFreePort, waitFor, localDependencies, redisPing, startFrontend, stop, requireMysqlSeries, localMinioPorts, prepareRedisConfig } from '../lib/runtime.mjs'

// These tests use only temporary fixtures and ephemeral loopback sockets; no existing database is contacted.
test('development database policy rejects old or different servers without a connection or schema write', () => {
  assert.doesNotThrow(() => requireMysqlSeries('9.7.4'))
  assert.doesNotThrow(() => requireMysqlSeries('9.7.5-commercial'))
  for (const version of ['5.7.31-log', '8.4.13', '9.0.0', '26.10.0', '9.7.4-MariaDB']) {
    assert.throws(() => requireMysqlSeries(version), /no schema was created/)
  }
})
test('invalid frontend ports fail before accessing files or stopping an owned process', async () => {
  await assert.rejects(startFrontend('.', { TWINKLE_FRONTEND_PORT: 'invalid' }), /Invalid frontend port/)
})

test('isolated frontend port is honored, reused and never receives backend configuration', async t => {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'twinkle-front-port-'))
  // Windows may release the stopped fixture's cwd slightly after process exit; retry only this owned temp tree.
  t.after(async () => { await stop(root, 'frontend'); await fs.rm(root, { recursive: true, force: true, maxRetries: 6, retryDelay: 200 }) })
  const frontend = path.join(root, 'frontend')
  const identity = path.join(frontend, 'node_modules/vite/bin/vite.js')
  await fs.mkdir(path.dirname(identity), { recursive: true })
  await fs.writeFile(identity, `const http=require('node:http'); const port=Number(process.argv[process.argv.indexOf('--port')+1]); http.createServer((req,res)=>{res.setHeader('Content-Type','application/json');res.end(JSON.stringify({target:process.env.TWINKLE_API_TARGET,secretInherited:process.env.TWINKLE_PRIVATE_TEST_VALUE!==undefined}));}).listen(port,'127.0.0.1');`)
  const reservation = net.createServer()
  await new Promise(resolve => reservation.listen(0, '127.0.0.1', resolve))
  const port = reservation.address().port
  await new Promise(resolve => reservation.close(resolve))
  const config = { TWINKLE_FRONTEND_DIR: frontend, TWINKLE_FRONTEND_PORT: String(port), TWINKLE_PORT: '18141', TWINKLE_PRIVATE_TEST_VALUE: 'synthetic-backend-only' }
  await startFrontend(root, config)
  const first = JSON.parse(await fs.readFile(path.join(root, '.twinkle/frontend-runtime.json'), 'utf8'))
  assert.equal(first.port, port)
  const response = await fetch(`http://127.0.0.1:${port}`).then(value => value.json())
  assert.equal(response.target, 'http://127.0.0.1:18141')
  assert.equal(response.secretInherited, false)
  await startFrontend(root, config)
  const second = JSON.parse(await fs.readFile(path.join(root, '.twinkle/frontend-runtime.json'), 'utf8'))
  assert.equal(first.pid, second.pid)
})
test('rejects unsafe schema identifiers before opening a connection', async () => {
  await assert.rejects(database({ TWINKLE_MYSQL_DATABASE: 'app;drop' }, true), /Invalid MySQL schema/)
})

test('refuses occupied ports without stopping or accepting the other service', async t => {
  const server = net.createServer()
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve))
  t.after(() => new Promise(resolve => server.close(resolve)))
  const port = server.address().port
  await assert.rejects(requireFreePort(port), /occupied/)
  assert.equal(server.listening, true)
  await assert.rejects(requireFreePort('invalid'), /Invalid backend port/)
})

test('readiness rejects a dead owned process even if an HTTP service might be healthy', async () => {
  await assert.rejects(waitFor('http://127.0.0.1:1', 50, true, async () => false), /process exited/)
})

test('local dependency management never modifies a remote host', async () => {
  await assert.rejects(localDependencies('.', { TWINKLE_REDIS_HOST: 'example.org' }), /loopback/)
})

test('owned Redis configuration is created once and compatible local edits remain byte-identical', async t => {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'twinkle-redis-config-'))
  t.after(() => fs.rm(root, { recursive: true, force: true }))
  const config = { TWINKLE_REDIS_PORT: '17381', TWINKLE_REDIS_PASSWORD: 'fixture' }
  const filename = await prepareRedisConfig(root, config)
  const content = (await fs.readFile(filename, 'utf8')).replace('appendonly no', 'appendonly yes') + 'save ""\n'
  await fs.writeFile(filename, content)
  assert.equal(await prepareRedisConfig(root, config), filename)
  assert.equal(await fs.readFile(filename, 'utf8'), content)
  await assert.rejects(prepareRedisConfig(root, { ...config, TWINKLE_REDIS_PORT: '17382' }), /was preserved/)
  assert.equal(await fs.readFile(filename, 'utf8'), content)
})

test('local dependency auth failure cannot overwrite an existing Redis configuration or replace its process', async t => {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'twinkle-deps-'))
  t.after(() => fs.rm(root, { recursive: true, force: true }))
  await fs.mkdir(path.join(root, '.twinkle'))
  const filename = path.join(root, '.twinkle/redis.conf')
  await fs.writeFile(filename, 'preserve-existing-config')
  const server = net.createServer(socket => socket.on('data', () => socket.end('-WRONGPASS synthetic denial\r\n')))
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve))
  t.after(() => new Promise(resolve => server.close(resolve)))
  await assert.rejects(localDependencies(root, { TWINKLE_REDIS_HOST: '127.0.0.1', TWINKLE_REDIS_PORT: server.address().port,
    TWINKLE_REDIS_PASSWORD: 'synthetic', TWINKLE_REDIS_COMMAND: process.execPath, TWINKLE_MINIO_ENDPOINT: 'http://127.0.0.1:19000' }), /occupied/)
  assert.equal(await fs.readFile(filename, 'utf8'), 'preserve-existing-config')
  assert.equal(server.listening, true)
})

test('local MinIO derives a separate console port and rejects collisions, remote hosts and URL credentials', () => {
  const derived = localMinioPorts({ TWINKLE_MINIO_ENDPOINT: 'http://127.0.0.1:19104' })
  assert.equal(derived.apiPort, 19104)
  assert.equal(derived.consolePort, 19105)
  assert.throws(() => localMinioPorts({ TWINKLE_MINIO_ENDPOINT: 'http://127.0.0.1:19104', TWINKLE_MINIO_CONSOLE_PORT: 19104 }), /distinct/)
  assert.throws(() => localMinioPorts({ TWINKLE_MINIO_ENDPOINT: 'http://example.org:9000' }), /loopback/)
  const endpoint = new URL('http://127.0.0.1:19104'); endpoint.username = 'fixture-user'; endpoint.password = 'synthetic'
  assert.throws(() => localMinioPorts({ TWINKLE_MINIO_ENDPOINT: endpoint.href }), /credential-free/)
})

test('Redis authentication failure is actionable and never echoes submitted secrets', async t => {
  const server = net.createServer(socket => socket.on('data', () => socket.end('-WRONGPASS invalid credentials\r\n')))
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve))
  t.after(() => new Promise(resolve => server.close(resolve)))
  const secret = 'synthetic-private-input'
  await assert.rejects(redisPing({ TWINKLE_REDIS_HOST: '127.0.0.1', TWINKLE_REDIS_PORT: server.address().port, TWINKLE_REDIS_PASSWORD: secret }), error => error.message.includes('authentication failed') && !error.message.includes(secret))
})
