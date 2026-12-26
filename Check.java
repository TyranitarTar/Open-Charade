package dk.tiltparty.game;
import java.io.*;
import java.util.*;
import java.util.zip.*;
public class Check {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  check(Release.newer("1.10","1.9")&&Release.newer("1.3.1","1.3")&&!Release.newer("1.3","1.3.0")&&!Release.newer("1.2","1.3"));
  try{Release.url("../other");throw new AssertionError();}catch(IllegalArgumentException expected){}
  check(Release.newer("1.4","1.3")&&Release.newer("1.4.1","1.4"));
  check("1.4.1".equals(Release.latest("1.4","1.4.1")));
  check("1.4.1".equals(Release.latest("1.4.1","1.4")));
  check("1.4.1".equals(Release.latest(null,"1.4.1")));
  check("1.4.1".equals(Release.latest("1.4.1",null)));
  try{Release.latest(null,null);throw new AssertionError();}catch(IllegalArgumentException expected){}
  ZipFile apk=new ZipFile("OpenCharade.apk");
  check(apk.getEntry("classes.dex")!=null);
  List<Game.Deck> decks=Game.read(apk.getInputStream(apk.getEntry("assets/cards.txt")));
  check(decks.size()==21);
  Set<Integer> tiles=new HashSet<>();
  check(Game.CLASSICS.length==10);
  for(int[] list:new int[][]{Game.CLASSICS,Game.THEMES})for(int id:list)check(id>=0&&id<21&&tiles.add(id));
  check(tiles.size()==21);
  for(int id:new int[]{2,20}){
   Game.Deck all=decks.get(id),first=Game.films(all,id,1),second=Game.films(all,id,2);
   check(first.cards.size()==(id==2?40:30)&&second.cards.size()==(id==2?20:15));
   check(Collections.disjoint(first.cards,second.cards)&&all.cards.size()==first.cards.size()+second.cards.size());
  }
  for(int origin=-25;origin<=25;origin++){
   Game.Calibration c=new Game.Calibration();
   check(!c.add(45,0));
   for(int i=1;i<=10;i++)check(!c.add(origin,100*i));
   check(c.add(origin,1100)&&c.result()==origin);
   Game.Tilt trial=new Game.Tilt(15,35,origin);
   float center=Game.Tilt.gravity(origin);
   check(trial.sample(center,0)==0&&trial.sample(center,80)==0&&trial.ready);
   check(trial.sample(Game.Tilt.gravity(origin-16),100)==0&&trial.sample(Game.Tilt.gravity(origin-16),140)==1);
   check(trial.sample(center,200)==0&&trial.sample(center,280)==0&&trial.ready);
   check(trial.sample(Game.Tilt.gravity(origin+33),310)==0);
   check(trial.sample(Game.Tilt.gravity(origin+36),350)==0&&trial.sample(Game.Tilt.gravity(origin+36),400)==-1);
  }
  Set<String> keys=new HashSet<>();
  for(int i=0;i<=21;i++){
   String key=Game.bagKey(i,21);
   check(keys.add(key)&&!key.equals("bag10"));
   if(i<10)check(key.equals("bag"+i));
  }
  for(int lang=0;lang<3;lang++){
   Set<String> words=new HashSet<>();
   for(Game.Deck d:decks)for(String[] row:d.cards)if(!words.add(row[lang].toLowerCase(Locale.ROOT)))throw new AssertionError(row[lang]);
   check(words.size()==1530);
  }
  try(BufferedReader in=new BufferedReader(new InputStreamReader(apk.getInputStream(apk.getEntry("assets/history.txt")),"UTF-8"))){
   for(String version:new String[]{"1.4.1","1.4","1.3","1.2","1.1","1.0"}){
    check(version.equals(in.readLine()));
    for(int i=0;i<3;i++)check(in.readLine().length()>20);
   }
  }
  for(Game.Deck d:decks){
   check(d.cards.size()==(d==decks.get(2)?60:d==decks.get(20)?45:75));
   for(int lang=0;lang<3;lang++){
    Set<String> seen=new HashSet<>();
    for(String[] card:d.cards)check(!card[lang].trim().isEmpty()&&seen.add(card[lang]));
   }
  }
  check(!Game.bagKey(21,21).equals("mix.v12"));
  for(int size:new int[]{60,75}){
   List<Integer> updated=Game.shuffle(size,"5,24,29");
   check(updated.size()==size&&new HashSet<>(updated).size()==size&&updated.subList(0,3).equals(Arrays.asList(5,24,29)));
  }
  for(int n=0;n<31;n++){
   List<Integer> a=Game.shuffle(30,"");
   StringJoiner j=new StringJoiner(",");
   for(int i:a.subList(n,30))j.add(""+i);
   List<Integer> b=Game.shuffle(30,j.toString());
   check(b.size()==30&&new HashSet<>(b).size()==30&&a.subList(n,30).equals(b.subList(0,30-n)));
  }
  for(int i=0;i<22;i++)check(apk.getEntry("assets/art"+i+".png").getSize()>100);
  check(apk.getEntry("assets/fredoka.ttf")!=null);
  for(int s:Game.TIMES)check(Game.valid(s));
  check(!Game.valid(4)&&Game.valid(5)&&Game.valid(3600)&&!Game.valid(3601));
  check(Game.clock(90).equals("1:30")&&Game.clock(300).equals("5:00")&&Game.clock(3600).equals("60:00"));
  for(int n:new int[]{60,75,1530}){
   List<Integer> order=Game.shuffle(n,"");
   for(int i=0;i<100;i++){
    int k=order.size();Game.refill(order,n);
    check(!order.get(k-1).equals(order.get(k))&&new HashSet<>(order.subList(k,k+n)).size()==n);
   }
  }
  check(Arrays.equals(Game.Tilt.PRESETS,new int[]{15,25,40}));
  for(int down=10;down<=60;down++)for(int up=10;up<=60;up++){
   Game.Tilt pair=new Game.Tilt(down,up);
   long ms=0;
   for(int sign:new int[]{1,-1,1}){
    int angle=sign==1?down:up;
    float below=-sign*Game.Tilt.gravity(angle-.5);
    float hit=-sign*Game.Tilt.gravity(angle);
    check(Game.Tilt.degrees(hit)==angle);
    check(pair.sample(0,ms)==0&&pair.sample(0,ms+60)==0);
    check(pair.sample(below,ms+90)==0&&pair.sample(below,ms+150)==0);
    int first=pair.sample(hit,ms+200);
    check(first+pair.sample(hit,ms+240)==sign);
    check(pair.sample(hit,ms+400)==0&&pair.sample(-9*sign,ms+500)==0);
    ms+=600;
   }
  }
  Game.Tilt tilt=new Game.Tilt();
  check(tilt.sample(-9,0)==0&&tilt.sample(1,100)==0&&tilt.sample(0,250)==0);
  check(tilt.sample(-7,300)==1&&tilt.sample(-8,600)==0&&tilt.sample(8,900)==0);
  check(tilt.sample(0,1000)==0&&tilt.sample(1,1200)==0&&tilt.sample(8,1300)==-1);
  tilt=new Game.Tilt();
  check(tilt.sample(0,0)==0&&tilt.sample(2,55)==0);
  check(tilt.sample(-4.3f,80)==0&&tilt.sample(-4.3f,110)==1);
  check(tilt.sample(-5,150)==0&&tilt.sample(5,180)==0);
  check(tilt.sample(0,210)==0&&tilt.sample(1,270)==0);
  check(tilt.sample(4.5f,480)==0&&tilt.sample(4.6f,510)==-1);
  check(tilt.sample(0,560)==0&&tilt.sample(0,620)==0);
  check(tilt.sample(4.5f,640)==0&&tilt.sample(0,650)==0&&tilt.sample(3.9f,700)==0);
  Game g=new Game();g.end=10000;
  check(g.left(100)==9900&&g.answer(1,200)&&g.answer(-1,9999)&&!g.answer(1,10000));
  check(g.score==1&&g.results.size()==2&&g.left(10001)==0);
  System.out.println("PASS: update comparison and fallback, APK contents, 1530 x 3, history, upgrade keys, art, timer, refill, shuffle, 51 offsets, film groups, 2601 tilt pairs, score, deadline");
 }
}











