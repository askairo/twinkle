import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs/promises'
import path from 'node:path'

const root = path.resolve(import.meta.dirname, '../..')
const delivery = await fs.readFile(path.join(root, 'database/install.sql'))
const resource = await fs.readFile(path.join(root, 'twinkle-admin/src/main/resources/db/install/B13__twinkle_install.sql'))
const sql = delivery.toString('utf8')

test('the SQL delivered to users and the automatic complete installation are identical', () => {
  assert.deepEqual(delivery, resource)
})

test('complete installation creates final structure directly without generation or patch replay', () => {
  const tables = [...sql.matchAll(/^CREATE TABLE `([^`]+)`/gm)].map(match => match[1])
  assert.equal(tables.length, 66)
  assert.equal(new Set(tables.map(name => name.toLowerCase())).size, 66)
  assert.ok(!tables.some(name => name.startsWith('gen_')))
  assert.doesNotMatch(sql, /^\s*(?:ALTER\s+TABLE|DROP\s+|DELETE\s+|UPDATE\s+|PREPARE\s+|CREATE\s+DATABASE|USE\s+)/gmi)
  assert.doesNotMatch(sql, /gen_table|tool:gen:|V\d+__|flyway_schema_history|com\.fasterxml\.jackson/)
  assert.match(sql, /'schema.version', '9\.1\.1'/)
  assert.match(sql, /'schema.history', 'create\(9\.1\.1\)'/)
  for (const field of ['DETAILS_', 'CLAIM_TOKEN_', 'review_mode', 'approver_list', 'create_request_key', 'create_request_hash']) assert.ok(sql.includes(field), field)
  assert.match(sql, /`approver_by` VARCHAR\(2048\)/)
})

test('inline foreign keys reference tables already created or the same table', () => {
  const created = new Set()
  const definitions = [...sql.matchAll(/^CREATE TABLE `([^`]+)` \(([\s\S]*?)\) ENGINE[^;]+;/gm)]
  assert.equal(definitions.length, 66)
  for (const [, name, body] of definitions) {
    created.add(name.toLowerCase())
    for (const [, reference] of body.matchAll(/\breferences\s+`?(\w+)`?/gi)) assert.ok(created.has(reference.toLowerCase()), name + ' references ' + reference)
  }
})

test('generic seeds do not ship administrator credentials, business rows or automatic role grants', () => {
  assert.doesNotMatch(sql, /INSERT\s+INTO\s+`?(?:sys_user|sys_role_menu|biz_supplier|biz_supplier_contact|biz_application|biz_workflow)`?\s*(?:\(|VALUES)/i)
  assert.doesNotMatch(sql, /'生成代码'|supplier_review_role'\s*,\s*'[^']/)
  assert.match(sql, /supplier_review_role',''/)
  assert.match(sql, /supplier_approve_role',''/)
})

test('the default application and initializer select the complete installation without enabling automatic baseline', async () => {
  const config = await fs.readFile(path.join(root, 'twinkle-admin/src/main/resources/application-scaffold.yml'), 'utf8')
  assert.match(config, /locations: classpath:db\/install,classpath:db\/migration/)
  assert.match(config, /baseline-on-migrate: false/)
  assert.match(config, /clean-disabled: true/)
  const cli = await fs.readFile(path.join(root, 'scripts/twinkle.mjs'), 'utf8')
  assert.match(cli, /fs\.access\(path\.join\(root, 'twinkle-admin\/src\/main\/resources\/db\/install\/B13__twinkle_install\.sql'\)\)/)
})
