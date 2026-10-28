import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs/promises'
import path from 'node:path'
import { spawnSync } from 'node:child_process'
import { listFiles } from '../lib/scaffold.mjs'

const root = path.resolve(import.meta.dirname, '../..')
const migrationDir = 'twinkle-admin/src/main/resources/db/migration'

test('runtime module graph and shippable files exclude business generation', async () => {
  for (const relative of ['pom.xml', 'twinkle-admin/pom.xml']) {
    const text = await fs.readFile(path.join(root, relative), 'utf8')
    assert.doesNotMatch(text, /twinkle-generator|velocity-engine-core|velocity\.version/)
  }
  const files = (await listFiles(root)).map(file => file.replaceAll('\\', '/'))
  assert.ok(!files.some(file => file.startsWith('twinkle-generator/')))
  assert.ok(!files.some(file => file.endsWith('.vm')))
  await assert.rejects(fs.stat(path.join(root, 'twinkle-generator/src')), { code: 'ENOENT' })
})

test('already-applied migrations retain HEAD content apart from checkout line endings', async () => {
  for (const file of await fs.readdir(path.join(root, migrationDir))) {
    const version = Number(file.match(/^V(\d+)__/)?.[1])
    if (!(version >= 1 && version <= 12)) continue
    const relative = `${migrationDir}/${file}`
    const original = spawnSync('git', ['show', `HEAD:${relative}`], { cwd: root })
    assert.equal(original.status, 0, relative)
    // Git checks these files out as CRLF on Windows; do not rewrite either copy.
    const current = await fs.readFile(path.join(root, relative), 'utf8')
    assert.equal(current.replaceAll('\r\n', '\n'), original.stdout.toString('utf8').replaceAll('\r\n', '\n'), relative)
  }
})

test('new initialization ends without generation tables and cleanup targets only retired configuration', async () => {
  const files = (await fs.readdir(path.join(root, migrationDir))).filter(file => /^V\d+__.*\.sql$/.test(file)).sort((a, b) => Number(a.match(/^V(\d+)/)[1]) - Number(b.match(/^V(\d+)/)[1]))
  const tables = new Set()
  for (const file of files) {
    const sql = await fs.readFile(path.join(root, migrationDir, file), 'utf8')
    const events = [...sql.matchAll(/\b(CREATE TABLE|DROP TABLE)(?: IF (?:NOT )?EXISTS)?\s+`?([a-zA-Z_0-9]+)`?/gi)]
    for (const [, action, table] of events) action.toUpperCase().startsWith('CREATE') ? tables.add(table.toLowerCase()) : tables.delete(table.toLowerCase())
  }
  assert.ok(!tables.has('gen_table')); assert.ok(!tables.has('gen_table_column'))
  assert.equal(tables.size, 66, 'Flyway adds its own history table as the 67th table')
  const cleanup = await fs.readFile(path.join(root, migrationDir, 'V13__retire_code_generation.sql'), 'utf8')
  assert.deepEqual([...cleanup.matchAll(/DROP TABLE IF EXISTS (\w+)/g)].map(match => match[1]), ['gen_table_column', 'gen_table'])
  assert.match(cleanup, /DELETE rm FROM sys_role_menu rm[\s\S]*JOIN sys_menu/)
  assert.ok(cleanup.indexOf('DELETE rm') < cleanup.indexOf('DELETE FROM sys_menu'))
  assert.match(cleanup, /dict_type = 'sys_oper_type' AND dict_value = '8'/)
  assert.doesNotMatch(cleanup, /UPDATE\s+flyway_schema_history|TRUNCATE|DROP DATABASE|DELETE FROM (?:sys_user|biz_workflow)/i)
})
