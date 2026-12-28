// Run with Node and sharp to regenerate vector resources and comparison sheet.
const fs=require('fs'),sharp=require('sharp');
const ink='#201638',lime='#CEFF68',white='#FFF8E9',purple='#6942E9',pink='#FF658E',yellow='#FFCB45',aqua='#69EFCE';
const path=(d,c='none',s=0,stroke=ink)=>({d,c,s,stroke});
const face=(x,y)=>[path(`M${x-10} ${y}v4m20 -4v4M${x-5} ${y+10}q5 7 11 0`,'none',4)];
const sparkle=(x,y,r)=>path(`M${x} ${y-r}q0 ${r} ${r} ${r}q-${r} 0 -${r} ${r}q0 -${r} -${r} -${r}q${r} 0 ${r} -${r}`,white);
const card=(x,y,a,z,fill,mood,edge=ink)=>{
 const rotate=d=>d.replace(/(-?[0-9.]+) (-?[0-9.]+)/g,(_,u,v)=>{
  const t=a*Math.PI/180, c=z*Math.cos(t),s=z*Math.sin(t);
  return (x+u*c-v*s).toFixed(2)+' '+(y+u*s+v*c).toFixed(2);
 });
 const p=(d,f='none',s=3.8)=>path(rotate(d),f,s*z,edge);
 const eyes='M-10 -6L-10 -2M10 -6L10 -2';
 const expressions=[
  [p(eyes+'M-6 6Q0 14 6 6')],
  [p('M-14 -3Q-10 -10 -6 -3M6 -3Q10 -10 14 -3'),p('M-8 5L8 5Q0 21 -8 5Z',edge,2)],
  [p('M-10 -6L-10 -2M6 -4L13 -6M-6 5Q-1 14 7 5')],
  [p(eyes),p('M-4 8Q-4 1 0 1Q4 1 4 8Q4 13 0 13Q-4 13 -4 8Z',edge,1)],
  [p('M-14 -6Q-10 0 -6 -6M6 -6Q10 0 14 -6M-5 5Q0 10 5 5')]
 ];
 return [p('M-15 -28L15 -28Q23 -28 23 -20L23 20Q23 28 15 28L-15 28Q-23 28 -23 20L-23 -20Q-23 -28 -15 -28Z',fill,3.8),...expressions[mood]];
};
const list=[
 [purple,'High five',[...card(33,57,-15,.94,pink,0),...card(74,52,13,.99,lime,1),sparkle(48,15,9),sparkle(89,86,7)]],
 ['#2D205C','Peekaboo',[...card(69,36,14,.98,yellow,3),...card(35,68,-13,.98,aqua,2),sparkle(17,26,10),sparkle(83,83,10)]],
 ['#FF745C','Sunset',[...card(33,50,-10,.97,white,1),...card(74,61,14,1,yellow,0),sparkle(82,17,8),sparkle(31,89,6)]],
 ['#4122B5','Big wink',[...card(28,57,9,.78,'#67E4FF',3),...card(69,52,-12,1.08,'#FF97D1',2),sparkle(22,18,8),sparkle(90,88,7)]],
 ['#0B574D','Daydream',[...card(32,54,-22,.89,'#FFABCB',4),...card(72,52,21,1,lime,0),sparkle(48,14,9),sparkle(53,88,8)]]
];
const android=(ps)=>'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n'+ps.map(({d,c,s,stroke})=>`<path android:pathData="${d}" android:fillColor="${c==='none'?'#00000000':c}" android:strokeColor="${stroke}" android:strokeWidth="${s}" android:strokeLineCap="round" android:strokeLineJoin="round"/>`).join('\n')+'\n</vector>\n';
let sheet='';
const selected=0;
list.forEach(([bg,name,ps],i)=>{
 const all=[path('M0 0H108V108H0Z',bg),...ps];
 const xml=android(all);
 fs.writeFileSync('res/drawable/badge'+i+'.xml',xml);
 if(i===selected){
  fs.writeFileSync('res/drawable/icon.xml',xml);
  fs.writeFileSync('res/drawable/mark.xml',android(ps).replace('>\n','>\n<group android:pivotX="54" android:pivotY="54" android:scaleX="0.68" android:scaleY="0.68">').replace('</vector>','</group></vector>'));
  fs.mkdirSync('res/values',{recursive:true});
  fs.writeFileSync('res/values/colors.xml',`<resources><color name="brand">${bg}</color></resources>`);
  fs.mkdirSync('res/mipmap-anydpi-v26',{recursive:true});
  fs.writeFileSync('res/mipmap-anydpi-v26/launcher.xml',`<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android"><background android:drawable="@color/brand"/><foreground android:drawable="@drawable/mark"/></adaptive-icon>`);
 }
 sheet+=`<g transform="translate(${i*166+29} 25)"><rect width="126" height="126" rx="32" fill="${bg}"/><g transform="scale(1.1667)" stroke-linejoin="round" stroke-linecap="round">${ps.map(({c,d,s,stroke})=>`<path d="${d}" fill="${c}" stroke="${stroke}" stroke-width="${s}"/>`).join('')}</g><text x="63" y="158" fill="${white}" font-family="Arial" font-weight="bold" font-size="16" text-anchor="middle">${i+1}. ${name}</text></g>`;
});
sharp(Buffer.from(`<svg xmlns="http://www.w3.org/2000/svg" width="848" height="208"><rect width="848" height="208" fill="#17132D"/>${sheet}</svg>`)).png().toFile('out/icons.png');


