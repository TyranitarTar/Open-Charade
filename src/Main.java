package dk.tiltparty.game;
import android.app.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.graphics.*;
import android.graphics.drawable.*;
import android.hardware.*;
import android.media.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Main extends Activity implements SensorEventListener {
 static final int INK=0xff1c1636,PAPER=0xff18132f,VIOLET=0xff6640dc,LIME=0xffcbff69,
 WHITE=Color.WHITE,PEACH=0xffffa184,PANEL=0xff332a50,MUTED=0xffd0c6eb;
 int[] colors={0xffffca59,0xffffa8cb,0xffbbabff,0xff78eac0,0xff91d8ff,PEACH,0xffa4dbff,0xffffcd64,0xff7ee8d7,0xffffa7bc,LIME};
 Bitmap[] art; int mixIndex;
 Typeface display;
 TextView points;
 ProgressBar progress;
 int lastSecond;
 FrameLayout root;
 SharedPreferences prefs;
 List<Game.Deck> decks;
 int lang,index,seconds,remaining,phase;
 boolean sound, motion;
 SensorManager sensors;
 Sensor gravity;
 ToneGenerator tone;
 Handler handler=new Handler(Looper.getMainLooper());
 Game game;
 Game.Tilt tilt;
 List<Integer> order;
 TextView timer,word;
 long now(){return SystemClock.elapsedRealtime();}
 String t(String da,String en,String fr){return new String[]{da,en,fr}[lang];}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 public void onCreate(Bundle b){
  super.onCreate(b);
  prefs=getSharedPreferences("party",0);
  String locale=Locale.getDefault().getLanguage();
  lang=prefs.getInt("lang",locale.equals("da")?0:locale.equals("fr")?2:1);
  seconds=prefs.getInt("time",60);
  sound=prefs.getBoolean("sound",true);
  zero=prefs.getInt("neutral",0);
  downAngle=prefs.getInt("down",25);upAngle=prefs.getInt("up",25);
  motion=prefs.getBoolean("tiltOnly",true);
  try{decks=Game.read(getAssets().open("cards.txt"));}catch(Exception e){throw new RuntimeException(e);}
  display=new Typeface.Builder(getAssets(),"fredoka.ttf").setFontVariationSettings("'wght' 650").build();
  Game.Deck mix=new Game.Deck(new String[]{"","Alle kategorier","All categories","Toutes catégories"});
  for(Game.Deck d:decks)mix.cards.addAll(d.cards);
  mixIndex=decks.size();decks.add(mix);art=new Bitmap[decks.size()];
  for(int j=0;j<art.length;j++){
   try(java.io.InputStream stream=getAssets().open("art"+j+".png")){
    art[j]=BitmapFactory.decodeStream(stream);
   }catch(java.io.IOException e){throw new RuntimeException(e);}
  }
  sensors=(SensorManager)getSystemService(SENSOR_SERVICE);
  gravity=sensors.getDefaultSensor(Sensor.TYPE_GRAVITY);
  if(gravity==null)gravity=sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
  try{tone=new ToneGenerator(AudioManager.STREAM_MUSIC,65);}catch(RuntimeException ignored){}
  setVolumeControlStream(AudioManager.STREAM_MUSIC);
  root=new FrameLayout(this);
  setContentView(root);
  if(Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,i)->{
    Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
    v.setPadding(a.left,a.top,a.right,a.bottom);return i;
   });
  }
  home();
 }
 LinearLayout box(boolean row){
  LinearLayout b=new LinearLayout(this);
  b.setOrientation(row?0:1);b.setGravity(Gravity.CENTER);return b;
 }
 void add(LinearLayout p,View v,int h,float weight,int m){
  LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(weight>0&&p.getOrientation()==0?0:-1,h>0?dp(h):h,weight);
  l.setMargins(dp(m),dp(m),dp(m),dp(m));p.addView(v,l);
 }
 void line(LinearLayout p,View v){add(p,v,-2,0,5);}
 TextView label(String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextColor(color);
  v.setTypeface(display);
  v.setGravity(Gravity.CENTER);v.setTextSize(size);v.setPadding(dp(4),dp(4),dp(4),dp(4));return v;
 }
 void round(View v,int c,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(radius));v.setBackground(d);
 }
 TextView btn(String s,int bg,Runnable action){
  TextView v=label(s,17,bg==INK||bg==VIOLET||bg==PANEL?WHITE:INK);
  v.setMinHeight(dp(50));round(v,bg,20);
  v.setFocusable(true);v.setOnClickListener(x->action.run());
  press(v);
  return v;
 }
 LinearLayout page(int state,int bg,boolean scroll){
  phase=state;handler.removeCallbacksAndMessages(null);sensors.unregisterListener(this);
  root.removeAllViews();root.setBackgroundColor(bg);
  getWindow().getDecorView().setSystemUiVisibility(0);
  if(state==2||state==3||state==8||state==11)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  LinearLayout p=box(false);int n=dp(scroll?14:6);p.setPadding(n,n,n,n);
  if(scroll){
   ScrollView sv=new ScrollView(this);sv.setFillViewport(true);sv.addView(p);root.addView(sv);
  }else root.addView(p);
  if(state!=3&&state!=1){
   p.setAlpha(0f);p.setTranslationY(dp(8));
   p.animate().alpha(1).translationY(0).setDuration(180).start();
  }
  return p;
 }
 void portrait(){setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);}
 void press(View v){
  v.setOnTouchListener((x,e)->{
   int a=e.getActionMasked();
   if(a==0||a==1||a==3){
    float f=a==0?.95f:1f;x.animate().scaleX(f).scaleY(f).setDuration(95).start();
   }
   return false;
  });
 }
 TextView fit(String s,int size,int color){
  TextView v=label(s,size,color);
  v.setAutoSizeTextTypeUniformWithConfiguration(11,size,1,2);v.setMaxLines(1);return v;
 }
 TextView heading(String s){
  TextView v=label(s,23,WHITE);v.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);return v;
 }
 ImageView sticker(int k){
  ImageView v=new ImageView(this);v.setImageBitmap(art[k]);v.setScaleType(ImageView.ScaleType.FIT_CENTER);return v;
 }
 String count(int k){
  return decks.get(k).cards.size()+t(" kort"," cards"," cartes");
 }
 boolean global;
 int section;
 float startX,startY;
 View drawer;
 boolean tracking;
 String settingsTitle(){return t("Indstillinger","Settings","Réglages");}
 void tileRow(LinearLayout p,int[] list){
  for(int j=0;j<list.length;j+=3){
   LinearLayout row=box(true);
   for(int i=j;i<j+3;i++){
    if(i>=list.length){add(row,new Space(this),126,1,4);continue;}
    final int k=list[i];
    LinearLayout tile=box(false);round(tile,colors[k%10],18);
    add(tile,sticker(k),60,0,0);
    TextView title=fit(decks.get(k).title[lang+1],17,INK);
    title.setMaxLines(2);title.setPadding(dp(3),0,dp(3),0);
    add(tile,title,38,0,0);
    TextView total=label(count(k),12,INK);total.setPadding(0,0,0,0);
    add(tile,total,21,0,0);
    tile.setFocusable(true);press(tile);
    tile.setOnClickListener(v->{index=k;section=0;global=false;setup();});
    add(row,tile,126,1,4);
   }
   add(p,row,-2,0,0);
  }
 }
 void home(){
  portrait();global=false;section=0;
  LinearLayout p=page(0,PAPER,true),top=box(true);
  TextView menu=btn("☰",PANEL,this::openMenu);
  menu.setTypeface(Typeface.DEFAULT_BOLD);menu.setTextSize(22);menu.setContentDescription("Menu");
  add(top,menu,50,1,2);
  add(top,fit("Open Charade",32,LIME),62,4,0);
  add(top,btn(new String[]{"DA","EN","FR"}[lang],PANEL,this::language),50,1,2);
  line(p,top);
  line(p,btn(t("Bland alle kategorier","Shuffle all categories","Mélanger les catégories")+"  ↝",VIOLET,()->{index=mixIndex;section=0;setup();}));
  line(p,heading(t("Klassikere","Classics","Classiques")));
  tileRow(p,Game.CLASSICS);
  line(p,heading(t("Temaer","Special categories","Thèmes")));
  tileRow(p,Game.THEMES);
 }
 void language(){
  new AlertDialog.Builder(this).setItems(new String[]{"Dansk","English","Français"},(d,i)->{
   lang=i;prefs.edit().putInt("lang",i).apply();if(global)settings();else home();
  }).show();
 }
 public boolean dispatchTouchEvent(MotionEvent e){
  int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){
   startX=e.getX();startY=e.getY();tracking=phase==0||phase==9;
  }
  if(tracking&&action==MotionEvent.ACTION_MOVE){
   float dx=e.getX()-startX,dy=Math.abs(e.getY()-startY);
   if(dy>dp(28)||e.getPointerCount()!=1)tracking=false;
   else if((phase==0&&dx>dp(64))||(phase==9&&dx<-dp(64))){
    MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);
    super.dispatchTouchEvent(cancel);cancel.recycle();tracking=false;
    if(phase==0)openMenu();else closeMenu();
    return true;
   }
  }
  return super.dispatchTouchEvent(e);
 }
 void closeMenu(){
  if(phase!=9)return;
  root.removeView(drawer);drawer=null;phase=0;
  root.getChildAt(0).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
 }
 void openMenu(){
  if(phase!=0)return;
  phase=9;
  root.getChildAt(0).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  FrameLayout shade=new FrameLayout(this);drawer=shade;
  shade.setBackgroundColor(0x99000000);shade.setOnClickListener(v->closeMenu());
  ScrollView scroll=new ScrollView(this);scroll.setClickable(true);scroll.setBackgroundColor(INK);
  int width=Math.min(dp(340),root.getWidth()*85/100);
  shade.addView(scroll,new FrameLayout.LayoutParams(width,-1,Gravity.START));
  LinearLayout p=box(false);p.setPadding(dp(14),dp(25),dp(14),dp(14));p.setClickable(true);scroll.addView(p);
  line(p,fit("Open Charade",30,LIME));
  line(p,btn(t("‹  Kategorier","‹  Categories","‹  Catégories"),PANEL,this::closeMenu));
  line(p,btn(settingsTitle(),VIOLET,()->{closeMenu();settings();}));
  line(p,btn(historyTitle(),PANEL,()->{closeMenu();history();}));
  line(p,label("v1.4.1",15,MUTED));
  root.addView(shade);scroll.setTranslationX(-width);scroll.animate().translationX(0).setDuration(180).start();
 }
 void refreshOptions(){if(global)settings();else setup();}
 void settings(){
  global=true;
  LinearLayout p=page(10,PAPER,true);
  line(p,btn("‹   "+t("Tilbage","Back","Retour"),PANEL,this::home));
  line(p,heading(settingsTitle()));
  line(p,btn(t("Sprog","Language","Langue")+"   ·   "+new String[]{"Dansk","English","Français"}[lang],PANEL,this::language));
  line(p,btn(sound?t("Lyd til","Sound on","Son activé"):t("Lyd fra","Sound off","Son désactivé"),sound?LIME:PANEL,()->{
   sound=!sound;prefs.edit().putBoolean("sound",sound).apply();beep(1);settings();
  }));
  options(p);
 }
 void options(LinearLayout p){
  line(p,heading(t("Rundetid","Round length","Durée de la manche")));
  for(int i=0;i<6;i+=3){
   LinearLayout times=box(true);
   for(int j=i;j<i+3;j++){
    int s=Game.TIMES[j];
    add(times,btn(s+" s",seconds==s?LIME:PANEL,()->duration(s)),50,1,4);
   }
   add(p,times,-2,0,0);
  }
  boolean preset=false;
  for(int s:Game.TIMES)if(s==seconds)preset=true;
  line(p,btn(t("Vælg selv","Custom time","Personnaliser")+"   ·   "+Game.clock(seconds),preset?PANEL:LIME,this::custom));
  if(gravity!=null){
   LinearLayout modes=box(true);
   for(int i=0;i<2;i++){
    boolean on=i==0;
    add(modes,btn(on?t("Kun vip","Tilt only","Inclinaison"):t("Knapper","Buttons","Boutons"),motion==on?LIME:PANEL,()->{
     motion=on;prefs.edit().putBoolean("tiltOnly",on).apply();refreshOptions();
    }),50,1,4);
   }
   add(p,modes,-2,0,0);
  }
  if(useTilt())line(p,btn(sensitivity()+"   "+angles(downAngle,upAngle),PANEL,this::editTilt));
 }
 Game.Deck chosen;
 String[] filmGroups(){
  return new String[]{t("Alle film","All films","Tous les films"),index==2?"Disney":"MCU",index==2?"Pixar":"Spider-Man & X-Men"};
 }
 String historyTitle(){return t("Versionshistorik","Version history","Historique des versions");}
 void history(){
  LinearLayout p=page(6,PAPER,true);
  line(p,btn("‹   "+t("Tilbage","Back","Retour"),PANEL,this::home));
  line(p,heading(historyTitle()));
  line(p,label(t("Installeret","Installed","Installée")+"   ·   1.4.1",16,MUTED));
  line(p,btn(t("Søg efter opdateringer","Check for updates","Vérifier les mises à jour"),LIME,()->Updates.check(this)));
  try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(getAssets().open("history.txt"),"UTF-8"))){
   String version;
   while((version=in.readLine())!=null){
    TextView title=heading((version.equals("1.0")||version.equals("1.1")||version.equals("1.2")?"Tilt Party  ":"Open Charade  ")+version);title.setTextColor(LIME);line(p,title);
    TextView body=label(t(in.readLine(),in.readLine(),in.readLine()),17,WHITE);
    body.setGravity(Gravity.START);body.setTypeface(Typeface.DEFAULT);line(p,body);
   }
  }catch(java.io.IOException e){throw new RuntimeException(e);}
 }
 String bagKey(){return Game.bagKey(index,mixIndex)+(section==0?"":"."+section);}
 Game.Deck deck(){return chosen;}
 String category(){return section==0?deck().title[lang+1]:filmGroups()[section];}
 boolean useTilt(){return gravity!=null&&motion;}
 void duration(int s){
  seconds=s;prefs.edit().putInt("time",s).apply();refreshOptions();
 }
 void custom(){
  EditText field=new EditText(this);
  field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
  field.setText(""+seconds);field.setSelectAllOnFocus(true);field.setGravity(Gravity.CENTER);field.setTextSize(26);
  String range=t("5–3600 sekunder","5–3600 seconds","5–3600 secondes");
  AlertDialog d=new AlertDialog.Builder(this).setTitle(range).setView(field)
   .setPositiveButton("OK",null).setNegativeButton(android.R.string.cancel,null).create();
  d.show();
  d.getButton(-1).setOnClickListener(v->{
   int s=0;
   try{s=Integer.parseInt(field.getText().toString());}catch(NumberFormatException ignored){}
   if(!Game.valid(s)){field.setError(range);return;}
   d.dismiss();duration(s);
  });
  field.setOnEditorActionListener((v,a,e)->{d.getButton(-1).performClick();return true;});
  field.requestFocus();d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
 }
 int downAngle=25,upAngle=25,draftDown,draftUp,mode,customDown,customUp;
 TextView trialAngle,trialStatus;
 long lastTrial;
 String sensitivity(){return t("Vippefølsomhed","Tilt sensitivity","Sensibilité");}
 String angles(int down,int up){return "↓ "+down+"°   ↑ "+up+"°";}
 void editTilt(){
  draftZero=zero;
  mode=prefs.getInt("sensitivity",1);
  customDown=prefs.getInt("customDown",25);customUp=prefs.getInt("customUp",25);
  chooseMode(mode);
 }
 void chooseMode(int i){
  mode=i;
  draftDown=i==3?customDown:Game.Tilt.PRESETS[i];
  draftUp=i==3?customUp:Game.Tilt.PRESETS[i];
  tiltSettings();
 }
 void slider(LinearLayout p,boolean down){
  int value=down?draftDown:draftUp;
  String caption=down?t("↓ Ned · Rigtigt","↓ Down · Correct","↓ Bas · Trouvé"):t("↑ Op · Pas","↑ Up · Pass","↑ Haut · Passer");
  TextView info=label(caption+"   "+value+"°",18,down?LIME:PEACH);
  line(p,info);
  SeekBar bar=new SeekBar(this);
  bar.setContentDescription(caption);
  bar.setMax(Game.Tilt.MAX);bar.setMin(Game.Tilt.MIN);bar.setProgress(value);
  android.content.res.ColorStateList tint=android.content.res.ColorStateList.valueOf(down?LIME:PEACH);
  bar.setThumbTintList(tint);bar.setProgressTintList(tint);
  bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){}
   public void onProgressChanged(SeekBar s,int val,boolean user){
    if(down)customDown=draftDown=val;else customUp=draftUp=val;
    info.setText(caption+"   "+val+"°");
   }
  });
  add(p,bar,48,0,0);
 }
 void tiltSettings(){
  portrait();
  LinearLayout p=page(7,PAPER,true);
  line(p,heading(sensitivity()));
  line(p,label(t("Jo lavere vinkel, jo mindre skal du vippe.","Smaller angles need less movement.","Un angle plus petit demande moins de mouvement."),16,MUTED));
  String[] names={t("Let","Light","Léger"),t("Normal","Normal","Normal"),t("Stort vip","Firm","Ample"),t("Tilpas","Custom","Sur mesure")};
  for(int row=0;row<2;row++){
   LinearLayout pair=box(true);
   for(int j=0;j<2;j++){
    final int i=2*row+j;
    add(pair,btn(names[i]+(i==3?"":"  "+Game.Tilt.PRESETS[i]+"°"),mode==i?LIME:PANEL,()->chooseMode(i)),54,1,4);
   }
   add(p,pair,-2,0,0);
  }
  if(mode==3){slider(p,true);slider(p,false);}
  else line(p,label(angles(draftDown,draftUp),24,WHITE));
  line(p,btn(t("Kalibrer nulpunkt","Calibrate neutral","Calibrer le neutre")+"   ·   "+(draftZero>0?"+":"")+draftZero+"°",PANEL,this::calibrate));
  if(draftZero!=0)line(p,btn(t("Nulstil til lodret","Reset to vertical","Revenir à la verticale"),PANEL,()->{draftZero=0;tiltSettings();}));
  line(p,btn(t("Prøv vip","Test tilt","Tester les gestes"),VIOLET,this::trial));
  LinearLayout row=box(true);
  add(row,btn(t("Annuller","Cancel","Annuler"),PANEL,this::refreshOptions),52,1,4);
  add(row,btn(t("Gem","Save","Enregistrer"),LIME,()->{
   zero=draftZero;downAngle=draftDown;upAngle=draftUp;
   prefs.edit().putInt("neutral",zero).putInt("sensitivity",mode).putInt("down",downAngle).putInt("up",upAngle)
     .putInt("customDown",customDown).putInt("customUp",customUp).apply();
   refreshOptions();
  }),52,1,4);
  line(p,row);
 }
 int zero,draftZero;
 Game.Calibration calibration;
 long measureAt;
 void calibrate(){
  setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
  LinearLayout p=page(11,INK,false);
  calibration=new Game.Calibration();
  measureAt=now()+3000;
  line(p,label(t("Hold mobilen mod panden i din normale stilling.","Rest the phone at your forehead in your usual position.","Tiens le téléphone contre ton front dans ta position habituelle."),18,MUTED));
  trialStatus=fit("3",42,WHITE);add(p,trialStatus,0,1,0);
  line(p,btn(t("Annuller","Cancel","Annuler"),PANEL,this::tiltSettings));
  if(!sensors.registerListener(this,gravity,SensorManager.SENSOR_DELAY_GAME))
   trialStatus.setText(t("Ingen sensor","Sensor unavailable","Capteur indisponible"));
 }
 void capture(float z,long ms){
  long left=measureAt-now();
  if(left>0){trialStatus.setText(""+((left+999)/1000));return;}
  double angle=Game.Tilt.signed(z);
  if(calibration.add(angle,ms)){
   sensors.unregisterListener(this);phase=12;
   draftZero=calibration.result();beep(1);
   trialStatus.setTextColor(LIME);trialStatus.setText("✓  "+draftZero+"°");
   handler.postDelayed(this::tiltSettings,1250);
  }else{
   trialStatus.setText(Math.abs(angle)>25?t("Hold mere lodret","Hold closer to vertical","Redresse un peu"):t("Hold stille …","Hold still …","Ne bouge plus …"));
  }
 }
 void trial(){
  setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
  LinearLayout p=page(8,INK,false);
  tilt=new Game.Tilt(draftDown,draftUp,draftZero);
  lastTrial=-1;
  line(p,label(angles(draftDown,draftUp),21,MUTED));
  trialAngle=label("0°",34,WHITE);line(p,trialAngle);
  trialStatus=fit(t("Ret op","Hold upright","Redresse le téléphone"),44,WHITE);
  add(p,trialStatus,0,1,0);
  line(p,btn(t("Tilbage til indstillinger","Back to settings","Retour aux réglages"),PANEL,this::tiltSettings));
  if(!sensors.registerListener(this,gravity,SensorManager.SENSOR_DELAY_GAME))
   trialStatus.setText(t("Sensor ikke tilgængelig","Sensor unavailable","Capteur indisponible"));
 }
 void trialSample(float z,long ms){
  int answer=tilt.sample(z,ms);
  if(answer!=0){
   beep(answer);lastTrial=ms;
   trialStatus.setText(answer==1?t("↓ Rigtigt","↓ Correct","↓ Trouvé"):t("↑ Pas","↑ Pass","↑ Passer"));
   trialStatus.setTextColor(answer==1?LIME:PEACH);
  }else if(lastTrial<0||ms-lastTrial>650){
   trialStatus.setTextColor(WHITE);
   trialStatus.setText(tilt.ready?t("Klar","Ready","Prêt"):t("Ret op","Hold upright","Redresse le téléphone"));
  }
  z=tilt.relative(z);
  int angle=Game.Tilt.degrees(z);
  trialAngle.setText((angle==0?"":z<0?"↓ ":"↑ ")+angle+"°");
 }
 void setup(){
  global=false;
  chosen=Game.films(decks.get(index),index,section);
  portrait();LinearLayout p=page(1,PAPER,true);
  LinearLayout nav=box(true);
  TextView back=btn("‹",PANEL,this::home);back.setTextSize(27);
  back.setContentDescription(t("Tilbage","Back","Retour"));add(nav,back,50,1,2);
  add(nav,fit(category(),28,WHITE),56,4,0);
  add(nav,sticker(index),56,1.5f,0);line(p,nav);
  if(index==2||index==20){
   String[] names=filmGroups();
   String[] choices=names.clone();
   for(int i=0;i<3;i++)choices[i]+="   ·   "+Game.films(decks.get(index),index,i).cards.size();
   line(p,btn(choices[section]+"   ▾",VIOLET,()->new AlertDialog.Builder(this)
    .setTitle(decks.get(index).title[lang+1]).setItems(choices,(d,i)->{section=i;setup();}).show()));
  }
  options(p);
  TextView help=label(t("Hold mobilen vandret mod panden med skærmen udad. De andre mimer eller giver ledetråde.",
   "Hold the phone sideways at your forehead, facing out. Friends mime or give clues.",
   "Tiens le téléphone à l’horizontale contre ton front, écran vers les autres. Ils miment ou donnent des indices."),16,MUTED);
  help.setTypeface(Typeface.create("sans-serif-medium",0));line(p,help);
  if(useTilt())line(p,label(t("↓ Rigtigt    ↑ Pas\nRet op efter hvert vip","↓ Correct    ↑ Pass\nReturn upright after each tilt","↓ Trouvé    ↑ Passer\nRedresse après chaque geste"),17,WHITE));
  line(p,btn(t("Start runde","Start round","Jouer")+"   ·   "+Game.clock(seconds)+"   →",VIOLET,this::start));
 }
 void start(){
  game=new Game();remaining=seconds*1000;
  order=Game.shuffle(deck().cards.size(),prefs.getString(bagKey(),""));
  countdown();
 }
 void countdown(){
  setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
  LinearLayout p=page(2,VIOLET,false);
  tilt=new Game.Tilt(downAngle,upAngle,zero);
  if(useTilt())sensors.registerListener(this,gravity,SensorManager.SENSOR_DELAY_GAME);
  line(p,label(t("Mobilen mod panden!","Phone to forehead!","Téléphone sur le front !"),24,WHITE));
  TextView number=label("3",100,LIME);add(p,number,0,1,0);
  handler.post(new Runnable(){int n=3;public void run(){
   if(n==0){play();return;}
   number.setText(""+n--);
   number.setScaleX(.6f);number.setScaleY(.6f);
   number.animate().scaleX(1).scaleY(1).setDuration(280).setInterpolator(new android.view.animation.OvershootInterpolator()).start();beep(0);handler.postDelayed(this,1000);
  }});
 }
 boolean feedback;
 void play(){
  LinearLayout p=page(3,INK,false),bar=box(true);
  timer=label("",25,WHITE);points=label("",23,LIME);
  add(bar,points,50,1,0);add(bar,timer,50,2,0);
  add(bar,btn("Ⅱ  Pause",PANEL,this::pause),50,1,0);
  add(p,bar,50,0,0);
  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  progress.setMax(seconds*1000);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(LIME));
  progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));
  add(p,progress,12,0,2);
  word=label("",80,WHITE);
  word.setAutoSizeTextTypeUniformWithConfiguration(12,112,2,2);
  word.setMaxLines(4);
  add(p,word,0,1,0);
  if(!useTilt()||!sensors.registerListener(this,gravity,SensorManager.SENSOR_DELAY_GAME)){
   LinearLayout actions=box(true);
   add(actions,btn("↑  "+t("Pas","Pass","Passer"),PEACH,()->answer(-1)),50,1,3);
   add(actions,btn("↓  "+t("Rigtigt","Correct","Trouvé"),LIME,()->answer(1)),50,1,3);
   add(p,actions,56,0,0);
  }
  game.end=now()+remaining;lastSecond=-1;showCard();tick();
 }
 String card(int i){return deck().cards.get(order.get(i))[lang];}
 void showCard(){
  int i=game.results.size();
  if(game.left(now())==0){finishRound();return;}
  if(i==order.size())Game.refill(order,deck().cards.size());
  feedback=false;root.setBackgroundColor(INK);
  word.setTextColor(WHITE);word.setText(card(i));points.setText("✓  "+game.score);
  word.setScaleX(.88f);word.setScaleY(.88f);word.animate().scaleX(1).scaleY(1).setDuration(135).start();
  prefs.edit().putString(bagKey(),android.text.TextUtils.join(",",order.subList(i+1,order.size()))).apply();
 }
 void tick(){
  if(phase!=3)return;
  int ms=game.left(now());
  if(ms==0){finishRound();return;}
  int s=(ms+999)/1000;
  if(s!=lastSecond){
   lastSecond=s;timer.setText(Game.clock(s));timer.setTextColor(ms<=5000?PEACH:WHITE);
   if(s<=5)progress.setProgressTintList(android.content.res.ColorStateList.valueOf(PEACH));
  }
  progress.setProgress(ms);handler.postDelayed(this::tick,Math.min(ms,60));
 }
 void answer(int value){
  if(phase!=3||feedback)return;
  if(!game.answer(value,now())){finishRound();return;}
  feedback=true;beep(value);
  points.setText("✓  "+game.score);
  root.setBackgroundColor(value==1?0xff125a50:0xff82354d);
  word.setText(value==1?t("Rigtigt!","Correct!","Trouvé !"):t("Pas","Pass","Passé"));
  word.setTextColor(value==1?LIME:PEACH);
  handler.postDelayed(this::showCard,350);
 }
 public void onSensorChanged(SensorEvent event){
  if(phase==11){capture(event.values[2],event.timestamp/1000000);return;}
  if(phase==8){trialSample(event.values[2],event.timestamp/1000000);return;}
  if(phase==2||phase==3){
   int v=tilt.sample(event.values[2],event.timestamp/1000000);
   if(v!=0)answer(v);
  }
 }
 public void onAccuracyChanged(Sensor s,int i){}
 void beep(int n){
  if(sound&&tone!=null)tone.startTone(n==1?ToneGenerator.TONE_PROP_ACK:n==-1?ToneGenerator.TONE_PROP_NACK:n==2?ToneGenerator.TONE_PROP_BEEP2:ToneGenerator.TONE_PROP_BEEP,240);
 }
 void pause(){
  if(phase==3)remaining=game.left(now());
  if(remaining==0){finishRound();return;}
  LinearLayout p=page(4,PAPER,true);
  line(p,label("Ⅱ   "+t("Pause","Paused","Pause"),28,WHITE));
  line(p,btn(t("Fortsæt","Resume","Reprendre"),VIOLET,this::countdown));
  line(p,btn(t("Slut runden","End round","Terminer la manche"),WHITE,this::finishRound));
 }
 void finishRound(){
  portrait();beep(2);
  LinearLayout p=page(5,PAPER,true);
  line(p,label(category()+"   ·   "+Game.clock(seconds),21,WHITE));
  LinearLayout result=box(false);round(result,VIOLET,26);
  add(result,sticker(index),88,0,0);
  TextView score=label(""+game.score,58,LIME);
  line(result,score);
  line(result,label(t("Rigtige","Correct","Trouvés")+"   ·   "+(game.results.size()-game.score)+t(" pas"," passed"," passés"),18,WHITE));
  line(p,result);
  line(p,btn(t("Spil igen","Play again","Rejouer")+"   →",LIME,this::start));
  line(p,btn(t("Skift tid","Change time","Changer la durée"),PANEL,this::setup));
  line(p,btn(t("Skift kategori","Change category","Autre catégorie"),PANEL,this::home));
  if(!game.results.isEmpty())line(p,heading(t("Rundens kort","Round recap","Récapitulatif")));
  for(int i=0;i<game.results.size();i++){
   boolean ok=game.results.get(i)==1;
   TextView v=label((ok?"✓  ":"↑  ")+card(i),18,ok?LIME:PEACH);
   v.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);v.setPadding(dp(16),dp(10),dp(12),dp(10));
   round(v,PANEL,14);line(p,v);
  }
 }
 public void onBackPressed(){
  if(phase==9)closeMenu();else if(phase==0)super.onBackPressed();
  else if(phase==2||phase==3)pause();
  else if(phase==8||phase==11||phase==12)tiltSettings();else if(phase==7)refreshOptions();else if(phase==4)countdown();else home();
 }
 protected void onPause(){if(phase==2||phase==3)pause();else if(phase==8||phase==11||phase==12)tiltSettings();super.onPause();}
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==81&&getPackageManager().canRequestPackageInstalls()&&ApkProvider.file(this).isFile())Updates.install(this);
 }
 protected void onDestroy(){
  handler.removeCallbacksAndMessages(null);sensors.unregisterListener(this);
  if(tone!=null)tone.release();super.onDestroy();
 }
}












