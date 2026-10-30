#!/usr/bin/env node
import { promises as fs } from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { spawnSync } from 'node:child_process'
import { createHash } from 'node:crypto'
import { audit, configure, planProject, createProject } from './lib/scaffold.mjs'
import { settings, redisPing, database, localDependencies, startBackend, startFrontend, stop, waitFor, requireFreePort, localMinioPorts } from './lib/runtime.mjs'
import { toolInvocation as invocation, toolEnvironment, inspectToolchain, requireToolchain } from './lib/toolchain.mjs'
import { checkRuntime } from './lib/check.mjs'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const args = process.argv.slice(2)
const command = args.shift() || 'help'
const flags = new Map()
for (let index = 0; index < args.length; index++) {
  if (!args[index].startsWith('--')) throw new Error('Unexpected positional argument; use the documented options. Values are not printed.')
  const key = args[index].slice(2)
  const value = args[index + 1] && !args[index + 1].startsWith('--') ? args[++index] : true
  flags.set(key, value)
}

/** Spawn trusted tools; credentials remain environment-only. */
function run(tool, toolArgs, env = process.env, cwd = root) {
  const [executable, parameters] = invocation(tool, toolArgs)
  const result = spawnSync(executable, parameters, { cwd, env, stdio: 'inherit', windowsHide: true })
  if (result.error) throw new Error(`Cannot run ${tool}; install it and add it to PATH.`)
  if (result.status !== 0) throw new Error(`${tool} failed with exit ${result.status ?? 'unknown'}.`)
}

/**
 * Read settings without requiring configuration for offline builds; malformed existing files fail closed.
 * @return {Promise<object>} Private settings or inherited environment, never printed.
 */
async function optionalEnvironment() {
  try { return await settings(root) }
  catch (error) {
    try { await fs.access(path.join(root, '.twinkle/env.json')) }
    catch (missing) { if (missing.code === 'ENOENT') return { ...process.env }; throw error }
    throw error
  }
}

/** Report actual JDK/compiler/Maven versions without connecting to databases or printing raw tool output. */
async function doctor() {
  const env = toolEnvironment(await optionalEnvironment())
  const report = inspectToolchain(env)
  console.log(`Twinkle environment doctor · Node ${process.version} · target JDK 25 LTS / Maven 3.9.x`)
  for (const [name, result] of Object.entries(report.tools)) {
    console.log(`${name}: ${result.available ? result.version || 'unknown version' : 'MISSING'}${name === 'maven' ? `; JVM ${result.javaVersion || 'unknown'}` : ''}`)
  }
  let missing = !report.supported
  for (const message of report.problems) console.error(message)
  for (const [tool, parameters] of [['npm', ['--version']], ['docker', ['--version']]]) {
    const [executable, args] = invocation(tool, parameters)
    const result = spawnSync(executable, args, { env, encoding: 'utf8', timeout: 20_000, windowsHide: true })
    const available = !result.error && result.status === 0
    console.log(`${tool}: ${available ? 'available' : tool === 'docker' ? 'optional / not found (use existing services)' : 'MISSING'}`)
    if (!available && tool !== 'docker') missing = true
  }
  if (missing) process.exitCode = 1
  console.log('No database connections were made. Configure TWINKLE_JAVA_HOME locally; the system environment is never changed.')
}

/** Load local configuration, allowing environment variables to override non-repository secrets. */
async function environment() {
  return settings(root, typeof flags.get('database') === 'string' ? { TWINKLE_MYSQL_DATABASE: flags.get('database') } : {})
}

/** Discover latest B<N> and require it equals the highest V; fail closed when missing or lagged. */
async function requireAlignedInstallSnapshot() {
  const installDir = path.join(root, 'twinkle-admin/src/main/resources/db/install')
  const migrationDir = path.join(root, 'twinkle-admin/src/main/resources/db/migration')
  const snapshots = (await fs.readdir(installDir))
    .map(name => ({ name, version: Number(name.match(/^B(\d+)__.*\.sql$/)?.[1]) }))
    .filter(entry => Number.isFinite(entry.version))
  const migrations = (await fs.readdir(migrationDir))
    .map(name => Number(name.match(/^V(\d+)__.*\.sql$/)?.[1]))
    .filter(Number.isFinite)
  if (!snapshots.length) throw new Error('No complete install snapshot B<N>__*.sql found under db/install.')
  if (!migrations.length) throw new Error('No migration V<N>__*.sql found under db/migration.')
  const maxSnapshot = Math.max(...snapshots.map(entry => entry.version))
  const maxMigration = Math.max(...migrations)
  if (maxSnapshot !== maxMigration) {
    throw new Error(`Complete install snapshot B${maxSnapshot} must equal highest migration V${maxMigration}; open a matching B<N> and sync CLI/tests (including content hashes) before init.`)
  }
  const latest = snapshots.find(entry => entry.version === maxSnapshot)
  await fs.access(path.join(installDir, latest.name))
  return latest
}

/** Initialize only after dependency checks, then verify real database and engine readiness. */
async function initialize() {
  const env = requireToolchain(await environment(), { build: !flags.has('skip-build') })
  await requireAlignedInstallSnapshot()
  if (flags.has('local-deps')) await localDependencies(root, env)
  await redisPing(env)
  if (!['minio', 'ali'].includes(env.TWINKLE_STORAGE_PROVIDER)) throw new Error('Supported storage providers are minio and ali.')
  if (env.TWINKLE_STORAGE_PROVIDER === 'minio') await waitFor(`${env.TWINKLE_MINIO_ENDPOINT}/minio/health/live`, 5000)
  const db = await database(env, true, { expectedMysqlSeries: '9.7' })
  console.log(`MySQL ${db.version}; selected schema ${env.TWINKLE_MYSQL_DATABASE}. Other schemas are untouched.`)
  await db.connection.end()
  if (!flags.has('skip-build')) { await stop(root); run('mvn', ['clean', 'verify'], env) }
  await startBackend(root, env)
  return env
}

