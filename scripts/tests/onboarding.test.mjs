import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
const repo=path.resolve(import.meta.dirname,'../..');

/** @param t temporary-fixture owner @return clean CLI directory containing no local configs or npm dependencies */
async function cleanCli(t) {
  const root=await fs.mkdtemp(path.join(os.tmpdir(),'twinkle-onboarding-'));
  t.after(()=>fs.rm(root,{recursive:true,force:true}));
  for(const file of ['scripts/twinkle.mjs','scripts/lib/check.mjs','scripts/lib/runtime.mjs','scripts/lib/scaffold.mjs','scripts/lib/toolchain.mjs']) {
    const target=path.join(root,file);await fs.mkdir(path.dirname(target),{recursive:true});await fs.copyFile(path.join(repo,file),target);
  }
  const run=(...args)=>spawnSync(process.execPath,['scripts/twinkle.mjs',...args],{cwd:root,env:{PATH:process.env.PATH,SystemRoot:process.env.SystemRoot,TEMP:process.env.TEMP},encoding:'utf8',windowsHide:true,timeout:15000});
  return {root,run};
}

test('help and check help work in a directory with no private files or node_modules',async t=>{
  const {root,run}=await cleanCli(t);
  for(const args of [[],['check','--help']]) {const r=run(...args);assert.equal(r.status,0,r.stderr);assert.match(r.stdout,/check/);}
  await assert.rejects(fs.access(path.join(root,'.twinkle')),{code:'ENOENT'});
  await assert.rejects(fs.access(path.join(root,'node_modules')),{code:'ENOENT'});
});

test('a clean copied CLI generates private config without dependencies, never prints secrets and preserves edits',async t=>{
  const {root,run}=await cleanCli(t);
  const r=run('configure','--port','18081','--frontend-port','5174');assert.equal(r.status,0,r.stderr);
  const file=path.join(root,'.twinkle/env.json'),config=JSON.parse(await fs.readFile(file,'utf8'));
  for(const key of ['TWINKLE_ADMIN_PASSWORD','TWINKLE_TOKEN_SECRET','TWINKLE_MYSQL_PASSWORD','TWINKLE_MINIO_SECRET_KEY'])assert.ok(!r.stdout.includes(config[key]));
  config.TWINKLE_PORT='18082';await fs.writeFile(file,JSON.stringify(config));const before=await fs.readFile(file);
  const again=run('configure','--port','18083');assert.equal(again.status,0,again.stderr);assert.deepEqual(await fs.readFile(file),before);
});

test('bad or unsupported CLI inputs do not print values or send credentials',async t=>{
  const {run}=await cleanCli(t),secret='synthetic-not-a-cli-password';
  for(const args of [['check','--password',secret],['check','--port',secret],['check','--authenticated','false'],['check',secret]]) {
    const r=run(...args);assert.notEqual(r.status,0);assert.ok(!(r.stdout+r.stderr).includes(secret));
  }
});

test('malformed local check config never leaks parser excerpts',async t=>{
  const {root,run}=await cleanCli(t),secret='synthetic-private-json-material';
  const file=path.join(root,'bad.json');await fs.writeFile(file,'{"TWINKLE_ADMIN_PASSWORD":"'+secret+'",broken');
  const r=run('check','--config',file);assert.equal(r.status,1);assert.ok(!(r.stdout+r.stderr).includes(secret));assert.match(r.stderr,/unavailable or invalid/);
});

test('onboarding and business guides document actual contracts and one complete installation',async()=>{
  const guide=await fs.readFile(path.join(repo,'docs/new-machine.md'),'utf8'),business=await fs.readFile(path.join(repo,'docs/business-module.md'),'utf8');
  assert.match(guide,/npm ci/);assert.match(guide,/check --authenticated/);assert.match(guide,/非空机认证/);assert.match(guide,/不重复`deps`/);
  assert.match(business,/PageResult<List<RowVO>>/);assert.match(business,/Controller → AppService → Service → Mapper/);assert.match(business,/src\/features\/workspace\/model.ts/);
  const db=await fs.readFile(path.join(repo,'database/README.md'),'utf8');
  assert.match(db,/install\.sql/);assert.match(db,/B29__twinkle_install\.sql/);
  assert.doesNotMatch(db,/B28__twinkle_install\.sql/);
  assert.doesNotMatch(db,/B27__twinkle_install\.sql/);
  assert.doesNotMatch(db,/B26__twinkle_install\.sql/);
  assert.doesNotMatch(db,/B23__twinkle_install\.sql/);assert.doesNotMatch(db,/B22__twinkle_install\.sql/);
  assert.doesNotMatch(db,/B21__twinkle_install\.sql/);assert.doesNotMatch(db,/B20__twinkle_install\.sql/);
  assert.doesNotMatch(db,/B14__twinkle_install\.sql/);assert.doesNotMatch(db,/B13__twinkle_install\.sql/);
  assert.match(db,/完整的最终表结构与必要种子/);assert.match(db,/wipe/);
  assert.match(db,/强制/);assert.doesNotMatch(db,/\| V\d+__/);
});
