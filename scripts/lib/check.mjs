/**
 * Inspect an already-running loopback instance without starting/stopping services or business CRUD.
 * @param {object} config Private local settings; never returned or included in errors.
 * @param {object} options Explicit ports, optional login and injectable HTTP transport for unit fixtures.
 * @return {Promise<object>} Secret-free check names and endpoint ports; throws only safe diagnostics.
 */
export async function checkRuntime(config = {}, options = {}) {
  const port = (value, name) => {
    if (!['string', 'number'].includes(typeof value) || typeof value === 'string' && !/^\d+$/.test(value)) {
      throw new Error(`Invalid ${name}; use a port from 1 to 65535.`);
    }
    const n = Number(value);
    if (!Number.isInteger(n) || n < 1 || n > 65535) throw new Error(`Invalid ${name}; use a port from 1 to 65535.`);
    return n;
  };
  const backendPort = port(options.port ?? config.TWINKLE_PORT ?? 8080, 'backend port');
  const frontendPort = options.noFrontend ? null : port(options.frontendPort ?? config.TWINKLE_FRONTEND_PORT ?? 5173, 'frontend port');
  const authenticated = options.authenticated === true;
  if (authenticated && (backendPort !== port(config.TWINKLE_PORT, 'configured backend port')
      || typeof config.TWINKLE_ADMIN_USERNAME !== 'string' || !config.TWINKLE_ADMIN_USERNAME
      || typeof config.TWINKLE_ADMIN_PASSWORD !== 'string' || !config.TWINKLE_ADMIN_PASSWORD)) {
    throw new Error('Authenticated check requires local administrator settings matching the target backend port; no credentials were sent.');
  }
  const transport = options.fetch ?? globalThis.fetch;
  const backend = `http://127.0.0.1:${backendPort}`;
  const frontend = frontendPort ? `http://127.0.0.1:${frontendPort}` : null;
  const checks = [];
  let token;
  /** @param label safe diagnostic name @param ok condition @return {void} Record success or fail closed. */
  function verify(label, ok) {
    if (!ok) throw new Error(`Runtime check failed: ${label}. Check the selected instance and its local logs; no response body was printed.`);
    checks.push(label);
  }
  /** @param origin fixed loopback origin @param route fixed public path @param init request options @return parsed HTTP/body without logging */
  async function request(origin, route, init = {}) {
    try {
      const response = await transport(origin + route, { ...init, redirect: 'error', credentials: 'omit', signal: AbortSignal.timeout(10000) });
      const body = await response.json();
      if (!body || typeof body !== 'object' || Array.isArray(body)) throw new Error('Expected JSON object');
      return { status: response.status, body };
    } catch {
      throw new Error('Runtime check connection/JSON failed; confirm loopback ports, readiness and API proxy. Redirects are refused and credentials are not printed.');
    }
  }
  /** @param route fixed backend query path @return response with success business code */
  async function authorized(route) {
    const result = await request(backend, route, { headers: { Authorization: 'Bearer ' + token } });
    verify('authenticated query ' + route.split('?')[0], result.status === 200 && result.body.code === 200);
    return result.body;
  }
  const health = await request(backend, '/actuator/health');
  verify('backend health UP', health.status === 200 && health.body.status === 'UP');
  const anonymous = await request(backend, '/workbench/todos');
  verify('anonymous request denied', [200, 401].includes(anonymous.status) && anonymous.body.code === 401);
  const docs = await request(backend, '/v3/api-docs');
  const schemas = Object.keys(docs.body.components?.schemas ?? {}).sort();
  verify('current API response schemas', docs.status === 200 && schemas.some(x => x.startsWith('ApiResult')) && schemas.some(x => x.startsWith('PageResult')));
  if (frontend) {
    let page, html;
    try {
      page = await transport(frontend + '/', { redirect: 'error', credentials: 'omit', signal: AbortSignal.timeout(10000) });
      html = await page.text();
    } catch { throw new Error('Frontend is not reachable at the selected loopback port; redirects are refused.'); }
    verify('frontend HTML', page.status === 200 && /id=["']app["']/.test(html));
    const proxy = await request(frontend, '/api/v3/api-docs');
    verify('frontend proxy schema match', proxy.status === 200 && JSON.stringify(Object.keys(proxy.body.components?.schemas ?? {}).sort()) === JSON.stringify(schemas));
  }
  try {
    if (authenticated) {
      const login = await request(backend, '/login', { method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: config.TWINKLE_ADMIN_USERNAME, password: config.TWINKLE_ADMIN_PASSWORD, code: '', uuid: '' }) });
      // Retain only this check's issued token for cleanup, including malformed-success envelopes.
      if (typeof login.body.token === 'string' && login.body.token) token = login.body.token;
      verify('administrator login (captcha must permit this check)', login.status === 200 && login.body.code === 200 && !!token && Object.hasOwn(login.body, 'pwd_expire'));
      const info = await authorized('/getInfo');
      verify('session fields and password omission', !!info.user && Array.isArray(info.roles) && !Object.hasOwn(info, 'data')
        && !Object.hasOwn(info.user, 'password') && !Object.hasOwn(info.user, 'historyPwd'));
      const rows = await authorized('/system/user/list?pageNum=1&pageSize=1');
      verify('page rows and total contract', Array.isArray(rows.rows) && Number.isSafeInteger(rows.total) && rows.total >= 0 && !Object.hasOwn(rows, 'data'));
      const todos = await authorized('/workbench/todos');
      verify('personal workbench contract', Array.isArray(todos.data)
        && (!info.personalWorkbench?.documentTotal || Number.isSafeInteger(todos.todoTotal) && todos.todoTotal >= 0));
    }
  } finally {
    if (token) {
      const logout = await request(backend, '/logout', { method: 'POST', headers: { Authorization: 'Bearer ' + token } });
      verify('own check session logged out', logout.status === 200 && logout.body.code === 200);
      token = undefined;
    }
  }
  return { status: 'passed', backendPort, frontendPort, authenticated, businessCrudIssued: false,
    normalLoginAuditMayWrite: authenticated, checks };
}