try {
  switch (command) {
    case 'doctor': await doctor(); break
    case 'check': {
      const allowed = new Set(['port', 'frontend-port', 'config', 'authenticated', 'no-frontend', 'help'])
      if ([...flags.keys()].some(key => !allowed.has(key))) throw new Error('Unsupported check option; use check --help. Values are not printed.')
      for (const key of ['authenticated', 'no-frontend', 'help']) if (flags.has(key) && flags.get(key) !== true) throw new Error('Check switches do not accept values; use check --help.')
      for (const key of ['port', 'frontend-port', 'config']) if (flags.has(key) && typeof flags.get(key) !== 'string') throw new Error('Check option requires a value; use check --help.')
      if (flags.has('help')) {
        console.log('check [--port 8080] [--frontend-port 5173] [--no-frontend] [--config <local-json>] [--authenticated]\nChecks existing loopback services only; no start/stop/CRUD. Default is anonymous; authenticated explicitly logs in and out and may write login audit records. Credentials are read locally, never from arguments. Authenticated port must match the configuration. Captcha/security settings are not changed.')
        break
      }
      let config
      if (flags.has('config')) {
        try {
          const local = JSON.parse((await fs.readFile(path.resolve(root, flags.get('config')), 'utf8')).replace(/^\uFEFF/, ''))
          if (!local || typeof local !== 'object' || Array.isArray(local)) throw new Error('Invalid configuration')
          config = { ...local, ...process.env }
        } catch { throw new Error('Check local JSON configuration is unavailable or invalid; content is not printed.') }
      } else config = await optionalEnvironment()
      const result = await checkRuntime(config, { port: flags.get('port'), frontendPort: flags.get('frontend-port'),
        noFrontend: flags.has('no-frontend'), authenticated: flags.has('authenticated') })
      for (const name of result.checks) console.log(`PASS ${name}`)
      console.log(`Runtime check passed: ${result.checks.length} checks; backend ${result.backendPort}; frontend ${result.frontendPort ?? 'not checked'}; authenticated=${result.authenticated}; business CRUD=false.`)
      break
    }
    case 'configure': {
      const result = await configure(root, { port: flags.get('port'), dbHost: flags.get('db-host'), dbPort: flags.get('db-port'), redisHost: flags.get('redis-host'), redisPort: flags.get('redis-port'), frontendPort: flags.get('frontend-port'), javaHome: flags.get('java-home') })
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
      if (Number(env.TWINKLE_MYSQL_PORT) === 3306) throw new Error('Docker development dependencies must not replace a database on3306. Choose a separate development port.')
      const minio = localMinioPorts(env)
      if (minio.endpoint.protocol !== 'http:') throw new Error('The local Compose template uses loopback HTTP; existing TLS services must be managed separately.')
      for (const port of [env.TWINKLE_MYSQL_PORT, env.TWINKLE_REDIS_PORT, minio.apiPort, minio.consolePort]) await requireFreePort(port)
      const project = `twinkle-dev-${createHash('sha256').update(root).digest('hex').slice(0, 10)}`
      run('docker', ['compose', '-p', project, '-f', 'compose.yml', 'up', '-d', '--wait'], {
        ...env, TWINKLE_MINIO_PORT: String(minio.apiPort), TWINKLE_MINIO_CONSOLE_PORT: String(minio.consolePort),
      })
      await waitFor(`${minio.endpoint.origin}/minio/health/live`, 60_000)
      break
    }
    case 'build':
      console.log('Clean verification and packaging. Runtime database initialization is a separate acceptance gate.')
      run('mvn', ['clean', 'verify'], requireToolchain(await optionalEnvironment()))
      break
    case 'test':
      run('mvn', ['test'], requireToolchain(await optionalEnvironment()))
      break
    case 'integration':
      console.log('Explicit compatibility integration tests; only guarded local verification schemas are accepted.')
      run('mvn', ['clean', 'verify', '-Pcompatibility-it'], requireToolchain(await environment()))
      break
    case 'deps-local':
      await localDependencies(root, await environment())
      console.log('Local dependencies ready; no system services or remote machines were modified.')
      break
    case 'init':
      await initialize()
      console.log('Twinkle initialization verified. Administrator credentials remain in .twinkle/env.json.')
      break
    case 'start': {
      const env = requireToolchain(await environment(), { build: false })
      const selected = await database(env, false, { expectedMysqlSeries: '9.7' })
      await selected.connection.end()
      await startBackend(root, env)
      break
    }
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
      console.log('Twinkle scaffold\n\nCommands: doctor | configure | check | audit | deps | deps-local | build | test | integration | init | start | frontend | up | stop\ncreate --name my-app --package com.example.app --target <new-path> [--dry-run]\n\nConfiguration: configure [--java-home <JDK25>] [--port 8080] [--frontend-port 5173] [--db-port 13306] [--redis-port 16379]\nNo reset command is provided. Existing databases and configuration are never deleted.')
  }
} catch (error) {
  console.error(`[Twinkle] ${error.message}`)
  process.exitCode = 1
}
