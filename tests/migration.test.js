const test=require('node:test'),assert=require('node:assert/strict'),c=require('../app/src/main/assets/core.js');
test('compact migration replaces subject libraries and maps historical source tag ids',()=>{
 let raw='';const compact=require('../app/src/main/assets/knowledge/k12-libraries.json');
 const oldCn={id:'old-cn',name:'旧语文',subject:'语文',tags:[{id:'legacy.cn.1',name:'课文里的一种识字方法',kind:'knowledge',subject:'语文'}]};
 const oldMath={id:'old-math',name:'旧数学',subject:'数学',tags:[{id:'legacy.math.1',name:'旧分数知识',kind:'knowledge',subject:'数学'}]};
 const english={id:'english',name:'英语',subject:'英语',tags:[{id:'cne_p001',name:'英文',kind:'knowledge',subject:'英语'}]};
 const cn={...compact[0],tags:[{...compact[0].tags[0],source_ids:['legacy.cn.1']},...compact[0].tags.slice(1)]};
 const math={...compact[1],tags:[{...compact[1].tags[0],source_ids:['legacy.math.1']},...compact[1].tags.slice(1)]};
 let s=c.createStore(()=>raw,v=>(raw=v,true),[...oldCn.tags,...oldMath.tags,...english.tags]);const a=s.profile('A').id;
 const q={question:'q',grading_status:'incorrect',tags:['legacy.cn.1','legacy.math.1','cne_p001']};s.save(a,{questions:[q]});
 const next=[english,cn,math],map={'legacy.cn.1':cn.tags[0].id,'legacy.math.1':math.tags[0].id};s.setLibraries(next,map);s=c.createStore(()=>raw,v=>(raw=v,true),next.flatMap(l=>l.tags));
 assert.deepEqual(s.libraries().map(l=>l.id),['english',cn.id,math.id]);assert.deepEqual(s.rows(a)[0].tags,[cn.tags[0].id,math.tags[0].id,'cne_p001']);assert.equal(s.rows(a)[0].question,'q');
});
test('English compact library maps every old English topic id',()=>{
 const compact=require('../app/src/main/assets/knowledge/k12-libraries.json').find(l=>l.subject==='英语');
 const source=require('../app/src/main/assets/knowledge/registry.json').filter(t=>t.id.startsWith('cne_p'));
 const mapped=new Set(compact.tags.flatMap(t=>t.source_ids||[]));
 assert.equal(compact.knowledge_count,63);assert.equal(source.length,208);
 assert.ok(source.every(t=>mapped.has(t.id)));
});
