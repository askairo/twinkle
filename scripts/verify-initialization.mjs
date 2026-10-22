import assert from 'node:assert/strict'
import { readFile, writeFile } from 'node:fs/promises'
import { createHash } from 'node:crypto'
import { spawnSync } from 'node:child_process'
import path from 'node:path'
import { settings, database } from './lib/runtime.mjs'

const root = path.resolve(import.meta.dirname, '..')
const runtimeFile = path.join(root, '.twinkle/backend-runtime.json')
const beforeRuntime = JSON.parse(await readFile(runtimeFile, 'utf8'))
const config = await settings(root, { TWINKLE_MYSQL_DATABASE: beforeRuntime.database })
const originalConfiguration = await readFile(path.join(root, '.twinkle/env.json'), 'utf8')
const stableTables = ['sys_user', 'sys_dept', 'sys_role', 'sys_menu', 'sys_dict_type', 'sys_dict_data', 'sys_config', 'ACT_RE_PROCDEF']
async function snapshot() {
  const db = await database(config)
  try {
    const counts = {}
    for (const table of stableTables) counts[table] = (await db.connection.query(`SELECT COUNT(*) AS n FROM \`${table}\``))[0][0].n
    const [users] = await db.connection.query('SELECT password FROM sys_user WHERE user_id=1')
    return { counts, fingerprint: createHash('sha256').update(users[0].password).digest('hex') }
  } finally { await db.connection.end() }
}
const before = await snapshot()
const repeated = spawnSync(process.execPath, ['scripts/twinkle.mjs', 'up', '--database', beforeRuntime.database, '--skip-build'], { cwd: root, env: config, stdio: 'inherit' })
assert.equal(repeated.status, 0, 'Repeated initialization failed')
const after = await snapshot()
assert.deepEqual(after.counts, before.counts, 'Repeated initialization duplicated or removed foundation data')
assert.ok(after.fingerprint === before.fingerprint, 'Repeated initialization changed the existing administrator password')
assert.equal(JSON.parse(await readFile(runtimeFile, 'utf8')).pid, beforeRuntime.pid, 'Repeated initialization spawned another backend')
assert.ok(await readFile(path.join(root, '.twinkle/env.json'), 'utf8') === originalConfiguration, 'Local configuration changed unexpectedly')
const invalid = spawnSync(process.execPath, ['scripts/twinkle.mjs', 'configure', '--db-port', 'invalid'], { cwd: root, env: config, encoding: 'utf8' })
assert.notEqual(invalid.status, 0, 'Invalid configuration input was accepted')
assert.ok(await readFile(path.join(root, '.twinkle/env.json'), 'utf8') === originalConfiguration, 'Invalid input modified the existing configuration')
const result = { database: beforeRuntime.database, verifiedAt: new Date().toISOString(), counts: after.counts, existingPasswordPreserved: true, existingProcessPreserved: true, configurationPreserved: true, invalidInputRejected: true }
await writeFile(path.join(root, '.twinkle/idempotence-result.json'), JSON.stringify(result, null, 2))
console.log('PASS repeated initialization: stable data, existing administrator, same process, unchanged local configuration and safe failure.')
