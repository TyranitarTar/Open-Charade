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
const heart=path('M80 81C72 73 31 51 39 27Q52 2 80 25Q109 2 120 27C129 51 90 73 80 81Z',r);
const book=(c)=>rect(52,12,56,70,7,c)+rect(52,69,56,13,6,w)+path('M62 14V68M91 69V85L97 80L101 85V69',y);
const cross=(x,Y)=>path('M'+x+' '+Y+'h10v10h10v10h-10v10h-10v-10h-10v-10h10Z',r);
const extra=[
 heart+face(79,40)+star(110,17,1),
 path('M60 10L78 25L97 9')+rect(37,23,86,56,10,v)+rect(43,29,60,44,8,b)+dot(113,39,4,y,2)+dot(113,52,4,r,2)+face(73,46),
 path('M80 33Q68 12 86 8M79 23Q95 0 106 17Q97 28 79 23Z',g)+path('M80 31C28 4 43 90 80 79C117 90 132 4 80 31Z',r)+path('M61 45L72 50M99 45L88 50M72 61Q80 69 88 61'),
 path('M42 67Q64 51 74 16L103 10L91 25L112 68Z',v)+path('M51 57L104 50L108 65H48Z',y)+rect(34,65,91,13,6,v)+star(77,40,.72),
 path('M37 67L71 18L85 42L121 57L80 78Z',w)+path('M47 64L71 38L75 62Z',b)+path('M81 63L86 50L106 57Z',r)+path('M55 75L45 84M66 79L62 86',o),
 path('M80 9L120 24L111 59L80 85L49 59L40 24Z',r)+path('M80 14L113 28L105 56L80 77L55 56L47 28Z',v)+path('M78 20L65 50H79L72 68L99 37H85L94 20Z',y),
 path('M72 77L50 35L65 12L95 12L110 35L88 77Z',b)+path('M50 35H110M65 12L80 35L95 12M72 77L80 35L88 77')+rect(59,73,42,10,5,y),
 path('M43 32Q50 17 70 27H90Q110 17 117 32L129 67Q124 87 101 65L96 59H64L59 65Q36 87 31 67Z',w)+path('M46 41H66M56 31V51','none',6)+dot(100,45,5,b,2)+dot(111,35,5,r,2),
 path('M42 68L72 28',ink,8)+dot(76,24,14,r,3)+path('M33 59L90 47L125 62L68 78Z',v)+path('M33 59V69L68 86L125 72V62L68 77Z',w)+dot(90,58,6,y,2),
 path('M87 64Q66 85 47 64Q27 41 61 19Q92 2 115 30Q127 53 105 53Q85 51 87 64Z',y)+dot(57,42,7,r,2)+dot(75,28,7,v,2)+dot(96,32,7,b,2)+dot(61,62,6,w,2),
 book(r)+face(84,36),
 path('M80 8L93 32L122 36L101 55L106 83L80 69L54 83L59 55L38 36L67 32Z',y)+path('M51 40H109M55 40Q61 67 77 41M83 41Q98 67 105 40',ink),
 rect(39,70,82,11,2,w)+rect(60,35,40,36,2,o)+path('M55 35L80 8L105 35Z',v)+dot(80,48,9,w,2)+path('M80 43V49L85 50'),
 path('M35 32L80 11L125 32Z',w)+rect(42,32,76,9,2,y)+[46,65,84,103].map(x=>rect(x,41,10,30,1,w)).join('')+rect(36,71,88,10,2,y),
 path('M54 82V14','none',6)+path('M55 16Q70 5 88 17T118 17V56Q102 66 86 56T55 56Z',r)+star(85,36,1),
 dot(100,25,15,y,3)+path('M29 79L69 15L88 49L104 33L130 79Z',v)+path('M50 46L69 15L88 49L69 39L60 50Z',w)+path('M61 79Q113 72 87 62Q78 59 96 53','none',6,b),
 rect(46,12,68,68,8,w)+path('M56 24H63M63 24V34M58 34H68M65 65L78 33H85L98 65M71 52H91','none',5),
 rect(51,32,58,48,10,b)+rect(74,17,12,15,2,w)+dot(80,13,6,r,2)+rect(57,42,46,26,6,ink)+dot(70,54,4,g)+dot(90,54,4,g)+path('M44 48V63M116 48V63','none',6),
 heart+path('M35 48H62L72 35L81 62L91 42L98 48H124','none',4,w),
 rect(36,13,88,59,9,w)+rect(42,20,76,44,4,ink)+path('M80 24L56 52Q80 67 104 52Z',b)+path('M80 27L71 53M79 44L91 49')+rect(58,72,44,9,4,v),
 path('M80 23C70 3 48 10 50 25C31 27 30 55 46 58Q46 77 66 73Q76 86 80 71Q97 84 104 67C125 60 130 40 112 31Q110 8 93 13Q85 13 80 23Z','#ff99b8')+path('M80 23V71M50 25Q68 24 61 41M46 58Q55 48 66 56M112 31Q95 26 96 42M104 67Q108 49 97 55'),
 path('M51 77Q94 29 89 19Q70 13 66 29L59 23Q63 7 87 10Q110 13 98 37L67 84Z',o)+path('M59 23Q69 33 106 75L91 83Q52 40 59 23Z',y),
 rect(65,13,30,20,6,w)+rect(37,26,86,53,8,w)+cross(75,37)+path('M48 27V78M112 27V78'),
 path('M56 54L92 28Q91 10 106 12Q118 15 114 27Q131 35 120 47Q111 55 100 44L68 69Q72 88 54 84Q42 80 45 70Q30 65 39 53Q45 46 56 54Z',w)
];
async function draw(){
 require('fs').mkdirSync('out',{recursive:true});
 const tiles=[];
 const parts=[];
 for(let i=0;i<pics.length+extra.length;i++){
  const svg=`<svg xmlns="http://www.w3.org/2000/svg" width="480" height="282" viewBox="0 0 160 94"><g stroke="${ink}" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">${star(25,21,.78)+star(135,67,.85)+dot(26,64,3,w)+dot(134,23,3,w)+rot(i%2?7:-6,(i<pics.length?pics[i]:extra[i-pics.length]))}</g></svg>`;
  const input=await sharp(Buffer.from(svg)).png().toBuffer();
  if(i>=pics.length){
   const j=i-pics.length;
   tiles.push({input:await sharp(input).resize(320,188).png().toBuffer(),left:j%4*320,top:Math.floor(j/4)*188});
  }else require('fs').writeFileSync('assets/art'+i+'.png',input);
  parts.push({input:await sharp(input).resize(160).png().toBuffer(),left:i%3*160,top:Math.floor(i/3)*94});
 }
 await sharp({create:{width:480,height:1504,channels:3,background:'#b6a2ff'}}).composite(parts).png().toFile('out/art.png');
 await sharp({create:{width:1280,height:1128,channels:4,background:'#00000000'}}).composite(tiles).png().toFile('assets/extra.png');
}
draw();
