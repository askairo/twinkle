import assert from 'node:assert/strict'
import { randomBytes } from 'node:crypto'
import path from 'node:path'
import { readFile, writeFile } from 'node:fs/promises'
import { settings, database } from './lib/runtime.mjs'

const root = path.resolve(import.meta.dirname, '..')
const config = await settings(root)
if (!/(?:_verify_|_accept_)/.test(config.TWINKLE_MYSQL_DATABASE)) {
  throw new Error('Write smoke tests require an explicitly named _verify_ or _accept_ schema. Do not run them against the primary or production database.')
}
const ownedRuntime = JSON.parse(await readFile(path.join(root, '.twinkle/backend-runtime.json'), 'utf8'))
assert.ok(ownedRuntime.database === config.TWINKLE_MYSQL_DATABASE && ownedRuntime.port === Number(config.TWINKLE_PORT), 'The running backend does not match the selected isolated test schema. No HTTP writes were attempted.')
const base = `http://127.0.0.1:${config.TWINKLE_PORT}`
const stamp = Date.now().toString(36)
let token
let userToken
const checks = []
const cleanup = []
const mark = name => { checks.push(name); console.log(`PASS ${name}`) }

async function call(route, { method = 'GET', body, as = token, expect = 200 } = {}) {
  const response = await fetch(`${base}${route}`, { method, headers: {
    ...(as ? { Authorization: `Bearer ${as}` } : {}), ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
  }, body: body === undefined ? undefined : JSON.stringify(body), signal: AbortSignal.timeout(15_000) })
  const payload = await response.json()
  if (expect === 'denied') { assert.notEqual(payload.code, 200, `Expected denial for ${route}`); return payload }
  assert.equal(payload.code, expect, `Unexpected API result for ${route}: ${payload.msg || response.status}`)
  return payload
}

async function login(username, password) {
  const result = await call('/login', { method: 'POST', body: { username, password, code: '', uuid: '' }, as: null })
  assert.equal(typeof result.token, 'string')
  return result.token
}
const rows = result => result.rows || result.data || []
const db = await database(config)
async function node(id) {
  const [result] = await db.connection.execute('SELECT current_node_key FROM biz_workflow WHERE biz_model=? AND biz_id=?', ['biz_application', id])
  return result[0]?.current_node_key || ''
}
async function application(skipReview) {
  const body = { title: `Twinkle workflow verification ${stamp}`, content: 'Verified by the real HTTP smoke test.', reviewer: config.TWINKLE_ADMIN_USERNAME, approver: config.TWINKLE_ADMIN_USERNAME, skipReview }
  return (await call('/demo/applications', { method: 'POST', body })).data
}
async function approval(id, state, target) {
  return call('/activiti/workflow/approval', { method: 'POST', body: { bizModel: 'biz_application', bizId: id, state, remark: 'Twinkle verification', ...(target ? { toTaskDefinitionKey: target } : {}) } })
}

