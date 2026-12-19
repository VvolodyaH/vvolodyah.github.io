package it.orbita.terminal;

import android.content.*;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

final class Updates {
 static final String SITE="https://vvolodyah.github.io/orbita-83/";
 static final String VERSION="releaseName", CODE="releaseCode", LAST="releaseChecked", OK="releaseOK";
 static volatile boolean busy;
 private static int installed;
 static int installed(Context c){
  if(installed==0)try{installed=c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionCode;}
  catch(Exception ignored){}
  return installed;
 }
 static String available(Context c){
  SharedPreferences p=Fix.prefs(c);
  String name=p.getString(VERSION,"");
  return ReleaseInfo.newer(installed(c),p.getInt(CODE,0),name)?name:"";
 }
 static synchronized void check(Context c,boolean manual){
  SharedPreferences p=Fix.prefs(c);
  if(busy||(!manual&&!ReleaseInfo.due(System.currentTimeMillis(),p.getLong(LAST,0),p.getBoolean(OK,false))))return;
  busy=true;
  new Thread(()->{
   HttpURLConnection conn=null;
   SharedPreferences.Editor edit=p.edit();
   boolean success=false;
   try{
    conn=(HttpURLConnection)new URL(SITE+"version.json").openConnection();
    conn.setInstanceFollowRedirects(false);
    conn.setConnectTimeout(6000);conn.setReadTimeout(6000);conn.setUseCaches(false);
    if(conn.getResponseCode()!=200)throw new IOException();
    try(InputStream in=conn.getInputStream()){
     byte[] bytes=new byte[2048];int count=0,n;
     while(count<bytes.length&&(n=in.read(bytes,count,bytes.length-count))>0)count+=n;
     if(count==bytes.length)throw new IOException();
     JSONObject data=new JSONObject(new String(bytes,0,count,"UTF-8"));
     int code=data.getInt("versionCode");String name=data.getString("versionName");
     if(!"it.orbita.terminal".equals(data.getString("package"))||!ReleaseInfo.valid(code,name))throw new IOException();
     edit.putInt(CODE,code).putString(VERSION,name);success=true;
    }
   }catch(Exception ignored){/* Retain the last verified version on network failure. */}
   finally{
    if(conn!=null)conn.disconnect();
    synchronized(Updates.class){
     busy=false;
     edit.putBoolean(OK,success).putLong(LAST,System.currentTimeMillis()).apply();
    }
   }
  },"Orbita-Updates").start();
 }
}
