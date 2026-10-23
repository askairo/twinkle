import path from 'node:path'
import { spawnSync } from 'node:child_process'

export const requiredJavaMajor = 25

/**
 * Build a child-only environment; project JDK selection never edits the parent or system.
 * @param {object} config Local settings and explicit environment overrides (may contain secrets).
 * @param {object} inherited Parent environment, copied rather than mutated.
 * @param {string} platform Target platform used for path and case handling.
 * @return {object} Environment for trusted child tools; never print this object.
 */
export function toolEnvironment(config = {}, inherited = process.env, platform = process.platform) {
  const env = { ...inherited, ...config }
  const paths = platform === 'win32' ? path.win32 : path.posix
  const command = env.TWINKLE_JAVA_COMMAND
  const unsafePath = value => /[\0\r\n"]/.test(value) || (platform === 'win32' ? /[;&|<>^%!]/.test(value) : value.includes(':'))
  if (command && (typeof command !== 'string' || unsafePath(command)
      || (!paths.isAbsolute(command) && !/^[a-zA-Z0-9_.-]+$/.test(command)))) {
    throw new Error('TWINKLE_JAVA_COMMAND must name a trusted Java executable, not arguments or shell syntax.')
  }
  const fromCommand = command && paths.isAbsolute(command) && /^java(?:\.exe)?$/i.test(paths.basename(command))
    && paths.basename(paths.dirname(command)).toLowerCase() === 'bin' ? paths.dirname(paths.dirname(command)) : undefined
  const home = env.TWINKLE_JAVA_HOME || fromCommand || env.JAVA_HOME
  if (home) {
    if (typeof home !== 'string' || !paths.isAbsolute(home) || unsafePath(home)) throw new Error('Set TWINKLE_JAVA_HOME to an absolute trusted JDK 25 directory.')
    const previous = Object.keys(env).find(key => platform === 'win32' ? key.toUpperCase() === 'PATH' : key === 'PATH')
    const oldPath = previous ? env[previous] : ''
    const bin = paths.join(home, 'bin')
    const normalize = value => platform === 'win32' ? paths.normalize(value).toLowerCase() : paths.normalize(value)
    const remaining = String(oldPath).split(paths.delimiter).filter(value => value && normalize(value) !== normalize(bin))
    for (const key of Object.keys(env)) {
      if (platform === 'win32' && ['PATH', 'JAVA_HOME'].includes(key.toUpperCase())) delete env[key]
    }
    env.JAVA_HOME = paths.normalize(home)
    env.PATH = [bin, ...remaining].join(paths.delimiter)
  }
  return env
}

/**
 * Invoke only fixed Maven/npm scripts through cmd.exe on Windows, without shell:true.
 * @param {string} tool Trusted tool name.
 * @param {string[]} parameters Fixed tool arguments, never credentials.
 * @param {string} platform Host platform.
 * @return {[string, string[]]} Executable and argument vector.
 */
export function toolInvocation(tool, parameters, platform = process.platform) {
  if (platform !== 'win32' || !['mvn', 'npm'].includes(tool)) return [tool, parameters]
  if (parameters.some(value => !/^[a-zA-Z0-9_=.,:/-]+$/.test(value))) throw new Error('Unsafe tool arguments were rejected.')
  return [process.env.ComSpec || 'cmd.exe', ['/d', '/s', '/c', [`${tool}.cmd`, ...parameters].join(' ')]]
}

/**
 * Check actual Java/compiler/Maven versions, not command existence; diagnostics exclude raw tool output.
 * @param {object} env Child environment returned by toolEnvironment.
 * @param {object} options Build/runtime mode and injectable probe for offline unit tests.
 * @return {{supported:boolean, tools:object, problems:string[]}} Secret-free version diagnostics.
 */
export function inspectToolchain(env, { build = true, nodeVersion = process.versions.node, probe = spawnSync, platform = process.platform } = {}) {
  const paths = platform === 'win32' ? path.win32 : path.posix
  const suffix = platform === 'win32' ? '.exe' : ''
  const java = env.TWINKLE_JAVA_COMMAND || (env.JAVA_HOME ? paths.join(env.JAVA_HOME, 'bin', 'java' + suffix) : 'java')
  const javac = env.JAVA_HOME ? paths.join(env.JAVA_HOME, 'bin', 'javac' + suffix) : 'javac'
  const tools = {}, problems = []
  const [nodeMajor, nodeMinor] = nodeVersion.split('.').map(Number)
  if (!(nodeMajor > 22 || (nodeMajor === 22 && nodeMinor >= 12))) problems.push('Use Node 22.12+; Node 24 LTS is recommended.')
  const check = (name, executable, args, pattern) => {
    let result
    try { result = probe(executable, args, { env, encoding: 'utf8', timeout: 20_000, windowsHide: true }) }
    catch { result = { error: true } }
    const available = !result.error && result.status === 0
    const output = `${result.stdout || ''}\n${result.stderr || ''}`.replace(/\u001b\[[0-9;]*m/g, '')
    const version = available ? output.match(pattern)?.[1] : undefined
    tools[name] = { available, version: version || null }
    if (!available || !version) problems.push(`${name}: unavailable or version could not be verified. ${name === 'maven' ? 'Install Maven 3.9.x and align its JVM with TWINKLE_JAVA_HOME.' : 'Select a trusted JDK 25 with TWINKLE_JAVA_HOME.'}`)
    return { version, output, available }
  }
  const runtime = check('java', java, ['-version'], /\b(?:openjdk|java)\s+(?:version\s+)?"?([0-9][\w.+-]*)/i)
  if (runtime.version && Number(runtime.version.split('.')[0]) !== requiredJavaMajor) problems.push(`Java ${runtime.version} is unsupported; this development baseline requires JDK 25 LTS.`)
  if (build) {
    const compiler = check('javac', javac, ['-version'], /\bjavac\s+([0-9][\w.+-]*)/i)
    if (compiler.version && Number(compiler.version.split('.')[0]) !== requiredJavaMajor) problems.push(`javac ${compiler.version} does not match the required JDK 25.`)
    const [executable, parameters] = toolInvocation('mvn', ['--version'], platform)
    const maven = check('maven', executable, parameters, /Apache Maven\s+([0-9][\w.+-]*)/i)
    if (maven.version) {
      const [major, minor] = maven.version.split('.').map(Number)
      if (major !== 3 || minor !== 9) problems.push(`Maven ${maven.version} is unsupported; use Maven 3.9.x.`)
    }
    const jvm = maven.available ? maven.output.match(/Java version:\s*([0-9][\w.+-]*)/i)?.[1] : undefined
    tools.maven.javaVersion = jvm || null
    if (maven.available && (!jvm || Number(jvm.split('.')[0]) !== requiredJavaMajor)) problems.push(`Maven JVM ${jvm || 'unknown'} does not match JDK 25; align TWINKLE_JAVA_HOME, JAVA_HOME and TWINKLE_JAVA_COMMAND.`)
  }
  return { supported: problems.length === 0, tools, problems }
}

/**
 * Fail before databases, local dependency launches or packaging use an unsupported JDK.
 * @param {object} config Private configuration/environment.
 * @param {object} options Tool inspection mode and test-only probe.
 * @return {object} Validated child-only environment, never suitable for logging.
 */
export function requireToolchain(config, options = {}) {
  const env = toolEnvironment(config, process.env, options.platform || process.platform)
  const report = inspectToolchain(env, options)
  if (!report.supported) throw new Error(report.problems.join(' '))
  return env
}
