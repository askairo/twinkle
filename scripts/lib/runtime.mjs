import { promises as fs, openSync, closeSync } from 'node:fs'
import path from 'node:path'
import net from 'node:net'
import { spawn, spawnSync } from 'node:child_process'

export const delay = ms => new Promise(resolve => setTimeout(resolve, ms))

/** Read only ignored local credentials; environment variables override local values. */
export async function settings(root, overrides = {}) {
  let config
  try { config = JSON.parse((await fs.readFile(path.join(root, '.twinkle/env.json'), 'utf8')).replace(/^\uFEFF/, '')) }
  catch { throw new Error('Local configuration is missing or invalid. Run configure or repair .twinkle/env.json locally; credential values are not printed.') }
  return { ...config, ...process.env, ...overrides }
}

/** Check local dependency reachability without logging their authentication material. */
export async function redisPing(config) {
  return new Promise((resolve, reject) => {
    const socket = net.createConnection({ host: config.TWINKLE_REDIS_HOST, port: Number(config.TWINKLE_REDIS_PORT) })
    const encode = values => `*${values.length}\r\n${values.map(value => `$${Buffer.byteLength(String(value))}\r\n${value}\r\n`).join('')}`
    let received = ''
    const finish = error => { socket.destroy(); error ? reject(error) : resolve(true) }
    socket.setTimeout(4000, () => finish(new Error('Redis connection timed out.')))
    socket.on('error', () => finish(new Error('Redis is not reachable; start the isolated dependency first.')))
    socket.on('connect', () => socket.write((config.TWINKLE_REDIS_PASSWORD ? encode(['AUTH', config.TWINKLE_REDIS_PASSWORD]) : '') + encode(['PING'])))
    socket.on('data', data => {
      received += data.toString()
      if (received.startsWith('-') || received.includes('\r\n-')) finish(new Error('Redis authentication failed; existing data and configuration were not changed.'))
      else if (received.includes('+PONG\r\n')) finish()
    })
  })
}

/** Connect only to the configured schema; refuse to adopt an unrelated non-Flyway database. */
export async function database(config, create = false) {
  const name = config.TWINKLE_MYSQL_DATABASE
  if (!/^[a-z][a-z0-9_]{0,63}$/.test(name)) throw new Error('Invalid MySQL schema name.')
  const { default: mysql } = await import('mysql2/promise')
  const connection = await mysql.createConnection({
    host: config.TWINKLE_MYSQL_HOST, port: Number(config.TWINKLE_MYSQL_PORT),
    user: config.TWINKLE_MYSQL_USER, password: config.TWINKLE_MYSQL_PASSWORD,
    connectTimeout: 5000, charset: 'utf8mb4',
  })
  try {
    const [version] = await connection.query('SELECT VERSION() AS version')
    if (create) await connection.query(`CREATE DATABASE IF NOT EXISTS \`${name}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`)
    const [tables] = await connection.execute('SELECT TABLE_NAME AS name FROM information_schema.TABLES WHERE TABLE_SCHEMA=?', [name])
    if (create && tables.length && !tables.some(table => table.name === 'flyway_schema_history')) {
      throw new Error('The selected schema already contains unmanaged tables. Initialization refuses to overwrite or baseline them.')
    }
    await connection.query(`USE \`${name}\``)
    return { connection, version: version[0].version, tables: tables.map(table => table.name) }
  } catch (error) { await connection.end(); throw error }
}

/** Start a detached owned process; credentials are environment-only, not command line arguments. */
export async function launch(root, name, executable, args, env, cwd = root) {
  const directory = path.join(root, '.twinkle')
  await fs.mkdir(directory, { recursive: true })
  const stdout = openSync(path.join(directory, `${name}.log`), 'a')
  const stderr = openSync(path.join(directory, `${name}-error.log`), 'a')
  try {
    const child = spawn(executable, args, { cwd, env, detached: true, stdio: ['ignore', stdout, stderr], windowsHide: true })
    await new Promise((resolve, reject) => { child.once('spawn', resolve); child.once('error', reject) })
    child.unref()
    return child.pid
  } finally { closeSync(stdout); closeSync(stderr) }
}

