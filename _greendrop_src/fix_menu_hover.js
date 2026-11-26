const fs=require('fs');
const files=['index.html','uslugi.html','avtopoliv.html','gazon.html','blagoustroystvo.html','dizayn.html','osveshenie.html','uhod.html','privacy.html'];
const css='/*dropdown-hover-fix*/.dropdown-menu,header .dropdown-menu{top:100%!important;margin-top:0!important}';
for(const f of files){try{let h=fs.readFileSync(f,'utf8');if(h.indexOf('dropdown-hover-fix')<0){h=h.replace('</style>',css+'</style>');fs.writeFileSync(f,h,'utf8');}console.log(f,h.indexOf('dropdown-hover-fix')>=0);}catch(e){console.log(f,e.message);}}
