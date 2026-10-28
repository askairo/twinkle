import test from 'node:test'
import assert from 'node:assert/strict'
import { promises as fs } from 'node:fs'
import path from 'node:path'
import os from 'node:os'
import { pathToFileURL } from 'node:url'
import { validateIdentity, configure, planProject, createProject, listFiles, audit } from '../lib/scaffold.mjs'

async function fixture(t) {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'twinkle-'))
  t.after(() => fs.rm(root, { recursive: true, force: true }))
  return root
}

test('validates Java identifiers, project names and path injection', () => {
  validateIdentity('my-app', 'com.example.app')
  for (const name of ['../escape', 'AProject', 'a/b', 'x; echo bad']) assert.throws(() => validateIdentity(name, 'com.example'))
  for (const pkg of ['com.class', 'com.public', 'single', 'com..app', 'com.example;rm']) assert.throws(() => validateIdentity('my-app', pkg))
})

test('configure is idempotent and creates random secrets without replacing local edits', async t => {
  const root = await fixture(t)
  assert.equal((await configure(root)).created, true)
  const filename = path.join(root, '.twinkle/env.json')
  const original = await fs.readFile(filename, 'utf8')
  const settings = JSON.parse(original)
  assert.equal(settings.TWINKLE_MYSQL_PORT, '13306')
  assert.equal(settings.TWINKLE_FRONTEND_PORT, '5173')
  assert.equal(settings.TWINKLE_JAVA_HOME, '')
  assert.ok(settings.TWINKLE_TOKEN_SECRET.length >= 64)
  assert.notEqual(settings.TWINKLE_MYSQL_PASSWORD, settings.TWINKLE_MYSQL_ROOT_PASSWORD)
  assert.equal((await configure(root, { port: 9000 })).created, false)
  assert.equal(await fs.readFile(filename, 'utf8'), original)
})

test('invalid ports cannot create a configuration file', async t => {
  const root = await fixture(t)
  await assert.rejects(configure(root, { dbPort: '3306;bad' }), /Invalid port/)
  await assert.rejects(configure(root, { frontendPort: 'invalid' }), /Invalid port/)
  await assert.rejects(configure(root, { javaHome: './relative-jdk' }), /absolute/)
  await assert.rejects(fs.stat(path.join(root, '.twinkle/env.json')), { code: 'ENOENT' })
})

test('configure stores a project JDK and frontend port only in ignored local settings', async t => {
  const root = await fixture(t)
  const javaHome = path.join(root, 'toolchains', 'jdk25')
  await configure(root, { javaHome, frontendPort: 5174 })
  const config = JSON.parse(await fs.readFile(path.join(root, '.twinkle/env.json'), 'utf8'))
  assert.equal(config.TWINKLE_JAVA_HOME, javaHome)
  assert.equal(config.TWINKLE_FRONTEND_PORT, '5174')
})

test('generation excludes credentials, caches and git and rewrites Java paths', async t => {
  const root = await fixture(t)
  const source = path.join(root, 'source'); const target = path.join(root, 'output')
  await fs.mkdir(path.join(source, 'twinkle-admin/src/main/java/com/twinkle'), { recursive: true })
  await fs.writeFile(path.join(source, 'twinkle-admin/src/main/java/com/twinkle/App.java'), 'package com.twinkle;')
  await fs.writeFile(path.join(source, 'pom.xml'), '<artifactId>twinkle</artifactId>')
  await fs.writeFile(path.join(source, '.env'), 'LOCAL_SECRET=not-for-export')
  await fs.mkdir(path.join(source, '.git')); await fs.writeFile(path.join(source, '.git/config'), 'private metadata')
  const plan = await planProject(source, target, 'my-app', 'org.example.app')
  assert.equal(plan.files.length, 2)
  await assert.rejects(fs.stat(target), { code: 'ENOENT' })
  assert.equal(await createProject(plan), 2)
  assert.equal(await fs.readFile(path.join(target, 'my-app-admin/src/main/java/org/example/app/App.java'), 'utf8'), 'package org.example.app;')
  assert.equal(await fs.readFile(path.join(target, 'pom.xml'), 'utf8'), '<artifactId>my-app</artifactId>')
  assert.deepEqual(await listFiles(target), ['my-app-admin/src/main/java/org/example/app/App.java'.split('/').join(path.sep), 'pom.xml'])
})

