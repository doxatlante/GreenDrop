const fs=require('fs');
const files=['index.html','uslugi.html','avtopoliv.html','gazon.html','blagoustroystvo.html','dizayn.html','osveshenie.html','uhod.html','privacy.html'];
const css='header .calc-btn{display:inline-flex;align-items:center;height:44px;padding:0 18px;border-radius:999px;background:#3D553A;color:#fff;font-weight:700;white-space:nowrap}';
for(const f of files){let h=fs.readFileSync(f,'utf8');if(h.indexOf('calc-btn')<0){h=h.replace('</style>',css+'</style>');const link=f==='index.html'?"<a class='calc-btn' href='#iqcalc'>Калькулятор</a>":"<a class='calc-btn' href='index.html#iqcalc'>Калькулятор</a>";h=h.replace('</nav>',link+'</nav>');fs.writeFileSync(f,h,'utf8');}console.log(f,h.indexOf('calc-btn')>=0);}
