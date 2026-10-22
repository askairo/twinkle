import test from 'node:test'
import assert from 'node:assert/strict'
import net from 'node:net'
import { database, requireFreePort, waitFor, localDependencies, redisPing } from '../lib/runtime.mjs'

// These tests use only ephemeral loopback sockets; no existing database is contacted.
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

test('Redis authentication failure is actionable and never echoes submitted secrets', async t => {
  const server = net.createServer(socket => socket.on('data', () => socket.end('-WRONGPASS invalid credentials\r\n')))
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve))
  t.after(() => new Promise(resolve => server.close(resolve)))
  const secret = 'synthetic-private-input'
  await assert.rejects(redisPing({ TWINKLE_REDIS_HOST: '127.0.0.1', TWINKLE_REDIS_PORT: server.address().port, TWINKLE_REDIS_PASSWORD: secret }), error => error.message.includes('authentication failed') && !error.message.includes(secret))
})
