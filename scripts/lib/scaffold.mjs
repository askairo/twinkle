import { promises as fs } from 'node:fs'
import path from 'node:path'
import { randomBytes, createHash } from 'node:crypto'

export const excludedNames = new Set(['.git', '.idea', '.vscode', '.twinkle', 'node_modules', 'target', 'dist', 'logs', 'tools', 'bin'])
const excluded = name => excludedNames.has(name) || name.startsWith('.tmp') || name === '.env' || (name.startsWith('.env.') && name !== '.env.example') || /\.(log|class|jar|zip|xlsx|pdf|vm)$/i.test(name)
const textExtensions = new Set(['.java', '.xml', '.yml', '.yaml', '.properties', '.sql', '.md', '.json', '.mjs', '.ts', '.vue', '.css', '.html', '.txt', '.ps1', '.sh', '.svg', '.bpmn'])

/** Validate template parameters before touching the output directory. */
export function validateIdentity(name, packageName) {
  if (!/^[a-z][a-z0-9]*(?:-[a-z0-9]+)*$/.test(name) || name.length > 50) throw new Error('Project name must be lowercase kebab-case, at most 50 characters.')
  const reserved = new Set(['class', 'interface', 'enum', 'public', 'private', 'protected', 'static', 'void', 'package', 'import', 'new', 'return', 'var', 'record', 'yield', 'int', 'long', 'boolean', 'null', 'true', 'false', 'default', 'switch', 'case', 'if', 'else', 'for', 'while', 'try', 'catch', 'finally', 'throw', 'throws', 'extends', 'implements', 'this', 'super', 'final', 'abstract', 'native', 'synchronized', 'transient', 'volatile', 'assert', 'break', 'continue', 'do', 'double', 'float', 'short', 'byte', 'char', 'instanceof', 'strictfp', 'const', 'goto', '_'])
  const segments = packageName.split('.')
  if (segments.length < 2 || segments.some(part => !/^[a-z][a-z0-9_]*$/.test(part) || reserved.has(part))) throw new Error('Package must contain valid lowercase Java identifiers, e.g. com.example.app.')
}

/** Enumerate shippable files; never follow symlinks outside the template. */
export async function listFiles(root) {
  const result = []
  async function walk(relative) {
    for (const entry of await fs.readdir(path.join(root, relative), { withFileTypes: true })) {
      if (excluded(entry.name)) continue
      if (entry.isSymbolicLink()) throw new Error(`Symbolic links are not supported: ${path.join(relative, entry.name)}`)
      const next = path.join(relative, entry.name)
      if (entry.isDirectory()) await walk(next)
      else if (entry.isFile()) result.push(next)
    }
  }
  await walk('')
  return result.sort()
}

/** Audit reports file paths only, never the secret or matching source text. */
export async function audit(root) {
  const findings = []
  // Brand-agnostic: flag private endpoints only (no vendor/company name tokens in-repo).
  const company = /(?:192\.168|10\.\d{1,3}|172\.(?:1[6-9]|2\d|3[01]))\.\d{1,3}\.\d{1,3}/i
  const secret = /LTAI[A-Za-z0-9]{12,}|-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----/
  for (const relative of await listFiles(root)) {
    const extension = path.extname(relative)
    if (!textExtensions.has(extension) && !['.gitignore', 'LICENSE'].includes(path.basename(relative))) continue
    // Audit's patterns are intentionally self-contained; the scanner is not a template business file.
    if (relative.replaceAll('\\', '/') === 'scripts/lib/scaffold.mjs') continue
    const content = await fs.readFile(path.join(root, relative), 'utf8')
    if (company.test(relative) || company.test(content)) findings.push({ file: relative, rule: 'brand-or-private-endpoint' })
    if (secret.test(content)) findings.push({ file: relative, rule: 'credential-material' })
    if (['.yml', '.yaml', '.properties'].includes(extension)) {
      const assignments = content.split(/\r?\n/).map(line => line.match(/^\s*(?:password|secretKey|accessKey|appSecret|clientSecret|secret)\s*[:=]\s*(.*?)\s*$/i)?.[1])
      if (assignments.some(value => value && !value.startsWith('#') && !value.includes('${') && !['""', "''", 'null', '~'].includes(value))) {
        findings.push({ file: relative, rule: 'hardcoded-secret-config' })
      }
    }
  }
  return findings
}

