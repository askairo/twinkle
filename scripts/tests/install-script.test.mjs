import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs/promises'
import path from 'node:path'
import { createHash } from 'node:crypto'

const root = path.resolve(import.meta.dirname, '../..')
const installDir = path.join(root, 'twinkle-admin/src/main/resources/db/install')
const migrationDir = path.join(root, 'twinkle-admin/src/main/resources/db/migration')
const delivery = await fs.readFile(path.join(root, 'database/install.sql'))
const resource = await fs.readFile(path.join(installDir, 'B24__twinkle_install.sql'))
const previous23 = await fs.readFile(path.join(installDir, 'B23__twinkle_install.sql'))
const previous22 = await fs.readFile(path.join(installDir, 'B22__twinkle_install.sql'))
const previous21 = await fs.readFile(path.join(installDir, 'B21__twinkle_install.sql'))
const previous20 = await fs.readFile(path.join(installDir, 'B20__twinkle_install.sql'))
const sql = delivery.toString('utf8')
/** Tip content freeze for delivered B24 / database/install.sql (sha256 of tip bytes). */
const B24_SHA256 = 'f7c8add026f66997d4f469964d838d180f89028ca6bde3d5814d70618e1525f9'
/** Frozen prior complete snapshot B23 (no longer ≡ install.sql). */
const B23_SHA256 = '565d76e2bf319ebace53f4324245925b7b829e89f16dbaacca80b0ba3610ca31'
/** Frozen prior complete snapshot B22 (no longer ≡ install.sql). */
const B22_SHA256 = 'c90c8614efd2a98c15ee0bfc311297edeadeaefdf5393656e68a7bdb95e0043f'
/** Frozen prior complete snapshot B21 (no longer ≡ install.sql). */
const B21_SHA256 = '62bcf639a502734656a94100d3fa143adbde7f7b5d09583d0a22ff384b778e4c'
/** Frozen prior complete snapshot B20. */
const B20_SHA256 = 'dfa227974fcbfee2a4759c7d0cddd75cc32dc302a009040dc237d348da77e4e6'

function versionNumbers(names, pattern) {
  return names.map(name => Number(name.match(pattern)?.[1])).filter(Number.isFinite)
}

test('the SQL delivered to users and the automatic complete installation are identical', () => {
  assert.deepEqual(delivery, resource)
})

test('delivered B24 and install.sql stay frozen at the tip content hash', () => {
  assert.equal(createHash('sha256').update(resource).digest('hex'), B24_SHA256, 'applied B24 must keep its tip content')
  assert.equal(createHash('sha256').update(delivery).digest('hex'), B24_SHA256, 'database/install.sql must match frozen B24 content')
  assert.equal(createHash('sha256').update(previous23).digest('hex'), B23_SHA256, 'applied B23 must keep its original content')
  assert.equal(createHash('sha256').update(previous22).digest('hex'), B22_SHA256, 'applied B22 must keep its original content')
  assert.equal(createHash('sha256').update(previous21).digest('hex'), B21_SHA256, 'applied B21 must keep its original content')
  assert.equal(createHash('sha256').update(previous20).digest('hex'), B20_SHA256, 'applied B20 must keep its original content')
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
})

test('the complete snapshot equals the highest migration without rewriting B13/B14', async () => {
  // Tip currently ships B24 ≡ V24; gate scans directories rather than hardcoding includes(N).
  const snapshots = versionNumbers(await fs.readdir(installDir), /^B(\d+)__.*\.sql$/)
  const migrations = versionNumbers(await fs.readdir(migrationDir), /^V(\d+)__.*\.sql$/)
  assert.ok(snapshots.length > 0, 'at least one complete install snapshot is required')
  assert.ok(migrations.length > 0, 'at least one migration is required')
  assert.equal(Math.max(...snapshots), Math.max(...migrations), 'the delivery snapshot must equal the highest migration version')
  const previous13 = (await fs.readFile(path.join(installDir, 'B13__twinkle_install.sql'), 'utf8')).replaceAll('\r\n', '\n')
  assert.equal(createHash('sha256').update(previous13).digest('hex'), '4a3a7887479a05748f6956f5a76c1c4196788132b7c79170620265e34b1f553c', 'applied B13 must keep its original content')
  assert.doesNotMatch(previous13, /CREATE TABLE\s+`?biz_memo`?/i)
  const previous14 = await fs.readFile(path.join(installDir, 'B14__twinkle_install.sql'))
  assert.equal(createHash('sha256').update(previous14).digest('hex'), '1a1fd056e8627b23e586a5962e3ad16b347725ea5f1df1e8121b08e4fbbdc85c', 'applied B14 must keep its original content')
  for (const id of [3200, 3201, 3202, 3203, 3204, 3300, 3301, 3302, 3303, 3100]) assert.match(sql, new RegExp("'" + id + "'|\\(" + id + ","))
  assert.match(sql, /业务功能示例/)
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
  // V20 demo workflow_role assignees use the bootstrap admin username (not a password hash).
  assert.match(sql, /bizExample_review_role','admin'/)
  assert.match(sql, /bizExample_approve_role','admin'/)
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
  const config = await fs.readFile(path.join(root, 'twinkle-admin/src/main/resources/application-scaffold.yml'), 'utf8')
  assert.match(config, /locations: classpath:db\/install,classpath:db\/migration/)
  assert.match(config, /baseline-on-migrate: false/)
  assert.match(config, /clean-disabled: true/)
  const cli = await fs.readFile(path.join(root, 'scripts/twinkle.mjs'), 'utf8')
  // Contract: discover latest B<N> and require max(B)===max(V); do not hardcode only B20.
  assert.match(cli, /requireAlignedInstallSnapshot/)
  assert.match(cli, /B\(\\d\+\)__/)
  assert.match(cli, /V\(\\d\+\)__/)
  assert.match(cli, /maxSnapshot/)
  assert.match(cli, /maxMigration/)
  assert.doesNotMatch(cli, /db\/install\/B20__twinkle_install\.sql/)
  assert.doesNotMatch(cli, /db\/install\/B21__twinkle_install\.sql/)
  assert.doesNotMatch(cli, /db\/install\/B22__twinkle_install\.sql/)
  assert.doesNotMatch(cli, /db\/install\/B23__twinkle_install\.sql/)
  assert.doesNotMatch(cli, /db\/install\/B24__twinkle_install\.sql/)
})