/** Check the process identity before terminating only a Twinkle-owned process. */
async function ownsProcess(runtime) {
  if (!Number.isInteger(runtime.pid) || runtime.pid <= 0 || !runtime.identity) return false
  try {
    let command = ''
    if (process.platform === 'win32') {
      const result = spawnSync('powershell.exe', ['-NoProfile', '-Command', `(Get-CimInstance Win32_Process -Filter 'ProcessId=${runtime.pid}').CommandLine`], { encoding: 'utf8' })
      command = result.stdout || ''
    } else {
      const result = spawnSync('ps', ['-p', String(runtime.pid), '-o', 'args='], { encoding: 'utf8' })
      command = result.stdout || ''
    }
    const normalize = value => value.replaceAll('\\', '/').toLowerCase()
    return normalize(command).includes(normalize(runtime.identity))
  } catch { return false }
}

/** Stop only an identity-checked backend/frontend started by this workspace. */
export async function stop(root, name = 'backend') {
  const filename = path.join(root, `.twinkle/${name}-runtime.json`)
  let runtime
  try { runtime = JSON.parse(await fs.readFile(filename, 'utf8')) } catch { return false }
  if (await ownsProcess(runtime)) {
    process.kill(runtime.pid)
    for (let n = 0; n < 40; n++) {
      try { process.kill(runtime.pid, 0); await delay(250) } catch { break }
    }
  }
  await fs.rm(filename, { force: true })
  return true
}

/** Poll HTTP health without swallowing failure or claiming startup success prematurely. */
export async function waitFor(url, timeoutMs = 120_000, jsonHealth = false, alive) {
  const end = Date.now() + timeoutMs
  while (Date.now() < end) {
    if (alive && !await alive()) throw new Error('Twinkle process exited before readiness. Inspect .twinkle/backend.log; another service is not accepted as success.')
    try {
      const response = await fetch(url, { signal: AbortSignal.timeout(3000) })
      if (response.ok && (!jsonHealth || (await response.json()).status === 'UP')) return
    } catch { /* retry until deadline */ }
    await delay(700)
  }
  throw new Error(`Service did not become healthy: ${new URL(url).origin}. Check .twinkle/*-error.log and backend.log.`)
}

/** Start installed local Redis/MinIO binaries; never install services or change remote machines. */
export async function localDependencies(root, config) {
  const local = host => host === '127.0.0.1' || host === 'localhost'
  if (!local(config.TWINKLE_REDIS_HOST)) throw new Error('deps-local only manages loopback dependencies.')
  try { await redisPing(config) } catch {
    const redis = config.TWINKLE_REDIS_COMMAND
    if (!redis) throw new Error('Set TWINKLE_REDIS_COMMAND locally to an installed redis-server binary, or use Docker Compose.')
    const filename = path.join(root, '.twinkle/redis.conf')
    const directory = path.join(root, '.twinkle').replaceAll('\\', '/')
    await fs.writeFile(filename, `bind 127.0.0.1\nport ${Number(config.TWINKLE_REDIS_PORT)}\nrequirepass ${JSON.stringify(config.TWINKLE_REDIS_PASSWORD)}\ndir ${JSON.stringify(directory)}\nappendonly no\n`, { mode: 0o600 })
    const pid = await launch(root, 'redis', redis, [filename], config)
    await fs.writeFile(path.join(root, '.twinkle/redis-runtime.json'), JSON.stringify({ pid, identity: filename }))
    await delay(1000)
    await redisPing(config)
  }
  const endpoint = new URL(config.TWINKLE_MINIO_ENDPOINT)
  if (!local(endpoint.hostname)) throw new Error('deps-local never manages a remote MinIO server.')
  let running = false
  try { running = (await fetch(`${endpoint.origin}/minio/health/live`, { signal: AbortSignal.timeout(2000) })).ok } catch { /* start below */ }
  if (!running) {
    const binary = config.TWINKLE_MINIO_COMMAND || path.join(root, '.twinkle/bin', process.platform === 'win32' ? 'minio.exe' : 'minio')
    await fs.access(binary).catch(() => { throw new Error('MinIO binary not found. Set TWINKLE_MINIO_COMMAND locally, or use Docker Compose. No untrusted binary is downloaded automatically.') })
    const directory = path.join(root, '.twinkle/minio-data')
    await fs.mkdir(directory, { recursive: true })
    const pid = await launch(root, 'minio', binary, ['server', directory, '--address', `127.0.0.1:${endpoint.port || 19000}`, '--console-address', '127.0.0.1:19001'], {
      ...config, MINIO_ROOT_USER: config.TWINKLE_MINIO_ACCESS_KEY, MINIO_ROOT_PASSWORD: config.TWINKLE_MINIO_SECRET_KEY,
    })
    await fs.writeFile(path.join(root, '.twinkle/minio-runtime.json'), JSON.stringify({ pid, identity: directory }))
  }
  await waitFor(`${endpoint.origin}/minio/health/live`, 60_000)
}

