import test from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import { checkRuntime } from '../lib/check.mjs';

const password = 'synthetic-password-for-check';
const token = 'synthetic-check-session';
const config = { TWINKLE_PORT: '18081', TWINKLE_FRONTEND_PORT: '5174', TWINKLE_ADMIN_USERNAME: 'fixture-admin', TWINKLE_ADMIN_PASSWORD: password };
const docs = { components: { schemas: { ApiResultString: {}, PageResultListUser: {} } } };
const reply = (body, status = 200) => new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } });
function fixture(overrides = {}) {
  const calls = [];
  const transport = async (url, init) => {
    const u = new URL(url); calls.push({ url, init });
    assert.equal(u.hostname, '127.0.0.1'); assert.equal(init.redirect, 'error'); assert.equal(init.credentials, 'omit');
    if (overrides[u.pathname]) return overrides[u.pathname](url, init);
    if (u.pathname === '/actuator/health') return reply({ status: 'UP' });
    if (['/v3/api-docs', '/api/v3/api-docs'].includes(u.pathname)) return reply(docs);
    if (u.pathname === '/') return new Response('<html><div id="app"></div></html>');
    if (u.pathname === '/login') return reply({ code: 200, token, pwd_expire: false });
    if (u.pathname === '/logout') return reply({ code: 200 });
    if (u.pathname === '/getInfo') return reply({ code: 200, user: { userId: 1 }, roles: [], personalWorkbench: { documentTotal: true } });
    if (u.pathname === '/system/user/list') return reply({ code: 200, rows: [], total: 0 });
    if (u.pathname === '/workbench/todos') return reply(init.headers?.Authorization ? { code: 200, data: [], todoTotal: 0 } : { code: 401 });
    throw new Error('Unexpected fixture route');
  };
  return { calls, transport };
}

test('anonymous default checks only existing HTTP endpoints and never sends stored credentials', async () => {
  const f = fixture();
  const r = await checkRuntime(config, { fetch: f.transport });
  assert.equal(r.status, 'passed'); assert.equal(r.checks.length, 5); assert.equal(r.authenticated, false);
  assert.equal(r.normalLoginAuditMayWrite, false);
  assert.ok(f.calls.every(c => !c.init.body && !c.init.headers?.Authorization));
  assert.ok(!JSON.stringify(r).includes(password)); assert.ok(!JSON.stringify(r).includes(token));
  assert.deepEqual(f.calls.map(c => new URL(c.url).pathname), ['/actuator/health', '/workbench/todos', '/v3/api-docs', '/', '/api/v3/api-docs']);
});

test('backend-only check works without a local config or frontend and honors explicit port', async () => {
  const f = fixture();
  const r = await checkRuntime({}, { port: 18082, noFrontend: true, fetch: f.transport });
  assert.equal(r.frontendPort, null); assert.equal(r.checks.length, 3);
  assert.ok(f.calls.every(c => new URL(c.url).port === '18082'));
});

test('invalid ports and mismatched authenticated target fail before any request', async () => {
  for (const value of [0, 65536, true, 'https://fixture-secret@example.invalid', '1.5']) {
    let calls = 0;
    await assert.rejects(checkRuntime(config, { port: value, fetch: () => { calls++; } }), /Invalid backend port/);
    assert.equal(calls, 0);
  }
  let calls = 0;
  await assert.rejects(checkRuntime(config, { port: 18082, authenticated: true, fetch: () => { calls++; } }), /matching the target backend port/);
  assert.equal(calls, 0);
});

