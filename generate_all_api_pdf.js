const fs = require('fs');
const path = require('path');

function walk(dir) {
  const out=[];
  for (const item of fs.readdirSync(dir,{withFileTypes:true})) {
    const p=path.join(dir,item.name);
    if(item.isDirectory()) out.push(...walk(p));
    else if(item.name.endsWith('.java')) out.push(p);
  }
  return out;
}

const endpoints=[];
for(const file of walk(path.join(process.cwd(),'src','main','java'))) {
  const text=fs.readFileSync(file,'utf8');
  const classMatch=text.match(/@RequestMapping\((?:value\s*=\s*)?["']([^"']+)["']/);
  let base=classMatch?classMatch[1]:'';
  const methodRegex=/@(Get|Post|Put|Patch|Delete)Mapping\((?:[^\n]*?value\s*=\s*)?(?:\{?\"([^"\n]+)\"|\"([^"\n]+)\")/g;
  let m;
  while((m=methodRegex.exec(text))!==null) {
    const method=m[1].toUpperCase();
    const suffix=m[2]||m[3]||'';
    let url=suffix&&suffix.startsWith('/')?suffix:(base+(suffix?'/'+suffix:''));
    if(!url.startsWith('/')) url='/'+url;
    if(!url.startsWith('/api/')) continue;
    const pre=text.slice(text.lastIndexOf('\n',m.index-1)+1,m.index+200).match(/@PreAuthorize\("([^"]+)"\)/);
    let role='Authenticated';
    if(pre) {
      const x=pre[1];
      const roles=[...x.matchAll(/['"]([A-Z]+)['"]/g)].map(v=>v[1]);
      role=roles.length?roles.join(' or '):'Authenticated';
    } else if(url.includes('/buyer/')) role='BUYER';
    else if(url.includes('/seller/')) role='SELLER';
    else if(url.includes('/mediator/')) role='MEDIATOR';
    else if(url.includes('/admin/')) role='ADMIN';
    else if(url.includes('/auth/')||url.includes('/public/')||url.includes('/reset-password')) role='Public';
    else role='Authenticated';
    endpoints.push({method,url,role,file:path.basename(file)});
  }
}

const uniq=new Map();
for(const e of endpoints) uniq.set(e.method+' '+e.url, e);
const list=[...uniq.values()].sort((a,b)=>(a.url+a.method).localeCompare(b.url+b.method));

const esc=s=>String(s).replace(/\\/g,'\\\\').replace(/\(/g,'\\(').replace(/\)/g,'\\)').replace(/[^\x20-\x7E]/g,'?');
const wrap=(text,width=92)=>{
  const words=String(text).split(/\s+/);
  const lines=[]; let line='';
  for(const word of words){if((line+' '+word).trim().length>width){if(line)lines.push(line);line=word;}else line=(line+' '+word).trim();}
  if(line)lines.push(line); return lines;
};

const lines=[];
lines.push('E-COMMERCE COMPLETE API REQUEST / RESPONSE TESTING GUIDE');
lines.push('Base URL: http://localhost:8080');
lines.push('Swagger UI: http://localhost:8080/swagger-ui.html');
lines.push('OpenAPI JSON: http://localhost:8080/api-docs');
lines.push('Generated: '+new Date().toISOString().slice(0,10));
lines.push('');
lines.push('LOGIN AND AUTHENTICATION');
lines.push('POST /api/v1/auth/login');
lines.push('Role: Public');
lines.push('Header: Content-Type: application/json');
lines.push('Request: {"email":"user@example.com","password":"Password123"}');
lines.push('Response: 200 {"success":true,"data":{"accessToken":"...","refreshToken":"...","tokenType":"Bearer","expiresIn":900,"user":{"id":1,"name":"User","role":"BUYER"}}}');
lines.push('Copy data.accessToken. Send it as: Authorization: Bearer <accessToken>');
lines.push('');
lines.push('TOKEN REFRESH');
lines.push('POST /api/v1/auth/refresh');
lines.push('Request: {"refreshToken":"<refresh-token>"}');
lines.push('Response: 200 login response with rotated accessToken and refreshToken');
lines.push('');
lines.push('REGISTER BUYER');
lines.push('POST /api/v1/auth/register');
lines.push('Request: {"fullName":"Test Buyer","email":"buyer@example.com","number":9876543210,"password":"Password123","role":"BUYER"}');
lines.push('Response: 201 ApiResponse containing the created user');
lines.push('');
lines.push('FORGOT / RESET PASSWORD');
lines.push('POST /api/v1/auth/forgot-password');
lines.push('Request: {"email":"buyer@example.com"}');
lines.push('POST /api/v1/auth/reset-password');
lines.push('Request: {"token":"<reset-token>","newPassword":"Password123"}');
lines.push('');
lines.push('COMMON RESPONSE');
lines.push('{"success":true,"message":null,"data":{...}}');
lines.push('Paginated: {"success":true,"data":[],"page":{"number":0,"size":20,"totalElements":0,"totalPages":0}}');
lines.push('HTTP 401 = missing/invalid token; 403 = wrong role; 404 = missing resource; 400/409 = validation or state error');
lines.push('');
lines.push('TESTING RULES');
lines.push('1. Register or login a buyer. 2. Copy accessToken. 3. Add Authorization header.');
lines.push('4. Repeat login for SELLER, MEDIATOR and ADMIN accounts.');
lines.push('5. Use actual IDs returned by create/register/list APIs.');
lines.push('');
lines.push('COMPLETE LIVE CONTROLLER ENDPOINT INVENTORY ('+list.length+' endpoints)');
lines.push('');
for(const e of list) {
  lines.push(e.method+' '+e.url);
  lines.push('Role: '+e.role);
  if(['POST','PUT','PATCH','DELETE'].includes(e.method)) lines.push('Request: JSON body or path/query parameters as shown in the URL; use Swagger to view the DTO schema.');
  else lines.push('Request: no body; supply path variables and query parameters where present.');
  lines.push('Response: 200/201/204 with ApiResponse envelope or 400/401/403/404/409 on failure.');
  lines.push('');
}

const pages=[];
let page=[];
for(const line of lines) {
  const chunks=wrap(line,104);
  for(const chunk of chunks) {
    page.push(chunk);
    if(page.length>=47){pages.push(page);page=[];}
  }
}
if(page.length) pages.push(page);

const objs=[];
objs.push('<< /Type /Catalog /Pages 2 0 R >>');
objs.push('<< /Type /Pages /Kids [] /Count 0 >>');
objs.push('<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>');
const kids=[];
for(let i=0;i<pages.length;i++){
  const pageId=4+i*2, contentId=pageId+1;
  kids.push(pageId+' 0 R');
  const stream=['BT','/F1 9 Tf','42 806 Td','15 TL'];
  for(let j=0;j<pages[i].length;j++) stream.push((j?'T* ':'')+'('+esc(pages[i][j])+') Tj');
  stream.push('ET');
  const content=stream.join('\n');
  objs.push('<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents '+contentId+' 0 R >>');
  objs.push('<< /Length '+Buffer.byteLength(content,'binary')+' >>\nstream\n'+content+'\nendstream');
}
objs[1]='<< /Type /Pages /Kids ['+kids.join(' ')+' ] /Count '+pages.length+' >>';
let pdf='%PDF-1.4\n'; const offsets=[0];
for(let i=0;i<objs.length;i++){offsets.push(Buffer.byteLength(pdf,'binary'));pdf+=String(i+1)+' 0 obj\n'+objs[i]+'\nendobj\n';}
const xref=Buffer.byteLength(pdf,'binary');
let x='xref\n0 '+(objs.length+1)+'\n0000000000 65535 f \n';
for(let i=1;i<offsets.length;i++) x+=String(offsets[i]).padStart(10,'0')+' 00000 n \n';
pdf+=x+'trailer\n<< /Size '+(objs.length+1)+' /Root 1 0 R >>\nstartxref\n'+xref+'\n%%EOF';
fs.writeFileSync('ALL_API_REQUEST_RESPONSE_TEST_GUIDE.pdf',pdf,'binary');

let html='<!doctype html><html><head><meta charset="utf-8"><title>Complete E-Commerce API Testing Guide</title><style>body{font-family:Arial;margin:36px;color:#222}h1{color:#5b2c83}.card{border:1px solid #ddd;border-radius:7px;padding:12px;margin:10px 0;page-break-inside:avoid}.method{font-weight:bold}.GET{color:#13795b}.POST{color:#0d6efd}.PUT{color:#fd7e14}.PATCH{color:#6f42c1}.DELETE{color:#dc3545}pre{background:#f5f5f5;padding:10px;border-radius:5px;white-space:pre-wrap}</style></head><body><h1>Complete E-Commerce API Request / Response Testing Guide</h1><p><b>Base URL:</b> http://localhost:8080</p><p><b>Swagger:</b> http://localhost:8080/swagger-ui.html</p><h2>Login</h2><pre>POST /api/v1/auth/login\nContent-Type: application/json\n{"email":"user@example.com","password":"Password123"}</pre><p>Copy <b>data.accessToken</b>, then send <code>Authorization: Bearer &lt;accessToken&gt;</code>.</p><h2>Live Endpoint Inventory ('+list.length+' endpoints)</h2>';
for(const e of list) html+='<div class="card"><b class="'+e.method+'">'+e.method+'</b> <code>'+e.url+'</code><br><b>Role:</b> '+e.role+'<br><b>Response:</b> ApiResponse envelope or standard HTTP error.</div>';
html+='</body></html>'; fs.writeFileSync('ALL_API_REQUEST_RESPONSE_TEST_GUIDE.html',html,'utf8');
console.log('Generated ALL_API_REQUEST_RESPONSE_TEST_GUIDE.pdf');
console.log('Endpoints:',list.length);