/** Refuse occupied ports instead of mistaking another application's health for Twinkle readiness. */
export async function requireFreePort(port) {
  if (!Number.isInteger(Number(port)) || Number(port) < 1 || Number(port) > 65535) throw new Error('Invalid backend port.')
  await new Promise((resolve, reject) => {
    const server = net.createServer()
    server.once('error', () => reject(new Error(`Port ${port} is occupied; configure another TWINKLE_PORT. No existing process was stopped.`)))
    server.listen(Number(port), '127.0.0.1', () => server.close(resolve))
  })
}

/** Start the packaged backend and wait for Flyway, administrator and workflow readiness. */
export async function startBackend(root, config) {
  const filename = path.join(root, '.twinkle/backend-runtime.json')
  let previous
  try { previous = JSON.parse(await fs.readFile(filename, 'utf8')) } catch { /* first start */ }
  if (previous && await ownsProcess(previous)) {
    if (previous.database !== config.TWINKLE_MYSQL_DATABASE || previous.port !== Number(config.TWINKLE_PORT)) {
      throw new Error('A different Twinkle instance is running. Stop it explicitly before changing schema or port.')
    }
  } else {
    await requireFreePort(config.TWINKLE_PORT)
    const jar = path.join(root, 'twinkle-admin/target/twinkle-admin.jar')
    await fs.access(jar).catch(() => { throw new Error('Backend artifact missing. Run build first.') })
    const java = config.TWINKLE_JAVA_COMMAND || (config.JAVA_HOME ? path.join(config.JAVA_HOME, 'bin', process.platform === 'win32' ? 'java.exe' : 'java') : 'java')
    const pid = await launch(root, 'backend', java, ['-jar', jar, '--spring.profiles.active=scaffold'], { ...config, TWINKLE_BOOTSTRAP_ENABLED: 'true' })
    await fs.writeFile(filename, JSON.stringify({ pid, identity: jar, database: config.TWINKLE_MYSQL_DATABASE, port: Number(config.TWINKLE_PORT) }, null, 2))
    console.log(`Twinkle backend started: PID ${pid}, port ${config.TWINKLE_PORT}. Waiting for verified readiness.`)
  }
  const runtime = JSON.parse(await fs.readFile(filename, 'utf8'))
  const alive = async () => {
    try { process.kill(runtime.pid, 0); return true } catch { return false }
  }
  await waitFor(`http://127.0.0.1:${config.TWINKLE_PORT}/actuator/health`, 120_000, true, alive)
  const end = Date.now() + 30_000
  while (Date.now() < end) {
    if (!await alive()) throw new Error('Backend exited during initialization. Inspect backend.log.')
    const db = await database(config)
    try {
      const [users] = await db.connection.query('SELECT COUNT(*) AS n FROM sys_user WHERE user_id=1 AND del_flag=\'0\'')
      const [flows] = await db.connection.query("SELECT COUNT(*) AS n FROM ACT_RE_PROCDEF WHERE KEY_='twinkleApplication'")
      const [history] = await db.connection.query('SELECT version,success FROM flyway_schema_history ORDER BY installed_rank')
      if (users[0].n === 1 && flows[0].n >= 1 && history.length && history.every(row => row.success === 1)) {
        const result = { database: config.TWINKLE_MYSQL_DATABASE, mysqlVersion: db.version, tables: db.tables.length, migrations: history.map(row => row.version), port: Number(config.TWINKLE_PORT), verifiedAt: new Date().toISOString() }
        await fs.writeFile(path.join(root, '.twinkle/initialization.json'), JSON.stringify(result, null, 2))
        console.log(`Verified: ${result.tables} tables, Flyway, administrator and Activiti definition ready.`)
        return result
      }
    } catch (error) {
      if (error.code !== 'ER_NO_SUCH_TABLE') throw error
    } finally { await db.connection.end() }
    await delay(600)
  }
  throw new Error('HTTP is up but account/workflow initialization is incomplete; inspect backend.log.')
}