test('explicit authentication verifies ordinary and paged contracts, then only logs out its own token', async () => {
  const f = fixture();
  const r = await checkRuntime(config, { authenticated: true, noFrontend: true, fetch: f.transport });
  assert.equal(r.authenticated, true); assert.equal(r.businessCrudIssued, false); assert.equal(r.normalLoginAuditMayWrite, true);
  assert.equal(JSON.parse(f.calls.find(c => new URL(c.url).pathname === '/login').init.body).password, password);
  const writes = f.calls.filter(c => c.init.method === 'POST');
  assert.deepEqual(writes.map(c => new URL(c.url).pathname), ['/login', '/logout']);
  assert.equal(writes.at(-1).init.headers.Authorization, 'Bearer ' + token);
  assert.ok(!JSON.stringify(r).includes(password)); assert.ok(!JSON.stringify(r).includes(token));
});

test('a query contract failure still logs out the token created by the check', async () => {
  const f = fixture({ '/system/user/list': () => reply({ code: 200, data: [], total: 0 }) });
  await assert.rejects(checkRuntime(config, { authenticated: true, noFrontend: true, fetch: f.transport }), /page rows and total contract/);
  assert.equal(new URL(f.calls.at(-1).url).pathname, '/logout');
  assert.equal(f.calls.at(-1).init.headers.Authorization, 'Bearer ' + token);
});

test('captcha/login failure is not retried or bypassed and never echoes returned error material', async () => {
  const f = fixture({ '/login': () => reply({ code: 500, msg: password }) });
  await assert.rejects(checkRuntime(config, { authenticated: true, noFrontend: true, fetch: f.transport }), e => e.message.includes('captcha') && !e.message.includes(password));
  assert.equal(f.calls.filter(c => new URL(c.url).pathname === '/login').length, 1);
  assert.equal(f.calls.filter(c => new URL(c.url).pathname === '/logout').length, 0);
});

test('a malformed success envelope still cleans up its issued check token', async () => {
  const f = fixture({ '/login': () => reply({ code: 200, token }) });
  await assert.rejects(checkRuntime(config, { authenticated: true, noFrontend: true, fetch: f.transport }), /administrator login/);
  assert.equal(new URL(f.calls.at(-1).url).pathname, '/logout');
});

test('malformed JSON and transport errors use constant diagnostics without response/credential details', async () => {
  for (const response of [() => new Response(password), () => reply(null), () => reply([]), () => { throw new Error(password); }]) {
    const f = fixture({ '/actuator/health': response });
    await assert.rejects(checkRuntime(config, { noFrontend: true, fetch: f.transport }), e => e.message.includes('connection/JSON failed') && !e.message.includes(password));
  }
});

test('unhealthy backend or anonymous permission regression is reported without logging in', async () => {
  for (const override of [{ '/actuator/health': () => reply({ status: 'DOWN' }) }, { '/workbench/todos': () => reply({ code: 200 }) }]) {
    const f = fixture(override);
    await assert.rejects(checkRuntime(config, { authenticated: true, noFrontend: true, fetch: f.transport }), /Runtime check failed/);
    assert.ok(!f.calls.some(c => new URL(c.url).pathname === '/login'));
  }
});

test('frontend pointing to a different API model set fails before authentication', async () => {
  const f = fixture({ '/api/v3/api-docs': () => reply({ components: { schemas: { Unexpected: {} } } }) });
  await assert.rejects(checkRuntime(config, { authenticated: true, fetch: f.transport }), /frontend proxy schema match/);
  assert.ok(!f.calls.some(c => new URL(c.url).pathname === '/login'));
});

test('actual HTTP redirects are refused without requesting their target', async t => {
  let targetHits = 0;
  const target = http.createServer((_req, res) => { targetHits++; res.end('{}'); });
  await new Promise(r => target.listen(0, '127.0.0.1', r));
  const redirect = http.createServer((_req, res) => { res.writeHead(302, { location: `http://127.0.0.1:${target.address().port}/` }); res.end(); });
  await new Promise(r => redirect.listen(0, '127.0.0.1', r));
  t.after(async () => { await Promise.all([new Promise(r => redirect.close(r)), new Promise(r => target.close(r))]); });
  await assert.rejects(checkRuntime({}, { port: redirect.address().port, noFrontend: true }), /Redirects are refused/);
  assert.equal(targetHits, 0);
});
