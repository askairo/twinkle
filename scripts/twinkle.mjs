#!/usr/bin/env node
import { promises as fs } from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { spawnSync } from 'node:child_process'
import { audit, configure, planProject, createProject } from './lib/scaffold.mjs'
import { settings, redisPing, database, localDependencies, startBackend, startFrontend, stop, waitFor } from './lib/runtime.mjs'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const args = process.argv.slice(2)
const command = args.shift() || 'help'
const flags = new Map()
for (let index = 0; index < args.length; index++) {
  if (!args[index].startsWith('--')) throw new Error(`Unexpected argument: ${args[index]}`)
  const key = args[index].slice(2)
  const value = args[index + 1] && !args[index + 1].startsWith('--') ? args[++index] : true
  flags.set(key, value)
}

/** Invoke fixed Windows command scripts without shell:true or user-controlled shell syntax. */
function invocation(tool, parameters) {
  if (process.platform !== 'win32' || !['mvn', 'npm'].includes(tool)) return [tool, parameters]
  if (parameters.some(value => !/^[a-zA-Z0-9_=.,:/-]+$/.test(value))) throw new Error('Unsafe tool arguments were rejected.')
  return [process.env.ComSpec || 'cmd.exe', ['/d', '/s', '/c', [`${tool}.cmd`, ...parameters].join(' ')]]
}

/** Spawn trusted tools; credentials remain environment-only. */
function run(tool, toolArgs, env = process.env, cwd = root) {
  const [executable, parameters] = invocation(tool, toolArgs)
  const result = spawnSync(executable, parameters, { cwd, env, stdio: 'inherit', windowsHide: true })
  if (result.error) throw new Error(`Cannot run ${tool}; install it and add it to PATH.`)
  if (result.status !== 0) throw new Error(`${tool} failed with exit ${result.status ?? 'unknown'}.`)
}

/** Report tool availability without connecting to databases or printing environment secrets. */
function doctor() {
  let missing = false
  console.log(`Twinkle environment doctor · Node ${process.version}`)
  const major = Number(process.versions.node.split('.')[0])
  if (major < 22) { console.error('Use Node 22.12+ or Node 24 LTS.'); missing = true }
  for (const [tool, parameters] of [['java', ['-version']], ['mvn', ['-version']], ['npm', ['--version']], ['docker', ['--version']]]) {
    const [executable, args] = invocation(tool, parameters)
    const result = spawnSync(executable, args, { encoding: 'utf8', windowsHide: true })
    const available = !result.error && result.status === 0
    console.log(`${tool}: ${available ? 'available' : tool === 'docker' ? 'optional / not found (use existing services)' : 'MISSING'}`)
    if (!available && tool !== 'docker') missing = true
    if (available && tool === 'mvn') {
      const version = `${result.stdout || ''}\n${result.stderr || ''}`.match(/Java version:\s*([^,\r\n]+)/i)?.[1]
      if (version) console.log(`Maven JVM: ${version} (target: Java 17)`)
      if (version && Number(version.split('.')[0]) < 17) missing = true
    }
  }
  if (missing) process.exitCode = 1
  console.log('No database connections were made. Run configure, then review .twinkle/env.json locally.')
}

/** Load local configuration, allowing environment variables to override non-repository secrets. */
async function environment() {
  return settings(root, typeof flags.get('database') === 'string' ? { TWINKLE_MYSQL_DATABASE: flags.get('database') } : {})
}

/** Initialize only after dependency checks, then verify real database and engine readiness. */
async function initialize() {
  const env = await environment()
  await fs.access(path.join(root, 'twinkle-admin/src/main/resources/db/migration/V1__twinkle_foundation.sql'))
  if (flags.has('local-deps')) await localDependencies(root, env)
  await redisPing(env)
  if (!['minio', 'ali'].includes(env.TWINKLE_STORAGE_PROVIDER)) throw new Error('Supported storage providers are minio and ali.')
  if (env.TWINKLE_STORAGE_PROVIDER === 'minio') await waitFor(`${env.TWINKLE_MINIO_ENDPOINT}/minio/health/live`, 5000)
  const db = await database(env, true)
  console.log(`MySQL ${db.version}; selected schema ${env.TWINKLE_MYSQL_DATABASE}. Other schemas are untouched.`)
  await db.connection.end()
  if (!flags.has('skip-build')) { await stop(root); run('mvn', ['clean', 'verify'], env) }
  await startBackend(root, env)
  return env
}

