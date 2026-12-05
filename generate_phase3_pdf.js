const fs=require('fs');
const lines=[
'Phase 3 API Request and Response Guide','Base URL: http://localhost:8080/api/v1','Authorization: Bearer <access-token>','',
'API-008 GET /public/home - 200 success with home feed','API-016 GET /public/reviews - 200 paginated reviews','API-027 GET /notifications - 200 paginated notifications','',
'API-037 GET /buyer/wishlist','Response: {"success":true,"data":[]}','API-038 POST /buyer/wishlist/{listingId}','Response: {"success":true,"data":{"listingId":88,"saved":true}}','API-038 DELETE /buyer/wishlist/{listingId}','Response: 204 No Content','',
'API-060 POST /buyer/orders/{id}/review','Request: {"rating":5,"comment":"Beautiful work","imageIds":[101,102]}','Response: 201 review object','',
'API-061 POST /buyer/orders/{id}/dispute','Request: {"reason":"Colour differs from the photo","imageIds":[101,102]}','Response: 201 dispute object','API-062 GET /buyer/disputes?status=OPEN','Response: 200 paginated dispute list','',
'API-065 POST /buyer/coupons/validate','Request: {"code":"WELCOME10","orderId":1001}','Response: {"success":true,"data":{"valid":true,"percent":10,"discountAmount":0}}','',
'API-097 POST /seller/reviews/{id}/reply','Request: {"text":"Thank you, glad you liked it"}','Response: 201 review reply object','',
'API-120 GET /mediator/reports/sales','API-121 GET /mediator/reports/commission','Response: 200 report object','',
'API-157 GET /admin/disputes','API-158 PUT /admin/disputes/{id}/resolve','Request: {"decision":"REFUND","amount":720,"note":"Checked and verified"}','Response: 200 resolved dispute','',
'API-159 POST /admin/banners','Request: {"title":"Wedding season","imageId":1,"link":"/c/wedding","startsAt":"2026-12-01T00:00:00Z","endsAt":"2026-12-31T23:59:59Z"}','Response: 201 banner object','',
'API-162 POST /admin/coupons','Request: {"code":"WELCOME10","percent":10,"validTill":"2026-12-31","maxUses":500,"minOrder":500}','Response: 201 coupon object','',
'API-165 GET /admin/dashboard','API-166 GET /admin/reports/commission','API-189 GET /admin/wholesale/orders','API-190 GET /admin/wholesale/orders/{id}/breakdown','Response: 200 full wholesale breakdown','',
'Tests: 24 passed, 0 failures, 0 errors.'
];
function esc(s){return s.replace(/\\/g,'\\\\').replace(/\(/g,'\\(').replace(/\)/g,'\\)').replace(/[^\x20-\x7E]/g,'?')}
const pages=[];for(let i=0;i<lines.length;i+=55)pages.push(lines.slice(i,i+55));
const objs=[];objs.push('<< /Type /Catalog /Pages 2 0 R >>');objs.push('<< /Type /Pages /Kids [] /Count 0 >>');objs.push('<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>');
const fontId=3;let kids=[];
for(let i=0;i<pages.length;i++){const pageId=4+i*2;const contentId=pageId+1;kids.push(pageId+' 0 R');const stream=['BT','/F1 10 Tf','50 790 Td','16 TL'];for(let j=0;j<pages[i].length;j++)stream.push((j?'T* ':'')+'('+esc(pages[i][j])+') Tj');stream.push('ET');const content=stream.join('\n');objs.push('<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 '+fontId+' 0 R >> >> /Contents '+contentId+' 0 R >>');objs.push('<< /Length '+Buffer.byteLength(content)+' >>\nstream\n'+content+'\nendstream')}
objs[1]='<< /Type /Pages /Kids ['+kids.join(' ')+'] /Count '+pages.length+' >>';
let pdf='%PDF-1.4\n';const offsets=[0];for(let i=0;i<objs.length;i++){offsets.push(Buffer.byteLength(pdf,'binary'));pdf+=String(i+1)+' 0 obj\n'+objs[i]+'\nendobj\n'}const xref=Buffer.byteLength(pdf,'binary');let x='xref\n0 '+(objs.length+1)+'\n0000000000 65535 f \n';for(let i=1;i<offsets.length;i++)x+=String(offsets[i]).padStart(10,'0')+' 00000 n \n';pdf+=x+'trailer\n<< /Size '+(objs.length+1)+' /Root 1 0 R >>\nstartxref\n'+xref+'\n%%EOF';fs.writeFileSync('PHASE_3_API_REQUEST_RESPONSE.pdf',pdf,'binary');
