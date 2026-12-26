package dk.tiltparty.game;

import android.app.AlertDialog;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;
import java.io.*;
import java.net.*;
import java.util.Arrays;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;

final class Updates {
 private static boolean busy;
 private static void get(String url,OutputStream dest,int max)throws IOException{
  HttpsURLConnection c=(HttpsURLConnection)new URL(url).openConnection();
  c.setConnectTimeout(10000);c.setReadTimeout(20000);
  c.setUseCaches(false);c.setInstanceFollowRedirects(false);
  c.setRequestProperty("User-Agent","OpenCharade-Android");
  c.setRequestProperty("Cache-Control","no-cache");
  if(url.equals(Release.CONTENTS))c.setRequestProperty("Accept","application/vnd.github.raw+json");
  try{
   if(c.getResponseCode()!=200)throw new IOException();
   try(InputStream in=c.getInputStream()){
    byte[] b=new byte[16384];
    for(int n;(n=in.read(b))!=-1;){
     if((max-=n)<0)throw new IOException();
     dest.write(b,0,n);
    }
   }
  }finally{c.disconnect();}
 }
 private static void message(Main a,String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
 private interface Job{Runnable run() throws Exception;}
 private static void run(Main a,String status,Job job){
  if(busy)return;
  busy=true;
  message(a,status);
  new Thread(()->{
   try{
    Runnable complete=job.run();
    a.runOnUiThread(()->{
     busy=false;
     if(!a.isFinishing()&&!a.isDestroyed()&&a.phase==6)complete.run();
    });
   }catch(Exception e){
    a.runOnUiThread(()->{
     busy=false;
     if(!a.isDestroyed())message(a,a.t("Kunne ikke hente eller bekræfte opdateringen.","Could not retrieve or verify the update.","Impossible de récupérer ou de vérifier la mise à jour."));
    });
   }
  }).start();
 }
 private static JSONObject read(String endpoint){
  try{
   ByteArrayOutputStream data=new ByteArrayOutputStream();
   get(endpoint,data,4096);
   JSONObject info=new JSONObject(data.toString("UTF-8"));
   Release.parts(info.getString("version"));
   return info;
  }catch(Exception unavailable){return null;}
 }
 static void check(Main a){
  run(a,a.t("Søger …","Checking …","Recherche …"),()->{
   String current=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;
   JSONObject raw=read(Release.API+"latest.json");
   JSONObject api=read(Release.CONTENTS);
   String first=raw==null?null:raw.getString("version");
   String second=api==null?null:api.getString("version");
   String tag=Release.latest(first,second);
   JSONObject info=tag.equals(second)?api:raw;
   boolean update=Release.newer(tag,current);
   boolean confirmed=tag.equals(current)&&tag.equals(first)&&tag.equals(second);
   String status=update?a.t("Ny version","Update available","Mise à jour disponible"):
    confirmed?a.t("Du har nyeste version","You’re up to date","Version à jour"):
     a.t("Tjek igen om lidt","Check again shortly","Réessaie dans un instant");
   String detail=a.t("Installeret","Installed","Installée")+"   "+current+"\\n"+
    a.t("På GitHub","On GitHub","Sur GitHub")+"   "+tag+"\\n\\n"+
    (update?info.optString(new String[]{"da","en","fr"}[a.lang],""):
     a.t("Nye versioner kan tage nogle minutter at blive synlige.","New versions may take a few minutes to appear.","Une nouvelle version peut prendre quelques minutes à apparaître."));
   return ()->{
    AlertDialog.Builder dialog=new AlertDialog.Builder(a).setTitle(status).setMessage(detail);
    if(update)dialog.setPositiveButton(a.t("Hent","Download","Télécharger"),(d,i)->download(a,tag))
     .setNegativeButton(android.R.string.cancel,null);
    else dialog.setPositiveButton("OK",null);
    dialog.show();
   };
  });
 }
 private static void download(Main a,String tag){
  run(a,a.t("Henter …","Downloading …","Téléchargement …"),()->{
   File tmp=File.createTempFile("update",".apk",a.getCacheDir());
   try{
    try(OutputStream out=new FileOutputStream(tmp)){get(Release.url(tag),out,32*1024*1024);}
    PackageManager pm=a.getPackageManager();
    PackageInfo old=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNATURES);
    PackageInfo next=pm.getPackageArchiveInfo(tmp.getAbsolutePath(),PackageManager.GET_SIGNATURES);
    if(next==null||!old.packageName.equals(next.packageName)||!tag.equals(next.versionName)
       ||next.versionCode<=old.versionCode||old.signatures==null||old.signatures.length!=1
       ||!Arrays.equals(old.signatures,next.signatures))throw new IOException();
    if(!tmp.renameTo(ApkProvider.file(a)))throw new IOException();
   }finally{tmp.delete();}
   return ()->install(a);
  });
 }
 static void install(Main a){
  boolean allowed=a.getPackageManager().canRequestPackageInstalls();
  new AlertDialog.Builder(a).setTitle("Open Charade")
   .setMessage(allowed?a.t("Opdateringen er bekræftet.","Update verified.","Mise à jour vérifiée."):
     a.t("Tillad installation fra Open Charade i Android, og vend tilbage.","Allow installs from Open Charade in Android, then return here.","Autorise les installations depuis Open Charade dans Android, puis reviens ici."))
   .setNegativeButton(android.R.string.cancel,null)
   .setPositiveButton(allowed?a.t("Installér","Install","Installer"):a.t("Indstillinger","Settings","Réglages"),(d,i)->{
    try{
     if(!allowed)a.startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())),81);
     else a.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(ApkProvider.URI,ApkProvider.TYPE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
    }catch(ActivityNotFoundException|SecurityException e){message(a,a.t("Installation ikke mulig.","Installer unavailable.","Installation indisponible."));}
   }).show();
 }
}


