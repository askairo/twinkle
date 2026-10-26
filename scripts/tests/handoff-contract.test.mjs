import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs/promises'
import path from 'node:path'
const root=path.resolve(import.meta.dirname,'../..'),read=file=>fs.readFile(path.join(root,file),'utf8')
async function walk(folder){let entries;try{entries=await fs.readdir(folder,{withFileTypes:true})}catch{return []}const files=[];for(const entry of entries){const full=path.join(folder,entry.name);if(entry.isDirectory())files.push(...await walk(full));else if(entry.name.endsWith('.java')||entry.name.endsWith('.vm'))files.push(full)}return files}
test('MCP defaults closed in base configuration and neither tools nor the transport implicitly opt in',async()=>{
  const config=await read('twinkle-admin/src/main/resources/application.yml');assert.match(config,/enabled:\s*\$\{TWINKLE_MCP_ENABLED:false\}/)
  for(const file of ['config/McpSecurityConfiguration.java','tool/system/SystemDirectoryMcpTools.java','tool/workbench/TodoStatsMcpTools.java']){const source=await read('twinkle-mcp/src/main/java/com/twinkle/mcp/'+file);assert.match(source,/@ConditionalOnProperty\(name = "spring.ai.mcp.server.enabled", havingValue = "true"\)/)}
  const security=await read('twinkle-framework/src/main/java/com/twinkle/framework/config/SecurityConfig.java');assert.doesNotMatch(security,/requestMatchers\("\/mcp"\)\.permitAll/);assert.match(security,/MCP_AUTHENTICATED_REQUEST/)
})
test('MCP adapters use public AppServices rather than cross-module Services or Mappers',async()=>{
  const files=await walk(path.join(root,'twinkle-mcp/src/main/java'));assert.ok(files.length>=4)
  for(const file of files){const source=await fs.readFile(file,'utf8');assert.doesNotMatch(source,/import com\.twinkle\.(system|workbench|activiti)\.(?:service|mapper)\./,path.relative(root,file))}
})
test('all explicitly annotated Excel models/templates exclude unannotated fields',async()=>{
  const pom=await read('pom.xml'),modules=[...pom.matchAll(/<module>([^<]+)<\/module>/g)].map(match=>match[1]);let count=0
  for(const module of modules)for(const folder of ['src/main/java','src/main/resources/vm'])for(const file of await walk(path.join(root,module,folder))){const source=await fs.readFile(file,'utf8');if(/@ExcelProperty\s*\(/.test(source)){count++;assert.match(source,/@ExcelIgnoreUnannotated\b/,path.relative(root,file))}}
  assert.ok(count>=30)
})
