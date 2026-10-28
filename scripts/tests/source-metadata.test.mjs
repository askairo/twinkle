import test from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs/promises'
import path from 'node:path'
const root=path.resolve(import.meta.dirname,'../..'),pom=await fs.readFile(path.join(root,'pom.xml'),'utf8'),modules=[...pom.matchAll(/<module>([^<]+)<\/module>/g)].map(match=>match[1])
async function walk(folder,suffix){let items;try{items=await fs.readdir(folder,{withFileTypes:true})}catch{return []}const files=[];for(const item of items){const name=path.join(folder,item.name);if(item.isDirectory())files.push(...await walk(name,suffix));else if(item.name.endsWith(suffix))files.push(name)}return files}
const java=(await Promise.all(modules.map(module=>walk(path.join(root,module,'src/main/java'),'.java')))).flat(),legal=/copyright|spdx-license|licensed\s+under|all rights reserved|apache license|gnu general public license|版权所有/i
async function comments(file){const text=await fs.readFile(file,'utf8');return [...text.matchAll(/\/\*\*[\s\S]*?\*\//g)].map(match=>match[0]).filter(block=>!legal.test(block))}
test('project-maintained Java author tags use twinkle without changing third-party copyright blocks',async()=>{assert.ok(java.length>100);let count=0;for(const file of java)for(const block of await comments(file))for(const match of block.matchAll(/^[\t ]*\*[\t ]*@author[\t ]+([^\r\n*]+)/gmi)){count++;assert.equal(match[1].trim(),'twinkle',path.relative(root,file))}assert.ok(count>100)})
test('maintenance dates have ISO day precision; Java versions and runtime template dates remain semantic',async()=>{let count=0;for(const file of java)for(const block of await comments(file))for(const match of block.matchAll(/^[\t ]*\*[\t ]*(?:@(?:date|since)[\t ]+|(?:<p>[\t ]*)?创建日期[\t :：]+)([^\r\n*]+)/gmi)){const value=match[1].trim();if(/^\d+(?:\.\d+){1,2}$/.test(value))continue;count++;assert.match(value,/^\d{4}-\d{2}-\d{2}$/,path.relative(root,file))}assert.ok(count>50)})
