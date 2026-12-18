package it.orbita.terminal;
import android.content.*;
import android.graphics.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
import static it.orbita.terminal.Scope.*;

final class Feeds {
 static final ExecutorService pool=Executors.newFixedThreadPool(3);
 static final String[] urls={
 "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/4.5_day.geojson",
 "https://services.swpc.noaa.gov/json/planetary_k_index_1m.json",
 "https://services.swpc.noaa.gov/json/rtsw/rtsw_wind_1m.json",
 "https://celestrak.org/NORAD/elements/gp.php?CATNR=25544&FORMAT=TLE",
 "https://api.rainviewer.com/public/weather-maps.json"};
 static final long[] delay={5*MIN,10*MIN,15*MIN,6*HOUR,10*MIN},next=new long[5];
 static volatile Quake[] events=new Quake[0];
 static volatile Kp kp;static volatile Wind wind;
 static volatile String tle;
 static volatile Rain rain;
 static String center="";
 static boolean init;
 static final class Rain{
  final String center;final long at;final int[] grid;
  Rain(String name,long t,Bitmap b){
   center=name;at=t;grid=new int[128*128];
   Bitmap.createScaledBitmap(b,128,128,true).getPixels(grid,0,128,0,0,128,128);
  }
 }
 static byte[] read(String url,int max)throws Exception{
  HttpURLConnection h=(HttpURLConnection)new URL(url).openConnection();
  h.setConnectTimeout(6000);h.setReadTimeout(9000);
  h.setRequestProperty("User-Agent","Orbita83/2.0 (Android wallpaper)");
  try(InputStream in=h.getInputStream()){return bytes(in,max);}finally{h.disconnect();}
 }
 static byte[] bytes(InputStream in,int max)throws IOException{
  ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[4096];
  while(o.size()<max){int n=in.read(b,0,Math.min(max-o.size(),b.length));if(n<0)break;o.write(b,0,n);}return o.toByteArray();
 }
 static void parse(int i,String raw)throws Exception{
  if(i==0)events=quakes(raw);
  if(i==1)kp=new Kp(raw);
  if(i==2)wind=new Wind(raw);
  if(i==3){new Sat(raw);tle=raw;}
 }
 static void radar(String raw,String key,SharedPreferences p)throws Exception{
  JSONArray past=new JSONObject(raw).getJSONObject("radar").getJSONArray("past");
  JSONObject last=past.getJSONObject(past.length()-1);
  String path=last.getString("path");long at=last.getLong("time")*1000;
  if(!path.matches("/v2/radar/[a-zA-Z0-9_-]+")||!recent(at,90*MIN))throw new IOException();
  if(!key.equals(Fix.key(p))||!p.getBoolean("web",true)||!p.getBoolean("rain",true))return;
  String ll=key.startsWith("@")?key.substring(1).replace(',','/'):key.equalsIgnoreCase("Nepi")?"42.24/12.35":String.format(Locale.US,"%.2f/%.2f",p.getFloat("wxLat",42.24f),p.getFloat("wxLon",12.35f));
  byte[] png=read("https://tilecache.rainviewer.com"+path+"/256/7/"+ll+"/2/1_1.png",500000);
  Bitmap b=BitmapFactory.decodeByteArray(png,0,png.length);
  if(b==null||b.getWidth()!=256)throw new IOException();
  if(key.equals(Fix.key(p))&&p.getBoolean("web",true))rain=new Rain(key,at,b);
 }
 static synchronized void poll(Context c,SharedPreferences p){
  long now=System.currentTimeMillis();
  SharedPreferences cache=c.getSharedPreferences("feeds",0);
  if(!init){
   init=true;
   try(InputStream in=c.getAssets().open("iss.txt")){parse(3,new String(bytes(in,256),"UTF-8"));}catch(Exception ignore){}
   for(int i=0;i<4;i++)try{
    parse(i,cache.getString("s"+i,""));next[i]=cache.getLong("t"+i,0)+delay[i];
   }catch(Exception ignore){}
  }
  String key=Fix.key(p);
  if(!center.equals(key)){center=key;next[4]=0;rain=null;}
  for(int k=0;k<5;k++){
   final int i=k;
   if(i==4){
    if(!p.getBoolean("web",true)||!p.getBoolean("rain",true)){rain=null;next[4]=0;continue;}
    if(!key.startsWith("@")&&!key.equalsIgnoreCase("Nepi")&&!key.equals(p.getString("wxKey","")))continue;
   }else if(!p.getBoolean("feeds",true))continue;
   if(now<next[i])continue;
   next[i]=now+delay[i];
   pool.execute(()->{
    try{
     String s=new String(read(urls[i],i==2?12288:512000),"UTF-8");
     if(i==4)radar(s,key,p);
     else{
      parse(i,s);
      cache.edit().putString("s"+i,s).putLong("t"+i,now).apply();
     }
    }catch(Exception ex){
     synchronized(Feeds.class){next[i]=now+(i==3?HOUR:3*MIN);}
    }
   });
  }
 }
}