/** Create isolated local configuration once. Never replace existing user configuration. */
export async function configure(root, options = {}) {
  const dir = path.join(root, '.twinkle')
  await fs.mkdir(dir, { recursive: true, mode: 0o700 })
  const filename = path.join(dir, 'env.json')
  const config = {
    TWINKLE_MYSQL_HOST: options.dbHost || '127.0.0.1',
    TWINKLE_MYSQL_PORT: String(options.dbPort || '13306'),
    TWINKLE_MYSQL_DATABASE: 'twinkle',
    TWINKLE_MYSQL_USER: 'twinkle',
    TWINKLE_MYSQL_PASSWORD: randomBytes(24).toString('hex'),
    TWINKLE_MYSQL_ROOT_PASSWORD: randomBytes(24).toString('hex'),
    TWINKLE_REDIS_HOST: options.redisHost || '127.0.0.1',
    TWINKLE_REDIS_PORT: String(options.redisPort || '16379'),
    TWINKLE_REDIS_PASSWORD: randomBytes(24).toString('hex'),
    TWINKLE_TOKEN_SECRET: randomBytes(48).toString('hex'),
    TWINKLE_PORT: String(options.port || '8080'),
    TWINKLE_FRONTEND_PORT: String(options.frontendPort || '5173'),
    TWINKLE_JAVA_HOME: options.javaHome || '',
    TWINKLE_STORAGE_PROVIDER: 'minio',
    TWINKLE_STORAGE_BUCKET: 'twinkle',
    TWINKLE_MINIO_ENDPOINT: 'http://127.0.0.1:19000',
    TWINKLE_MINIO_ACCESS_KEY: 'twinkle-local',
    TWINKLE_MINIO_SECRET_KEY: randomBytes(24).toString('hex'),
    TWINKLE_ADMIN_USERNAME: 'admin',
    TWINKLE_ADMIN_PASSWORD: 'admin',
  }
  for (const key of ['TWINKLE_MYSQL_PORT', 'TWINKLE_REDIS_PORT', 'TWINKLE_PORT', 'TWINKLE_FRONTEND_PORT']) {
    const port = Number(config[key])
    if (!Number.isInteger(port) || port < 1 || port > 65535) throw new Error(`Invalid port: ${key}`)
  }
  if (typeof config.TWINKLE_JAVA_HOME !== 'string' || (config.TWINKLE_JAVA_HOME && (
    !path.isAbsolute(config.TWINKLE_JAVA_HOME) || /[\0\r\n"]/.test(config.TWINKLE_JAVA_HOME)
    || (process.platform === 'win32' ? /[;&|<>^%!]/.test(config.TWINKLE_JAVA_HOME) : config.TWINKLE_JAVA_HOME.includes(':'))))) {
    throw new Error('JDK home must be an absolute local directory path; no configuration file was created.')
  }
  try {
    await fs.writeFile(filename, JSON.stringify(config, null, 2) + '\n', { flag: 'wx', mode: 0o600 })
    return { created: true, filename }
  } catch (error) {
    if (error.code === 'EEXIST') return { created: false, filename }
    throw error
  }
}

/** Plan generation without modifying the source or destination. */
export async function planProject(source, target, name, packageName) {
  validateIdentity(name, packageName)
  const realSource = await fs.realpath(source)
  const absoluteTarget = path.resolve(target)
  if (absoluteTarget === realSource || absoluteTarget.startsWith(realSource + path.sep)) throw new Error('Target cannot be inside the source template.')
  // Resolve the parent to protect against junctions into the source template.
  const realParent = await fs.realpath(path.dirname(absoluteTarget))
  const realTarget = path.join(realParent, path.basename(absoluteTarget))
  if (realTarget === realSource || realTarget.startsWith(realSource + path.sep)) throw new Error('Target cannot resolve inside the source template.')
  try { await fs.lstat(absoluteTarget); throw new Error('Target already exists; choose a new empty path.') }
  catch (error) { if (error.code !== 'ENOENT') throw error }
  const files = await listFiles(realSource)
  const javaPackagePath = path.join('com', 'twinkle')
  const outputPackagePath = packageName.split('.').join(path.sep)
  const planned = files.map(file => ({
    source: file,
    target: file.split(javaPackagePath).join(outputPackagePath).replaceAll('twinkle-', `${name}-`),
  }))
  if (new Set(planned.map(file => file.target.toLowerCase())).size !== planned.length) throw new Error('Output path collision detected.')
  return { source: realSource, target: absoluteTarget, files: planned, name, packageName }
}

/**
 * Render package/module references and independent defaults without changing upstream copyright credits.
 * @param {string} relative Source-relative filename.
 * @param {string} text Original template text.
 * @param {object} plan Validated project identity and generation plan.
 * @return {string} Text for a new project; existing databases/migrations are never edited in place.
 */
function renderProjectText(relative, text, plan) {
  const databaseName = plan.name.replaceAll('-', '_')
  const databaseUser = databaseName.length <= 32 ? databaseName : `${databaseName.slice(0, 24)}_${createHash('sha256').update(databaseName).digest('hex').slice(0, 6)}`
  const accessKey = `app-${createHash('sha256').update(plan.name).digest('hex').slice(0, 16)}`
  const filename = relative.replaceAll('\\', '/')
  // Replace source references before inserting identity values that may themselves start with "twinkle-".
  text = text.replaceAll('com.twinkle', plan.packageName)
    .replaceAll('twinkle-', `${plan.name}-`)
    .replaceAll('<artifactId>twinkle</artifactId>', `<artifactId>${plan.name}</artifactId>`)
  if (filename === 'scripts/lib/scaffold.mjs') {
    text = text.replaceAll("TWINKLE_MYSQL_DATABASE: 'twinkle'", `TWINKLE_MYSQL_DATABASE: '${databaseName}'`)
      .replaceAll("TWINKLE_MYSQL_USER: 'twinkle'", `TWINKLE_MYSQL_USER: '${databaseUser}'`)
      .replaceAll("TWINKLE_STORAGE_BUCKET: 'twinkle'", `TWINKLE_STORAGE_BUCKET: '${plan.name}-files'`)
      .replaceAll(`TWINKLE_MINIO_ACCESS_KEY: '${plan.name}-local'`, `TWINKLE_MINIO_ACCESS_KEY: '${accessKey}'`)
  }
  if (filename.endsWith('/application.yml')) text = text.replace('    name: twinkle', `    name: ${plan.name}`)
  if (filename.endsWith('/application-scaffold.yml')) text = text.replace('  name: Twinkle', `  name: ${plan.name}`)
  return text.replaceAll('${TWINKLE_MYSQL_DATABASE:twinkle}', '${TWINKLE_MYSQL_DATABASE:' + databaseName + '}')
    .replaceAll('${TWINKLE_MYSQL_USER:twinkle}', '${TWINKLE_MYSQL_USER:' + databaseUser + '}')
    .replaceAll('${TWINKLE_STORAGE_BUCKET:twinkle}', '${TWINKLE_STORAGE_BUCKET:' + plan.name + '-files}')
    .replaceAll('twinkle:cache:jackson3:v1::', `${plan.name}:cache:jackson3:v1::`)
    .replaceAll('twinkle_boot4_verify_', `${databaseName}_boot4_verify_`)
}

/** Materialize a reviewed plan; exclusive writes prevent accidental overwrites. */
export async function createProject(plan) {
  const findings = await audit(plan.source)
  if (findings.length) throw new Error(`Source audit failed (${findings.length} findings). Run audit before generation.`)
  await fs.mkdir(plan.target)
  for (const file of plan.files) {
    const output = path.join(plan.target, file.target)
    await fs.mkdir(path.dirname(output), { recursive: true })
    let content = await fs.readFile(path.join(plan.source, file.source))
    if (textExtensions.has(path.extname(file.source))) {
      content = Buffer.from(renderProjectText(file.source, content.toString('utf8'), plan))
    }
    await fs.writeFile(output, content, { flag: 'wx' })
  }
  return plan.files.length
}