test('generated defaults and Java package references are independent of the source project', async t => {
  const root = await fixture(t)
  const source = path.join(root, 'source')
  const generator = await fs.readFile(path.resolve(import.meta.dirname, '../lib/scaffold.mjs'), 'utf8')
  for (const [relative, text] of Object.entries({
    'scripts/lib/scaffold.mjs': generator,
    'twinkle-biz/src/main/java/com/twinkle/Fixture.java': 'package com.twinkle; import com.twinkle.common.core.domain.BaseEntity;',
    'twinkle-admin/src/main/resources/application.yml': 'spring:\n  application:\n    name: twinkle\n',
    'twinkle-admin/src/main/resources/application-scaffold.yml': 'twinkle:\n  name: Twinkle\nurl: ${TWINKLE_MYSQL_DATABASE:twinkle}\n',
    'twinkle-common/src/main/java/com/twinkle/Cache.java': 'String prefix="twinkle:cache:jackson3:v1::";'
  })) {
    const filename = path.join(source, relative)
    await fs.mkdir(path.dirname(filename), { recursive: true })
    await fs.writeFile(filename, text)
  }
  for (const name of ['amber-suite', 'twinkle-child']) {
    const target = path.join(root, name)
    await createProject(await planProject(source, target, name, 'org.example.amber'))
    const generated = await import(pathToFileURL(path.join(target, 'scripts/lib/scaffold.mjs')))
    await generated.configure(target)
    const config = JSON.parse(await fs.readFile(path.join(target, '.twinkle/env.json'), 'utf8'))
    assert.equal(config.TWINKLE_MYSQL_DATABASE, name.replaceAll('-', '_'))
    assert.equal(config.TWINKLE_STORAGE_BUCKET, `${name}-files`)
    assert.equal(config.TWINKLE_MINIO_ACCESS_KEY.length, 20)
    const java = await fs.readFile(path.join(target, `${name}-biz/src/main/java/org/example/amber/Fixture.java`), 'utf8')
    assert.equal(java, 'package org.example.amber; import org.example.amber.common.core.domain.BaseEntity;')
    assert.match(await fs.readFile(path.join(target, `${name}-admin/src/main/resources/application.yml`), 'utf8'), new RegExp(`name: ${name}`))
    assert.equal((await fs.readFile(path.join(target, `${name}-common/src/main/java/org/example/amber/Cache.java`), 'utf8')).includes(`${name}:cache:jackson3:v1::`), true)
  }
})

test('retired templates cannot enter a derived project even if a local VM file remains', async t => {
  const root = await fixture(t), source = path.join(root, 'source'), target = path.join(root, 'output')
  await fs.mkdir(source)
  await fs.writeFile(path.join(source, 'entity.java.vm'), 'retired local template')
  await fs.writeFile(path.join(source, 'README.md'), 'current source')
  assert.deepEqual(await listFiles(source), ['README.md'])
  await createProject(await planProject(source, target, 'app', 'com.example'))
  assert.deepEqual(await listFiles(target), ['README.md'])
  await assert.rejects(fs.stat(path.join(target, 'entity.java.vm')), { code: 'ENOENT' })
})

test('generation never writes inside the source or into an existing target', async t => {
  const root = await fixture(t)
  await assert.rejects(planProject(root, path.join(root, 'nested'), 'app', 'com.example'), /inside/)
  await assert.rejects(planProject(root, root, 'app', 'com.example'), /inside/)
  const source = path.join(root, 'source'); const target = path.join(root, 'existing')
  await fs.mkdir(source); await fs.mkdir(target)
  await assert.rejects(planProject(source, target, 'app', 'com.example'), /already exists/)
})

test('brand audit reports only paths and blocks exporting an unclean template', async t => {
  const root = await fixture(t)
  const source = path.join(root, 'source'); await fs.mkdir(source)
  const privateHost = ['192', '168', '10', '10'].join('.')
  await fs.writeFile(path.join(source, 'application.yml'), `host: ${privateHost}`)
  const findings = await audit(source)
  assert.deepEqual(findings, [{ file: 'application.yml', rule: 'brand-or-private-endpoint' }])
  assert.equal(JSON.stringify(findings).includes(privateHost), false)
  const plan = await planProject(source, path.join(root, 'output'), 'app', 'com.example')
  await assert.rejects(createProject(plan), /audit failed/)
  await assert.rejects(fs.stat(plan.target), { code: 'ENOENT' })
})

test('audit rejects hardcoded configuration secrets but permits environment placeholders', async t => {
  const root = await fixture(t)
  await fs.writeFile(path.join(root, 'unsafe.yml'), 'password: demo-value\n')
  await fs.writeFile(path.join(root, 'safe.yml'), 'password: ${TWINKLE_MYSQL_PASSWORD}\n')
  assert.deepEqual(await audit(root), [{ file: 'unsafe.yml', rule: 'hardcoded-secret-config' }])
})
