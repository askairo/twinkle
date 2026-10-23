import test from 'node:test'
import assert from 'node:assert/strict'
import { toolEnvironment, toolInvocation, inspectToolchain, requireToolchain } from '../lib/toolchain.mjs'

/**
 * @param {object} overrides Controlled version strings and harmless extra output for the fake probe.
 * @return {Function} Offline probe without database or network operations.
 */
function versions({ java = '25.0.4.1', javac = java, maven = '3.9.7', jvm = java, extra = '' } = {}) {
  return (executable, parameters) => {
    if (String(executable).includes('javac')) return { status: 0, stdout: `javac ${javac}` }
    if (parameters.includes('--version') || parameters.some(value => value.includes('mvn.cmd'))) return { status: 0, stdout: `Apache Maven ${maven}\nJava version: ${jvm}, vendor: fixture\n${extra}` }
    return { status: 0, stderr: `openjdk version "${java}"\n${extra}` }
  }
}

test('project JDK overrides only child JAVA_HOME/PATH and removes Windows case duplicates', () => {
  const inherited = { JAVA_HOME: 'C:\\old17', Path: 'C:\\old17\\bin;C:\\tools', fixture: 'unchanged' }
  const before = { ...inherited }
  const env = toolEnvironment({ TWINKLE_JAVA_HOME: 'C:\\jdk25' }, inherited, 'win32')
  assert.deepEqual(inherited, before)
  assert.equal(env.JAVA_HOME, 'C:\\jdk25')
  assert.ok(env.PATH.startsWith('C:\\jdk25\\bin;'))
  assert.equal(Object.keys(env).filter(key => key.toUpperCase() === 'PATH').length, 1)
})

test('explicit project java command aligns Maven even when inherited JAVA_HOME is17', () => {
  const env = toolEnvironment({ TWINKLE_JAVA_COMMAND: '/opt/jdk25/bin/java' }, { JAVA_HOME: '/opt/jdk17', PATH: '/usr/bin' }, 'linux')
  assert.equal(env.JAVA_HOME, '/opt/jdk25')
  assert.equal(env.PATH, '/opt/jdk25/bin:/usr/bin')
  assert.throws(() => toolEnvironment({ TWINKLE_JAVA_HOME: './jdk' }, {}, 'linux'), /absolute/)
  assert.throws(() => toolEnvironment({ TWINKLE_JAVA_HOME: 'C:\\jdk25"&synthetic' }, {}, 'win32'), /absolute/)
  assert.throws(() => toolEnvironment({ TWINKLE_JAVA_COMMAND: 'java -Dsynthetic=true' }, {}, 'win32'), /executable/)
  assert.throws(() => toolEnvironment({ TWINKLE_JAVA_HOME: '/opt/jdk:other' }, {}, 'linux'), /absolute/)
})

test('doctor detects actual Maven17 despite java/javac25 without leaking raw output', () => {
  const secret = 'synthetic-private-probe-value'
  const report = inspectToolchain({}, { platform: 'linux', probe: versions({ jvm: '17.0.13', extra: secret }) })
  assert.equal(report.supported, false)
  assert.match(report.problems.join(' '), /Maven JVM 17/)
  assert.equal(JSON.stringify(report).includes(secret), false)
})

test('runtime mode rejects Java17/21 before probing build tools', () => {
  for (const java of ['17.0.13', '21.0.12', '26.0.1']) {
    let calls = 0
    const probe = (...args) => { calls++; return versions({ java })(...args) }
    const report = inspectToolchain({}, { platform: 'linux', build: false, probe })
    assert.equal(report.supported, false)
    assert.equal(calls, 1)
    assert.match(report.problems.join(' '), /requires JDK 25/)
  }
})

test('compiler and Maven release mismatches are actionable failures', () => {
  assert.equal(inspectToolchain({}, { platform: 'linux', probe: versions({ javac: '21.0.12' }) }).supported, false)
  for (const maven of ['3.8.8', '3.10.0', '4.0.0']) assert.equal(inspectToolchain({}, { platform: 'linux', probe: versions({ maven }) }).supported, false)
})

test('Node22 minimum includes the minor version, and missing/unparseable tools never pass', () => {
  assert.equal(inspectToolchain({}, { nodeVersion: '22.11.0', platform: 'linux', probe: versions() }).supported, false)
  assert.equal(inspectToolchain({}, { nodeVersion: '22.12.0', platform: 'linux', probe: versions() }).supported, true)
  assert.equal(inspectToolchain({}, { platform: 'linux', probe: () => ({ status: 0, stdout: 'unknown fixture' }) }).supported, false)
  assert.equal(inspectToolchain({}, { platform: 'linux', probe: () => ({ error: new Error('synthetic private error') }) }).supported, false)
})

test('valid Java25 compiler and actual Maven25 succeed while command-injection arguments fail', () => {
  const env = requireToolchain({ TWINKLE_JAVA_HOME: '/opt/jdk25' }, { platform: 'linux', probe: versions() })
  assert.equal(env.JAVA_HOME, '/opt/jdk25')
  assert.throws(() => toolInvocation('mvn', ['verify', 'x;echo-bad'], 'win32'), /Unsafe/)
  assert.throws(() => requireToolchain({}, { platform: 'linux', probe: versions({ java: '17.0.13' }) }), /JDK 25/)
})
