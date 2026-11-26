const fs=require('fs');
let idx=fs.readFileSync('index.html','utf8');
let style=idx.slice(idx.indexOf('<style>')+7,idx.indexOf('</style>'));
let extra='.hero p img{width:100%;height:420px;object-fit:cover;border-radius:18px}@media(max-width:700px){.hero p img{height:260px}.cards{grid-template-columns:1fr}}';
let fonts="<link rel='preconnect' href='https://fonts.googleapis.com'><link href='https://fonts.googleapis.com/css2?family=Cormorant+Garamond:wght@500;600&family=Manrope:wght@400;500;600;700;800&display=swap' rel='stylesheet'>";
let files=['avtopoliv.html','gazon.html','blagoustroystvo.html','dizayn.html','osveshenie.html','uhod.html','uslugi.html'];
for(let f of files){let h=fs.readFileSync(f,'utf8');let a=h.indexOf('<style>');let b=h.indexOf('</style>');if(a>=0&&b>a){h=h.slice(0,a+7)+style+extra+h.slice(b);}h=h.split('width:100%;border-radius:12px').join('width:100%;height:420px;object-fit:cover;border-radius:18px');if(h.indexOf('fonts.googleapis')<0){h=h.replace('</head>',fonts+'</head>');}fs.writeFileSync(f,h,'utf8');console.log(f,h.length);}
