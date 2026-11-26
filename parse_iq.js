const fs=require('fs');
let h=fs.readFileSync('_iqpoliv.html','utf8');
let t=h.replace(/<script[\s\S]*?<\/script>/gi,'').replace(/<style[\s\S]*?<\/style>/gi,'').replace(/<[^>]+>/g,' ').replace(/&nbsp;/g,' ').replace(/\s+/g,' ');
let low=t.toLowerCase();
let keys=['калькулятор','площад','что поливать','источник воды','расчёт стоимости','шаг'];
for(let k of keys){let p=low.indexOf(k);console.log('KEY',k,p);if(p>=0)console.log(t.slice(Math.max(0,p-300),p+2500));}
console.log('LEN',t.length);
