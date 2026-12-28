package dk.tiltparty.game;
import java.util.*;
import java.io.*;

class Game {
 static class Deck {
  String[] title;
  List<String[]> cards=new ArrayList<>();
  Deck(String[] row){title=row;}
 }
 static List<Deck> read(InputStream stream) throws IOException {
  List<Deck> all=new ArrayList<>();
  try(BufferedReader in=new BufferedReader(new InputStreamReader(stream,"UTF-8"))){
   String line;
   while((line=in.readLine())!=null){
    if(line.trim().isEmpty())continue;
    String[] row=line.split("[|]");
    if(row.length==4)all.add(new Deck(row));
    else if(row.length==3)all.get(all.size()-1).cards.add(row);
    else throw new IOException(line);
   }
  }
  return all;
 }
 // All decks and their subsets share an English card ID across languages.
 static class Session {
  final Set<String> seen=new HashSet<>();
  String id(String[] card){return card[1];}
  boolean show(String[] card){return seen.add(id(card));}
  List<Integer> draw(Deck d){
   List<Integer> out=new ArrayList<>();
   for(int i=0;i<d.cards.size();i++)if(!seen.contains(id(d.cards.get(i))))out.add(i);
   Collections.shuffle(out);
   return out;
  }
  int remaining(Deck d){
   int n=0;
   for(String[] card:d.cards)if(!seen.contains(id(card)))n++;
   return n;
  }
 }
 static final int[] TIMES={30,60,90,120,180,300};
 static boolean valid(int s){return s>=5 && s<=3600;}
 static String clock(int s){return s/60+":"+(s%60<10?"0":"")+s%60;}
 static boolean horizontal(int page){
  return page==2||page==3||page==4||page==8||page==11||page==12;
 }
 static final int[] CLASSICS={0,1,5,3,4,6,7,8,9,11,10,12};
 static final int[][] FOLDERS={
  {2,20,21,22,23,26},{27,14,24,25},{28,29},{30,31,32},
  {33,34,35,36},{37,38,13,15,17},{39,40,41,44,42,43},{16,18,19}
 };
 static Deck combine(List<Deck> source,Set<Integer> selection){
  Deck mixed=new Deck(new String[]{"","Mit miks","Custom shuffle","Mélange au choix"});
  for(int id:selection)mixed.cards.addAll(source.get(id).cards);
  return mixed;
 }
 static Deck films(Deck all,int index,int section){
  if(section==0)return all;
  Deck result=new Deck(all.title);
  Set<Integer> pixar=new HashSet<>(Arrays.asList(15,16,17,18,19,20,21,25,40,41,42,43,44,45,46,47,48,49,50,59));
  for(int n=1;n<=all.cards.size();n++){
   int group=index==2?(pixar.contains(n)?2:1):(n<=30?1:2);
   if(group==section)result.cards.add(all.cards.get(n-1));
  }
  return result;
 }
 static class Calibration {
  long start=-1;
  double sum,min,max;
  int count;
  boolean add(double angle,long now){
   if(!Double.isFinite(angle)||Math.abs(angle)>25){start=-1;count=0;return false;}
   if(start<0||angle<max-4||angle>min+4){
    min=max=angle;start=now;count=0;sum=0;
   }
   min=Math.min(min,angle);max=Math.max(max,angle);sum+=angle;count++;
   return now-start>=1000&&count>=8;
  }
  int result(){return (int)Math.round(sum/count);}
 }
 static class Tilt {
  static final int MIN=10, MAX=60;
  static final int[] PRESETS={15,25,40};
  static float gravity(double degrees){
   return (float)(9.80665*Math.sin(Math.toRadians(degrees)));
  }
  static int degrees(float z){
   return (int)Math.round(Math.toDegrees(Math.asin(Math.min(1,Math.abs(z)/9.80665))));
  }
  static double signed(float z){
   return Math.toDegrees(Math.asin(Math.max(-1,Math.min(1,z/9.80665))));
  }
  final int offset;
  float relative(float z){
   if(offset==0)return z;
   return gravity(Math.max(-90,Math.min(90,signed(z)-offset)));
  }
  final float down,up;
  Tilt(){this(25,25);}
  Tilt(int downDegrees,int upDegrees){this(downDegrees,upDegrees,0);}
  Tilt(int downDegrees,int upDegrees,int zero){
   if(Math.abs(zero)>25)throw new IllegalArgumentException();
   offset=zero;
   if(downDegrees<MIN||downDegrees>MAX||upDegrees<MIN||upDegrees>MAX)
    throw new IllegalArgumentException("Invalid tilt angle");
   down=gravity(downDegrees);up=gravity(upDegrees);
  }
  boolean ready;
  long neutral=-1, crossing;
  int direction;
  int sample(float z,long now){
   z=relative(z);
   // Each direction has its own neutral band, always inside its trigger angle.
   float limit=z<0?down:up;
   if(Math.abs(z)<Math.min(3.0f,limit*.72f)){
    if(neutral<0)neutral=now;
    if(now-neutral>=50)ready=true;
   }else neutral=-1;
   if(!ready||Math.abs(z)+.00001f<limit){direction=0;return 0;}
   int sign=z<0?1:-1;
   if(direction!=sign){direction=sign;crossing=now;}
   if(now-crossing<25 && Math.abs(z)<6.4f)return 0;
   ready=false;direction=0;
   return sign;
  }
 }
 long end;
 int score;
 List<Integer> results=new ArrayList<>();
 int correct(int i){
  int value=-results.get(i);
  results.set(i,value);
  score+=value;
  return value;
 }
 int left(long now){return (int)Math.max(0,end-now);}
 boolean answer(int value,long now){
  if(left(now)==0)return false;
  results.add(value);
  if(value==1)score++;
  return true;
 }
}