try {
  switch (command) {
    case 'doctor': doctor(); break
    case 'configure': {
      const result = await configure(root, { port: flags.get('port'), dbHost: flags.get('db-host'), dbPort: flags.get('db-port'), redisHost: flags.get('redis-host'), redisPort: flags.get('redis-port') })
      console.log(result.created ? 'Created .twinkle/env.json with random local secrets. Review locally; do not share or commit.' : 'Existing .twinkle/env.json preserved; no values were changed.')
      console.log('On Windows, restrict the .twinkle directory ACL to your account. Never put credentials in CLI arguments.')
      break
    }
    case 'audit': {
      const findings = await audit(root)
      for (const finding of findings) console.log(`${finding.rule}: ${finding.file}`)
      console.log(`Twinkle template audit: ${findings.length} findings (values redacted).`)
      if (findings.length) process.exitCode = 1
      break
    }
    case 'deps': {
      const env = await environment()
      if (env.TWINKLE_MYSQL_USER === 'root') throw new Error('This configuration targets an existing MySQL administrator connection. Use deps-local; Docker will not replace the existing database.')
      if (![env.TWINKLE_MYSQL_HOST, env.TWINKLE_REDIS_HOST].every(host => host === '127.0.0.1' || host === 'localhost')) throw new Error('Docker dependencies require local hosts; external services must be managed separately.')
      run('docker', ['compose', '-p', 'twinkle-dev', '-f', 'compose.yml', 'up', '-d', '--wait'], env)
      await waitFor(`${env.TWINKLE_MINIO_ENDPOINT}/minio/health/live`, 60_000)
      break
    }
    case 'build':
      console.log('Clean verification and packaging. Runtime database initialization is a separate acceptance gate.')
      run('mvn', ['clean', 'verify'])
      break
    case 'test':
      run('mvn', ['test'])
      break
    case 'deps-local':
      await localDependencies(root, await environment())
      console.log('Local dependencies ready; no system services or remote machines were modified.')
      break
    case 'init':
      await initialize()
      console.log('Twinkle initialization verified. Administrator credentials remain in .twinkle/env.json.')
      break
    case 'start':
      await startBackend(root, await environment())
      break
    case 'frontend':
      await startFrontend(root, await environment())
      break
    case 'up':
      await startFrontend(root, await initialize())
      console.log('Twinkle backend and frontend are ready.')
      break
    case 'stop':
      await stop(root, 'frontend'); await stop(root, 'backend')
      console.log('Stopped identity-checked Twinkle application processes; databases and dependencies were retained.')
      break
    case 'create': {
      if (typeof flags.get('name') !== 'string' || typeof flags.get('package') !== 'string' || typeof flags.get('target') !== 'string') throw new Error('create requires --name, --package and --target.')
      const plan = await planProject(root, flags.get('target'), flags.get('name'), flags.get('package'))
      if (flags.has('dry-run')) console.log(`Dry-run: ${plan.files.length} files planned; nothing written. Run audit before generation.`)
      else console.log(`Created ${await createProject(plan)} files. Configure local secrets before use.`)
      break
    }
    default:
      console.log('Twinkle scaffold\n\nCommands: doctor | configure | audit | deps | deps-local | build | test | init | start | frontend | up | stop\ncreate --name my-app --package com.example.app --target <new-path> [--dry-run]\n\nConfiguration: configure [--port 8080] [--db-port 13306] [--redis-port 16379]\nNo reset command is provided. Existing databases and configuration are never deleted.')
  }
} catch (error) {
  console.error(`[Twinkle] ${error.message}`)
  process.exitCode = 1
}
