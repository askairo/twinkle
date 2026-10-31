import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs/promises'
import path from 'node:path'
import { listFiles } from '../lib/scaffold.mjs'

const root = path.resolve(import.meta.dirname, '../..')
const migrationDir = 'twinkle-admin/src/main/resources/db/migration'
const installPath = 'twinkle-admin/src/main/resources/db/install/B24__twinkle_install.sql'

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

test('migration directory keeps only tip-aligned V24 after history slim', async () => {
  const files = (await fs.readdir(path.join(root, migrationDir))).filter(file => /^V\d+__.*\.sql$/.test(file))
  assert.deepEqual(files, ['V24__tip_schema_delivered_by_install.sql'])
  const sql = await fs.readFile(path.join(root, migrationDir, files[0]), 'utf8')
  assert.match(sql, /wipe/i)
  assert.doesNotMatch(sql, /CREATE TABLE|DROP TABLE|ALTER TABLE/i)
})

test('tip install ends without generation tables or generator seeds', async () => {
  const sql = await fs.readFile(path.join(root, installPath), 'utf8')
  const tables = [...sql.matchAll(/^CREATE TABLE `([^`]+)`/gm)].map(match => match[1].toLowerCase())
  assert.equal(tables.length, 66)
  assert.ok(!tables.includes('gen_table'))
  assert.ok(!tables.includes('gen_table_column'))
  assert.doesNotMatch(sql, /gen_table|tool:gen:|'生成代码'/)
  assert.doesNotMatch(sql, /UPDATE\s+flyway_schema_history|TRUNCATE|DROP DATABASE/i)
})