try {
  await call('/system/user/list', { as: null, expect: 401 })
  token = await login(config.TWINKLE_ADMIN_USERNAME, config.TWINKLE_ADMIN_PASSWORD)
  const info = await call('/getInfo')
  assert.equal(info.user.userId, 1)
  assert.equal('password' in info.user, false)
  assert.equal('historyPwd' in info.user, false)
  assert.ok(info.permissions.includes('*:*:*'))
  assert.ok((await call('/getRouters')).data.length > 0)
  mark('real login, permissions, menus and credential redaction')

  for (const route of ['/system/user/list', '/system/role/list', '/system/dept/list', '/system/menu/list', '/system/post/list', '/system/dict/type/list', '/system/config/list', '/monitor/job/list', '/workbench/list', '/processDefinition/list']) {
    await call(route)
  }
  mark('all initialized foundation query APIs')

  const role = { roleName: `Verification ${stamp}`, roleKey: `verify_${stamp}`, roleSort: 9, status: '0', dataScope: '1', menuCheckStrictly: true, deptCheckStrictly: true, menuIds: [1, 100, 1000], deptIds: [] }
  await call('/system/role', { method: 'POST', body: role })
  const roleId = rows(await call(`/system/role/list?roleName=${encodeURIComponent(role.roleName)}`))[0].roleId
  cleanup.push(() => call(`/system/role/${roleId}`, { method: 'DELETE' }))
  await call('/system/role', { method: 'PUT', body: { ...role, roleId, roleSort: 10 } })
  assert.equal((await call(`/system/role/${roleId}`)).data.roleSort, 10)
  mark('role create, update and detail')

  const person = { userName: `verify_${stamp}`, nickName: 'Twinkle verification user', deptId: 101, password: randomBytes(12).toString('hex'), roleIds: [roleId], postIds: [1], status: '0', sex: '2' }
  await call('/system/user', { method: 'POST', body: person })
  const personId = rows(await call(`/system/user/list?userName=${person.userName}`))[0].userId
  cleanup.push(() => call(`/system/user/${personId}`, { method: 'DELETE' }))
  await call('/system/user', { method: 'PUT', body: { ...person, userId: personId, nickName: 'Twinkle verification updated' } })
  assert.equal((await call(`/system/user/${personId}`)).data.nickName, 'Twinkle verification updated')
  userToken = await login(person.userName, person.password)
  await call('/system/user/list', { as: userToken })
  await call('/system/config/list', { as: userToken, expect: 'denied' })
  await call('/processDefinition/list', { as: userToken, expect: 'denied' })
  mark('personnel CRUD and enforced non-admin method permissions')

  const department = { parentId: 100, deptName: `验证部门${stamp}`, orderNum: 99, status: '0' }
  await call('/system/dept', { method: 'POST', body: department })
  const deptId = rows(await call(`/system/dept/list?deptName=${encodeURIComponent(department.deptName)}`))[0].deptId
  cleanup.push(() => call(`/system/dept/${deptId}`, { method: 'DELETE' }))
  await call('/system/dept', { method: 'PUT', body: { ...department, deptId, orderNum: 98 } })
  assert.equal((await call(`/system/dept/${deptId}`)).data.orderNum, 98)
  mark('company organization/departments CRUD')

  const menu = { menuName: `验证菜单${stamp}`, parentId: 1, orderNum: 99, path: `verify-${stamp}`, component: 'system/config/index', menuType: 'C', perms: 'twinkle:verify:list', isFrame: '1', isCache: '0', visible: '0', status: '0' }
  await call('/system/menu', { method: 'POST', body: menu })
  const menuId = rows(await call(`/system/menu/list?menuName=${encodeURIComponent(menu.menuName)}`))[0].menuId
  cleanup.push(() => call(`/system/menu/${menuId}`, { method: 'DELETE' }))
  await call('/system/menu', { method: 'PUT', body: { ...menu, menuId, orderNum: 98 } })
  assert.equal((await call(`/system/menu/${menuId}`)).data.orderNum, 98)
  mark('menu CRUD')

  const type = { dictName: `验证字典${stamp}`, dictType: `twinkle_verify_${stamp}`, status: '0' }
  await call('/system/dict/type', { method: 'POST', body: type })
  const dictId = rows(await call(`/system/dict/type/list?dictType=${type.dictType}`))[0].dictId
  cleanup.push(() => call(`/system/dict/type/${dictId}`, { method: 'DELETE' }))
  const value = { dictType: type.dictType, dictLabel: '验证值', dictValue: 'verified', dictSort: 1, status: '0', isDefault: 'N', listClass: 'primary' }
  await call('/system/dict/data', { method: 'POST', body: value })
  const dictCode = rows(await call(`/system/dict/data/list?dictType=${type.dictType}`))[0].dictCode
  cleanup.push(() => call(`/system/dict/data/${dictCode}`, { method: 'DELETE' }))
  await call('/system/dict/data', { method: 'PUT', body: { ...value, dictCode, dictLabel: '已验证' } })
  assert.equal(rows(await call(`/system/dict/data/type/${type.dictType}`))[0].dictLabel, '已验证')
  mark('dictionary type, values and cache refresh')

  const setting = { configName: `验证配置${stamp}`, configKey: `twinkle.verify.${stamp}`, configValue: 'first', configType: 'N' }
  await call('/system/config', { method: 'POST', body: setting })
  const configId = rows(await call(`/system/config/list?configKey=${setting.configKey}`))[0].configId
  cleanup.push(() => call(`/system/config/${configId}`, { method: 'DELETE' }))
  await call('/system/config', { method: 'PUT', body: { ...setting, configId, configValue: 'updated' } })
  const read = await call(`/system/config/configKey/${setting.configKey}`)
  assert.equal(read.msg === 'updated' || read.data === 'updated', true)
  mark('system configuration CRUD and cache coherence')
  const captchaSetting = rows(await call('/system/config/list?configKey=sys.account.captchaEnabled'))[0]
  const restoreCaptcha = () => call('/system/config', { method: 'PUT', body: { ...captchaSetting, configValue: 'false' } })
  cleanup.push(restoreCaptcha)
  await call('/system/config', { method: 'PUT', body: { ...captchaSetting, configValue: 'true' } })
  const captcha = await call('/captchaImage', { as: null })
  assert.equal(captcha.captchaEnabled, true)
  assert.ok(captcha.uuid && captcha.img)
  await call('/login', { method: 'POST', as: null, expect: 'denied', body: { username: config.TWINKLE_ADMIN_USERNAME, password: config.TWINKLE_ADMIN_PASSWORD, code: '', uuid: '' } })
  await restoreCaptcha()
  assert.deepEqual((await call('/system/dict/data/type/__twinkle_missing_dict__')).data, [])
  const workflowRoles = (await call('/system/dict/data/type/workflow_role')).data || []
  assert.ok(workflowRoles.some(row => row.dictLabel === 'bizExample_review_role' && String(row.dictValue || '').trim()), 'workflow_role review assignee seeded')
  assert.ok(workflowRoles.some(row => row.dictLabel === 'bizExample_approve_role' && String(row.dictValue || '').trim()), 'workflow_role approve assignee seeded')
  mark('captcha switch is enforced; missing dicts stay empty; workflow_role demo assignees are seeded')

  const fileContent = `Twinkle storage verification ${stamp}`
  const form = new FormData(); form.append('file', new Blob([fileContent], { type: 'text/plain' }), 'twinkle-verification.txt')
  const uploaded = await fetch(`${base}/oss/upload`, { method: 'POST', headers: { Authorization: `Bearer ${token}` }, body: form }).then(response => response.json())
  assert.equal(uploaded.code, 200, 'MinIO upload failed')
  const fileId = uploaded.data
  const download = await fetch(`${base}/oss/download?fileId=${encodeURIComponent(fileId)}`, { headers: { Authorization: `Bearer ${token}` } })
  assert.equal(await download.text(), fileContent)
  const link = (await call(`/oss/url?fileId=${encodeURIComponent(fileId)}`)).data
  assert.equal(await fetch(link).then(response => response.text()), fileContent)
  assert.equal((await fetch(`${config.TWINKLE_MINIO_ENDPOINT}/${config.TWINKLE_STORAGE_BUCKET}/${fileId}`)).status, 403)
  await call(`/oss/download?fileId=${encodeURIComponent(fileId)}`, { as: userToken, expect: 'denied' })
  mark('private MinIO upload, byte-identical download, presigned URL and access isolation')

  const id = await application(false)
  await call(`/demo/applications/${id}/submit`, { method: 'POST' })
  assert.ok((await node(id)).includes('task_review'))
  const initialProgress = rows(await call(`/activiti/workflow/approval/progress?bizModel=biz_application&bizId=${id}`))
  assert.ok(initialProgress.some(step => step.taskDefKey === 'task_review' && step.flowStatus === '3'))
  await call(`/demo/applications/${id}/submit`, { method: 'POST', expect: 'denied' })
  await call('/activiti/workflow/approval', { method: 'POST', as: userToken, expect: 'denied', body: { bizModel: 'biz_application', bizId: id, state: 1 } })
  await call('/activiti/workflow/approval', { method: 'POST', expect: 'denied', body: { bizModel: 'biz_application', bizId: id, state: 0, toTaskDefinitionKey: 'task_approval' } })
  assert.ok((await node(id)).includes('task_review'))
  await approval(id, 0)
  assert.equal((await call(`/demo/applications/${id}`)).data.status, 'returned')
  await call(`/demo/applications/${id}/submit`, { method: 'POST' })
  await approval(id, 1)
  assert.ok((await node(id)).includes('task_approval'))
  const targets = (await call(`/activiti/workflow/approval/rollback-targets?bizModel=biz_application&bizId=${id}`)).data
  assert.ok(targets.includes('task_review') && targets.includes('task_applicant_node'))
  await approval(id, 0, 'task_review')
  assert.ok((await node(id)).includes('task_review'))
  await approval(id, 1)
  await approval(id, 0, 'task_applicant_node')
  assert.equal((await call(`/demo/applications/${id}`)).data.status, 'returned')
  await call(`/demo/applications/${id}/submit`, { method: 'POST' })
  await approval(id, 1); await approval(id, 1)
  assert.equal((await call(`/demo/applications/${id}`)).data.status, 'approved')
  await call(`/activiti/workflow/approval/record?bizModel=biz_application&bizId=${id}`)
  mark('real Activiti submit, previous/historical rejection, resubmission, completion and illegal-action denial')

  const skipped = await application(true)
  await call(`/demo/applications/${skipped}/submit`, { method: 'POST' })
  assert.ok((await node(skipped)).includes('task_approval'))
  const skippedProgress = rows(await call(`/activiti/workflow/approval/progress?bizModel=biz_application&bizId=${skipped}`))
  assert.ok(skippedProgress.some(step => step.taskDefKey === 'task_review' && step.flowStatus === '9'))
  assert.equal((await call(`/activiti/workflow/approval/rollback-targets?bizModel=biz_application&bizId=${skipped}`)).data.includes('task_review'), false)
  await approval(skipped, 1)
  assert.equal((await call(`/demo/applications/${skipped}`)).data.status, 'approved')
  mark('expression skip excludes unexecuted nodes from rollback targets')

  const result = { database: config.TWINKLE_MYSQL_DATABASE, mysqlVersion: db.version, verifiedAt: new Date().toISOString(), checks, workflows: [id, skipped] }
  await writeFile(path.join(root, '.twinkle/smoke-result.json'), JSON.stringify(result, null, 2))
  console.log(`Verified ${checks.length} real HTTP/database scenarios. Credentials and tokens were not printed.`)
} finally {
  // Reverse dependencies: dictionary values before types, user before its role.
  for (const action of cleanup.reverse()) { try { await action() } catch { console.error('A verification fixture could not be removed; inspect local logs without exposing credentials.') } }
  if (userToken) { try { await call('/logout', { method: 'POST', as: userToken }) } catch { /* expired */ } }
  if (token) { try { await call('/logout', { method: 'POST' }) } catch { /* expired */ } }
  await db.connection.end()
}
