const fs=require('fs');
const h=fs.readFileSync('_iqpoliv.html','utf8');
const parts=h.split('href=');
const out=[];
for(const p of parts.slice(1)){const q=p[0];const e=p.indexOf(q,1);if(e>0)out.push(p.slice(1,e));}
console.log([...new Set(out)].join(' | '));
