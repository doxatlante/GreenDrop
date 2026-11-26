const fs=require('fs');
function clean(s){return s.replace(/<script[\s\S]*?<\/script>/gi,'').replace(/<style[\s\S]*?<\/style>/gi,'').replace(/<[^>]+>/g,' ').replace(/&nbsp;/g,' ').replace(/&amp;/g,'&').replace(/\s+/g,' ').trim()}
function report(file,label){try{const h=fs.readFileSync(file,'utf8');console.log('=== '+label+' size='+h.length+' ===');console.log('title:',(h.match(/<title[^>]*>([\s\S]*?)<\/title>/i)||[])[1]);console.log('desc:',(h.match(/<meta[^>]+name=["']description["'][^>]+content=["']([^"']*)/i)||[])[1]);const heads=[...h.matchAll(/<(h[1-3])[^>]*>([\s\S]*?)<\/\1>/gi)].map(m=>m[1]+': '+clean(m[2])).slice(0,60);console.log(heads.join('\n'));console.log('images:',(h.match(/<img\b/gi)||[]).length,'forms:',(h.match(/<form\b/gi)||[]).length,'links:',(h.match(/<a\b/gi)||[]).length);const txt=clean(h);console.log('has price:',/\d+\s*(руб|₽)/.test(txt),'has reviews:',/отзыв/i.test(txt),'has guarantee:',/гарант/i.test(txt),'has calc:',/рассчитать|калькулятор/i.test(txt),'has faq:',/вопрос/i.test(txt));console.log('text sample:',txt.slice(0,1200));}catch(e){console.log(label,'ERR',e.message)}}
report('_comp_shilova.html','SHILOVA');
report('_comp_gd.html','GREENDROP_ORIG');
report('index.html','CURRENT_SITE');
console.log('=== CURRENT CHECKS ===');
const cur=fs.readFileSync('index.html','utf8');
console.log('placeholders:',[...cur.matchAll(/\[[^\]]+\]/g)].map(m=>m[0]));
console.log('broken img src empty:',(cur.match(/<img[^>]+src=["']["']/gi)||[]).length);
console.log('img urls:',[...cur.matchAll(/<img[^>]+src=["']([^"']+)/gi)].map(m=>m[1]));
console.log('ids:',[...cur.matchAll(/id=["']([^"']+)/gi)].map(m=>m[1]));
console.log('anchor targets ok:',[...cur.matchAll(/href=["']#([^"']+)/gi)].map(m=>m[1]+':'+cur.includes('id="'+m[1]+'"')||cur.includes("id='"+m[1]+"'")));
