package dk.tiltparty.game;

final class Release {
 static final String REPO="TyranitarTar/Open-Charade";
 static final String API="https://raw.githubusercontent.com/"+REPO+"/main/docs/";
 static final String CONTENTS="https://api.github.com/repos/"+REPO+"/contents/docs/latest.json?ref=main";
 static String latest(String first,String second){
  if(first==null&&second==null)throw new IllegalArgumentException("No version available");
  if(first==null)return second;
  if(second==null)return first;
  return newer(second,first)?second:first;
 }
 static final String FILE="OpenCharade.apk";
 static int[] parts(String name){
  if(!name.matches("v?[0-9]{1,6}([.][0-9]{1,6}){1,2}"))throw new IllegalArgumentException();
  String[] nums=name.replace("v","").split("[.]");
  int[] out=new int[3];
  for(int i=0;i<nums.length;i++)out[i]=Integer.parseInt(nums[i]);
  return out;
 }
 static boolean newer(String tag,String current){
  int[] a=parts(tag),b=parts(current);
  for(int i=0;i<3;i++)if(a[i]!=b[i])return a[i]>b[i];
  return false;
 }
 static String url(String tag){
  parts(tag);
  return API+"OpenCharade-"+tag+".apk";
 }
}



