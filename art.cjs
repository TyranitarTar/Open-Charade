// Original vector stickers, rasterized at 3x for Android.
const sharp=require('sharp');
const ink='#201839',w='#fff9e9',y='#ffca40',r='#ff5265',b='#55d9ff',v='#9460ff',g='#beff60',o='#ff9036';
const path=(d,c='none',s=3)=>`<path d="${d}" fill="${c}" stroke-width="${s}"/>`;
const dot=(x,y,n,c=ink,s=0)=>`<circle cx="${x}" cy="${y}" r="${n}" fill="${c}" stroke-width="${s}"/>`;
const rect=(x,Y,W,H,R,c)=>`<rect x="${x}" y="${Y}" width="${W}" height="${H}" rx="${R}" fill="${c}"/>`;
const rot=(a,stuff)=>`<g transform="rotate(${a} 80 50)">${stuff}</g>`;
const face=(x,Y)=>`<g transform="translate(${x} ${Y})">`+dot(-11,0,3)+dot(11,0,3)+path('M-5 5Q0 13 5 5')+'</g>';
const star=(x,Y,z)=>`<g transform="translate(${x} ${Y}) scale(${z})">`+path('M0 -12Q1 0 10 0Q1 1 0 12Q-1 1 -10 0Q-1 -1 0 -12',w,1.8)+'</g>';
const tower=x=>rect(x,40,20,40,3,w)+path('M'+(x-4)+' 42l14 -24 14 24Z',r)+rect(x+8,52,4,10,2,ink);
const pics=[
 dot(54,28,14,o,3)+dot(106,28,14,o,3)+dot(54,28,7,r)+dot(106,28,7,r)+
 path('M43 53Q43 15 80 15Q117 15 117 53Q117 82 80 82Q43 82 43 53Z',o)+
 path('M71 17L80 34L89 17M44 43L57 50L44 53M116 43L103 50L116 53',ink,1)+dot(71,62,12,w)+dot(89,62,12,w)+dot(64,46,4)+dot(96,46,4)+path('M75 55H85L80 60Z',ink)+path('M80 60q-6 10 -12 3M80 60q6 10 12 3'),
 path('M43 30Q80 8 117 30L86 81Q81 88 77 81L66 62V69Q60 76 57 68V51Z',y)+path('M42 34Q31 30 39 21Q80 -1 121 21Q129 30 118 34Q80 16 42 34Z',o)+dot(62,34,8,r,2)+dot(98,36,7,r,2)+dot(80,71,5,r,2)+face(80,46),
 path('M80 25V5l19 5 -19 6',y)+rect(55,37,50,43,3,'#ffadd6')+path('M55 38L80 13L105 38Z',v)+tower(38)+tower(102)+path('M70 80V68a10 10 0 0 1 20 0V80Z',v)+dot(80,47,5,y,2),
 dot(80,48,36,w,3)+path('M80 33L96 44L90 61H70L64 44Z M44 44L54 50L52 64L46 58Z M116 44L106 50L108 64L114 58Z M70 14L80 22L90 14Z M60 77L63 70L74 79L72 83Z M100 77L97 70L86 79L88 83Z',ink,1)+path('M80 22V33M54 50L64 44M96 44L106 50M63 70L70 61M97 70L90 61', 'none',2),
 path('M56 77V49C27 42 41 8 62 19Q80 -5 98 19C119 8 133 42 104 49V77Z',w)+path('M56 69H104V80H56Z',r)+face(80,47)+path('M67 28l3 7M94 28l-3 7'),
 rot(-16,path('M33 24Q61 32 86 24Q89 76 59 76Q33 74 33 24Z',y)+path('M45 42q6 -7 11 0M64 42q6 -7 11 0M51 53q10 18 19 0Z',ink))+
 rot(14,path('M77 19Q104 28 130 19Q131 71 104 71Q77 70 77 19Z',r)+face(104,42)),
 rot(32,path('M70 57L52 65V47L69 33H91L108 47V65L90 57',r)+path('M69 64L80 88L91 64Z',y)+path('M67 61Q57 29 80 5Q103 29 93 61Z',w)+path('M69 21Q74 10 80 5Q86 10 91 21Z',r)+dot(80,38,8,b,3)),
 path('M60 66V21L109 12V59H101V30L68 36V66Z',v)+dot(55,66,14,r,3)+dot(96,59,14,r,3)+path('M118 33V19L129 23')+dot(114,34,5,ink),
 path('M34 79Q78 48 126 79Z',y)+path('M57 71Q78 54 74 30L84 30Q91 55 74 68Z',o)+path('M78 32Q53 32 39 48Q40 20 69 25Q55 13 44 14Q67 0 80 23Q96 1 119 16L92 26Q119 20 122 48Q99 32 90 34L100 53Q85 51 78 32Z','#43dc96')+dot(73,31,6,o,2)+dot(85,33,6,o,2),
 path('M64 64C64 54 49 51 49 34A31 29 0 1 1 111 34C111 51 96 54 96 64Z',y)+rect(64,62,32,12,5,w)+rect(69,74,22,8,4,v)+face(80,37)+path('M30 30l9 3M37 53l6 -4M121 33l9 -3M117 49l6 4'),
 dot(80,47,37,b,3)+path('M50 26L65 14L82 11L87 20L71 30L66 43L53 39Z M103 21L116 39L109 60L98 58L88 42L94 31Z M61 55L74 49L90 62L77 82L68 74Z',g,2)+face(81,42),
 path('M60 14L69 12Q80 28 91 12L100 14L125 36L110 52L102 45V81H58V45L50 52L35 36Z',r)+path('M58 62H102V72H58Z',y,2)+face(80,41),
 dot(80,47,37,y,3)+path('M55 41Q63 30 71 41M89 41Q97 30 105 41M61 52H99Q81 88 61 52Z',ink)+dot(54,50,5,r)+dot(106,50,5,r),
 path('M36 65A44 44 0 0 1 124 65H111A31 31 0 0 0 49 65Z',r)+path('M48 65A32 32 0 0 1 112 65H100A20 20 0 0 0 60 65Z',y)+path('M60 65A20 20 0 0 1 100 65H90A10 10 0 0 0 70 65Z',b)+path('M43 79Q20 78 28 61Q33 53 41 55Q50 36 62 56Q79 55 74 73L65 79Z',w)+face(50,62),
 rot(35,rect(74,38,12,53,4,v)+path('M80 5L88 21L107 24L94 37L97 55L80 46L63 55L66 37L53 24L72 21Z',y)+face(80,30)),
 rot(-20,dot(80,48,32,o,3)+path('M50 37Q-4 60 80 61Q164 60 110 37L112 45Q139 51 80 51Q21 51 48 45Z',y)+face(80,34)),
 path('M43 81L58 21L107 63Z',y)+path('M49 58L64 75L81 69L53 43Z',r)+path('M73 27Q94 29 86 13M91 38Q102 21 117 29M106 48L121 43')+dot(65,13,5,b,2)+dot(110,14,5,r,2)+star(100,24,.55),
 path('M52 72L41 58Q31 39 48 34Q47 15 66 18Q80 2 94 18Q113 15 112 34Q129 39 119 58L108 72Z','#ffaadd')+path('M48 34L68 66M66 18L76 65M94 18L84 65M112 34L92 66')+dot(80,63,20,w,3)+face(80,60),
 path('M114 51C80 45 110 86 74 82C18 76 35 6 84 11Q130 12 114 51Z',w)+dot(58,37,8,r,2)+dot(80,25,8,y,2)+dot(101,35,7,b,2)+dot(57,60,8,g,2)+dot(78,56,6,ink),
 dot(80,47,36,y,3)+dot(64,39,12,w,2)+dot(66,41,5)+dot(95,35,9,w,2)+dot(93,33,4)+path('M60 56Q81 64 102 49Q100 74 81 72Q69 69 60 56Z',ink)+path('M77 62L95 58Q104 81 91 83Q79 85 77 62Z',r,2),
 dot(59,34,14,y,3)+dot(74,23,14,w,3)+dot(92,23,12,y,3)+dot(103,36,13,w,3)+dot(79,35,13,y,2)+path('M44 38H116L104 81H56Z',r)+path('M57 39L65 80H74L71 39ZM89 39L86 80H95L103 39Z',w,1)+face(80,54),
 rot(-17,rect(34,17,60,62,12,r)+face(58,41))+rot(14,rect(66,13,62,64,12,g)+face(98,42))
];
async function draw(){
 const parts=[];
 for(let i=0;i<pics.length;i++){
  const svg=`<svg xmlns="http://www.w3.org/2000/svg" width="480" height="282" viewBox="0 0 160 94"><g stroke="${ink}" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">${star(25,21,.78)+star(135,67,.85)+dot(26,64,3,w)+dot(134,23,3,w)+rot(i%2?7:-6,pics[i])}</g></svg>`;
  const input=await sharp(Buffer.from(svg)).png().toBuffer();
  require('fs').writeFileSync('assets/art'+i+'.png',input);
  parts.push({input:await sharp(input).resize(160).png().toBuffer(),left:i%3*160,top:Math.floor(i/3)*94});
 }
 await sharp({create:{width:480,height:752,channels:3,background:'#b6a2ff'}}).composite(parts).png().toFile('out/art.png');
}
draw();


