const test=require('node:test'),assert=require('node:assert/strict'),c=require('../app/src/main/assets/core.js');
const tag={id:'math.fraction',name:'分数',kind:'knowledge'};
test('knowledge deletion persists and preserves questions; new subjects and dates survive restart',()=>{
 let raw='';const open=tags=>c.createStore(()=>raw,s=>{raw=s;return true},tags);let s=open([tag]);const id=s.profile('学生').id;
 s.save(id,{questions:[{question:'1/2+1/3',grading_status:'incorrect',tags:[tag.id]}],subject:'数学',assignment_date:'2026-11-20'});
 s.setLibraries([]);s=open([]);assert.equal(s.rows(id).length,1);assert.deepEqual(s.rows(id)[0].tags,[]);assert.equal(s.rows(id)[0].subject,'数学');assert.equal(s.rows(id)[0].assignment_date,'2026-11-20');assert.deepEqual(s.libraries(),[]);
});
test('duplicate imported IDs rejected and impossible dates discarded',()=>{assert.throws(()=>c.validateLibraries([{id:'a',name:'数学',tags:[tag,tag]}]));assert.equal(c.validDate('2026-02-30'),false)});
test('AI metadata available without a knowledge library or a classification call',async()=>{
 let calls=0;const send=async()=>{calls++;return JSON.stringify({choices:[{finish_reason:'stop',message:{content:JSON.stringify({subject:'数学',assignment_date:'2026-11-20',questions:[{number:'1',question:'1+1',student_answer:'3',correct_answer:null,grading_status:'incorrect',teacher_evidence:'红叉',context:null}]})}}]})};
 const out=await c.analyze(['data:image/png;base64,AAAA'],{api_key:'test',model:'mock',base_url:'https://example.com/v1',format:'schema'},[],send);
 assert.equal(calls,1);assert.equal(out.subject,'数学');assert.equal(out.assignment_date,'2026-11-20');assert.deepEqual(out[0].tags,[]);
});
