import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs/promises'
import path from 'node:path'
import { createHash } from 'node:crypto'

const root = path.resolve(import.meta.dirname, '../..')
const installDir = path.join(root, 'twinkle-admin/src/main/resources/db/install')
const migrationDir = path.join(root, 'twinkle-admin/src/main/resources/db/migration')
const delivery = await fs.readFile(path.join(root, 'database/install.sql'))
const resource = await fs.readFile(path.join(installDir, 'B29__twinkle_install.sql'))
const sql = delivery.toString('utf8')
/** Historical B28 tip freeze (no longer the tip): 627caa2a593694ed8a57acf30eac5316a0841731f901baa0b7bacc49102ed53d */
/** Tip content freeze for delivered B29 / database/install.sql (sha256 of tip bytes). */
const B29_SHA256 = '3686a1ee81aa7d5e16c0fc9b9f399a0ad1c15b64457f8a1a328f2fecabb09fe4'

function versionNumbers(names, pattern) {
  return names.map(name => Number(name.match(pattern)?.[1])).filter(Number.isFinite)
}

test('the SQL delivered to users and the automatic complete installation are identical', () => {
  assert.deepEqual(delivery, resource)
})

test('delivered B29 and install.sql stay frozen at the tip content hash', () => {
  assert.equal(createHash('sha256').update(resource).digest('hex'), B29_SHA256, 'applied B29 must keep its tip content')
  assert.equal(createHash('sha256').update(delivery).digest('hex'), B29_SHA256, 'database/install.sql must match frozen B29 content')
})

test('complete installation creates final structure directly without generation or patch replay', () => {
  const tables = [...sql.matchAll(/^CREATE TABLE `([^`]+)`/gm)].map(match => match[1])
  assert.equal(tables.length, 66)
  assert.equal(new Set(tables.map(name => name.toLowerCase())).size, 66)
  assert.ok(tables.includes('biz_memo'))
  assert.ok(tables.includes('biz_example'))
  assert.ok(tables.includes('todo_remind_rule'))
  assert.ok(!tables.includes('biz_supplier'))
  assert.ok(!tables.includes('sys_user_supplier'))
  assert.ok(!tables.includes('sys_notice'))
  assert.ok(!tables.includes('biz_exchange_rate'))
  assert.ok(!tables.includes('biz_syn_record'))
  assert.ok(!tables.some(name => name.startsWith('gen_')))
  assert.doesNotMatch(sql, /^\s*(?:ALTER\s+TABLE|DROP\s+|DELETE\s+|UPDATE\s+|PREPARE\s+|CREATE\s+DATABASE|USE\s+)/gmi)
  assert.doesNotMatch(sql, /gen_table|tool:gen:|V\d+__|flyway_schema_history|com\.fasterxml\.jackson/)
  assert.match(sql, /'schema.version', '9\.1\.1'/)
  assert.match(sql, /'schema.history', 'create\(9\.1\.1\)'/)
  for (const field of ['DETAILS_', 'CLAIM_TOKEN_', 'review_mode', 'approver_list', 'create_request_key', 'create_request_hash']) assert.ok(sql.includes(field), field)
  assert.match(sql, /`approver_by` VARCHAR\(2048\)/)
  assert.match(sql, /start_time datetime comment '开始时间'/)
  assert.match(sql, /stop_time datetime comment '停止时间'/)
})

test('install dir keeps only tip B and max(B)===max(V)', async () => {
  const snapshotNames = await fs.readdir(installDir)
  const migrationNames = await fs.readdir(migrationDir)
  const snapshots = versionNumbers(snapshotNames, /^B(\d+)__.*\.sql$/)
  const migrations = versionNumbers(migrationNames, /^V(\d+)__.*\.sql$/)
  assert.deepEqual(snapshots, [29], 'only tip complete snapshot B29 may remain under db/install')
  assert.deepEqual(migrations, [29], 'only tip-aligned V29 may remain under db/migration')
  assert.equal(Math.max(...snapshots), Math.max(...migrations), 'the delivery snapshot must equal the highest migration version')
  assert.ok(!snapshotNames.some(name => /^B(13|14|20|21|22|23|24|25|26|27|28)__/.test(name)), 'historical B13/B14/B20–B28 must be removed')
  assert.ok(!migrationNames.some(name => /^V([1-9]|1\d|2[0-8])__/.test(name)), 'historical V1–V28 must be removed')
  for (const id of [3200, 3201, 3202, 3203, 3204, 3300, 3301, 3302, 3303, 3304, 3305, 3100, 3004]) assert.match(sql, new RegExp("'" + id + "'|\\(" + id + ","))
  assert.match(sql, /'3301','示例','示例','0','2','examples-group'/)
  assert.match(sql, /'3100','业务功能示例','流程','3301'/)
  assert.match(sql, /'3200','备忘','备忘','3301'/)
  assert.match(sql, /'3302','文件','文件'/)
  assert.match(sql, /'3304','组织','组织'/)
  assert.doesNotMatch(sql, /collab-group/)
  assert.doesNotMatch(sql, /'3301','协作'/)
  assert.doesNotMatch(sql, /'3302','文件与报表'/)
  assert.doesNotMatch(sql, /'3304','组织权限'/)
  assert.match(sql, /short_name varchar\(16\)/)
  assert.doesNotMatch(sql, /供应商准入/)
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
  assert.doesNotMatch(sql, /INSERT\s+INTO\s+`?(?:sys_user|sys_role_menu|biz_example|biz_example_contact|biz_application|biz_workflow)`?\s*(?:\(|VALUES)/i)
  assert.doesNotMatch(sql, /'生成代码'/)
  // Tip install seeds workflow_role demo assignees with the bootstrap admin username (not a password hash).
  assert.match(sql, /example_review_role','admin'/)
  assert.match(sql, /example_approve_role','admin'/)
})

test('installation integration tests require a dedicated opt-in profile, not the shared compatibility environment', async () => {
  const pom = await fs.readFile(path.join(root, 'twinkle-admin/pom.xml'), 'utf8')
  assert.match(pom, /<excludes><exclude>\*\*\/InstallSnapshotIT\.java<\/exclude><\/excludes>/)
  const profile = pom.match(/<profile>\s*<id>install-snapshot-it<\/id>[\s\S]*?<\/profile>/)?.[0]
  assert.ok(profile)
  assert.match(profile, /<skipITs>false<\/skipITs>/)
  assert.match(profile, /<includes combine.self="override"><include>\*\*\/InstallSnapshotIT\.java<\/include><\/includes>/)
  assert.match(profile, /<excludes combine.self="override"\/>/)
})

test('the default application and initializer select the complete installation without enabling automatic baseline', async () => {
  const config = await fs.readFile(path.join(root, 'twinkle-admin/src/main/resources/application-common.yml'), 'utf8')
  assert.match(config, /locations: classpath:db\/install,classpath:db\/migration/)
  assert.match(config, /baseline-on-migrate: false/)
  assert.match(config, /clean-disabled: true/)
  const cli = await fs.readFile(path.join(root, 'scripts/twinkle.mjs'), 'utf8')
  // Contract: discover latest B<N> and require max(B)===max(V); do not hardcode tip path.
  assert.match(cli, /requireAlignedInstallSnapshot/)
  assert.match(cli, /B\(\\d\+\)__/)
  assert.match(cli, /V\(\\d\+\)__/)
  assert.match(cli, /maxSnapshot/)
  assert.match(cli, /maxMigration/)
  assert.doesNotMatch(cli, /db\/install\/B26__twinkle_install\.sql/)
})