/** Start a real Vite frontend pointing at this backend, not a mock API. */
export async function startFrontend(root, config) {
  const frontend = config.TWINKLE_FRONTEND_DIR || path.resolve(root, '../twinkle-vue')
  const identity = path.join(frontend, 'node_modules/vite/bin/vite.js')
  try { await fs.access(identity) } catch {
    await fs.access(path.join(frontend, 'package-lock.json')).catch(() => { throw new Error('Twinkle Vue workspace or lockfile is missing. Set TWINKLE_FRONTEND_DIR locally.') })
    console.log('Installing locked Twinkle Vue project dependencies (no system software installation).')
    const executable = process.platform === 'win32' ? process.env.ComSpec || 'cmd.exe' : 'npm'
    const args = process.platform === 'win32' ? ['/d', '/s', '/c', 'npm.cmd ci --no-audit --no-fund'] : ['ci', '--no-audit', '--no-fund']
    const result = spawnSync(executable, args, { cwd: frontend, env: process.env, stdio: 'inherit', windowsHide: true })
    if (result.error || result.status !== 0) throw new Error('Twinkle Vue dependency installation failed. No success was reported; fix npm connectivity and run up again.')
    await fs.access(identity)
  }
  const filename = path.join(root, '.twinkle/frontend-runtime.json')
  let previous
  try { previous = JSON.parse(await fs.readFile(filename, 'utf8')) } catch { /* first start */ }
  if (previous && (previous.backendPort !== Number(config.TWINKLE_PORT) || previous.identity !== identity)) {
    await stop(root, 'frontend'); previous = undefined
  }
  if (!previous || !await ownsProcess(previous)) {
    await requireFreePort(5173)
    const pid = await launch(root, 'frontend', process.execPath, [identity, '--host', '127.0.0.1', '--port', '5173'], {
      ...process.env, TWINKLE_API_TARGET: `http://127.0.0.1:${config.TWINKLE_PORT}`,
    }, frontend)
    await fs.writeFile(filename, JSON.stringify({ pid, identity, port: 5173, backendPort: Number(config.TWINKLE_PORT) }))
    console.log(`Twinkle Vue started: PID ${pid}, http://127.0.0.1:5173`)
  }
  const runtime = JSON.parse(await fs.readFile(filename, 'utf8'))
  await waitFor('http://127.0.0.1:5173', 30_000, false, async () => {
    try { process.kill(runtime.pid, 0); return true } catch { return false }
  })
}
