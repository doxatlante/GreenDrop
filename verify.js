const fs=require('fs');
const files=['index.html','uslugi.html','avtopoliv.html','gazon.html','blagoustroystvo.html','dizayn.html','osveshenie.html','uhod.html','privacy.html'];
for(const f of files){const h=fs.readFileSync(f,'utf8');const a=h.indexOf('<style>');const b=h.indexOf('</style>');const sl=(a>=0&&b>a)?(b-a):0;console.log(f+' len='+h.length+' style='+sl+' fonts='+h.includes('Cormorant+Garamond')+' dropdown='+h.includes('dropdown-menu')+' oldHeader='+h.includes('<div class=topbar>')+' linkReset='+h.includes('a{color:inherit;text-decoration:none}')+' heroImg='+h.includes('hero-img')+' cards='+h.includes('cards'));}
const idx=fs.readFileSync('index.html','utf8');
for(const f of files.slice(1,8)){console.log('index->'+f+' '+idx.includes(f));}
