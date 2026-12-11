// Offline UI smoke checks; no device access or flight-control functionality.
import { readFileSync } from 'node:fs';
import assert from 'node:assert/strict';
import test from 'node:test';
import vm from 'node:vm';
const html=readFileSync(new URL('../index.html',import.meta.url),'utf8');
const script=html.match(/<script>([\s\S]*?)<\/script>/)[1];
const dict=JSON.parse(script.match(/const messages=(\{[^\n]+\});/)[1]);
test('localization keys in both languages',()=>{
 for(const [,key] of html.matchAll(/data-i18n="([^"]+)"/g)){assert.ok(dict.ru[key],key);assert.ok(dict.en[key],key)}
 assert.deepEqual(Object.keys(dict.ru).sort(),Object.keys(dict.en).sort());
});
test('all navigation targets exist and identifiers are unique',()=>{
 const ids=[...html.matchAll(/\bid="([^"]+)"/g)].map(m=>m[1]);assert.equal(new Set(ids).size,ids.length);
 for(const [,target] of html.matchAll(/href="#([^"]+)"/g))assert.ok(ids.includes(target),target);
});
test('script parses; local appearance backups accept only supported values',()=>{
 new vm.Script(script);
 const fn=script.match(/function validateAppearance\(data\)\{[\s\S]*?\n\}/)[0];
 const valid=vm.runInNewContext(fn+'\nvalidateAppearance');
 const data={format:'inav-mobile-appearance-v1',lang:'ru',theme:'dark',size:'normal'};
 assert.equal(valid(data),true);
 assert.equal(valid({...data,lang:'en',theme:'light',size:'large'}),true);
 for(const bad of [null,[],{}, {...data,lang:'xx'}, {...data,theme:'other'}, {...data,size:'bad'}, {...data,extra:1}])assert.equal(valid(bad),false);
});
test('offline UI contains no remote resource references',()=>{
 assert.doesNotMatch(html,/<(?:script|img|link|iframe)\b[^>]*(?:src|href)="https?:/i);
});
