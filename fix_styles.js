const fs=require('fs');
const idx=fs.readFileSync('index.html','utf8');
const a0=idx.indexOf('<style>');
const b0=idx.indexOf('</style>');
if(a0<0||b0<0){console.error('style not found in index.html');process.exit(1)}
const base=idx.slice(a0+7,b0);
const extra='.hero img{width:100%;height:420px;object-fit:cover;border-radius:18px}.cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:18px}nav{flex-wrap:wrap}header nav a{white-space:nowrap}@media(max-width:820px){.topbar{flex-direction:column;align-items:flex-start;gap:10px}.hero h1{font-size:42px}.hero img{height:260px}}';
const fonts="<link rel='preconnect' href='https://fonts.googleapis.com'><link rel='preconnect' href='https://fonts.gstatic.com' crossorigin><link href='https://fonts.googleapis.com/css2?family=Cormorant+Garamond:wght@500;600&family=Manrope:wght@400;500;600;700;800&display=swap' rel='stylesheet'>";
const files=['avtopoliv.html','gazon.html','blagoustroystvo.html','dizayn.html','osveshenie.html','uhod.html','uslugi.html'];
for(const f of files){let h=fs.readFileSync(f,'utf8');const a=h.indexOf('<style>');const b=h.indexOf('</style>');if(a>=0&&b>a){h=h.slice(0,a)+'<style>'+base+extra+'</style>'+h.slice(b+8)}if(!h.includes('Cormorant')){h=h.replace('</head>',fonts+'</head>')}fs.writeFileSync(f,h,'utf8');console.log(f,h.length)}
