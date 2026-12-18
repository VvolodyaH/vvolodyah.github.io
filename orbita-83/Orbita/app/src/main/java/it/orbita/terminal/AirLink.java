package it.orbita.terminal;
import android.content.SharedPreferences;
import java.io.*;
import java.net.*;
import java.util.*;

final class AirLink {
 static volatile Flight[] traffic=Flight.NONE;
 static volatile String status="SYNC";
 private static boolean busy;
 private static long next;
 private static float lastLat=999,lastLon=999;
 private static int generation;
 static synchronized void clear(String state){
  if(!state.equals(status)||traffic.length>0){generation++;traffic=Flight.NONE;lastLat=999;status=state;}
 }
 static synchronized void poll(SharedPreferences p,float lat,float lon,long now){
  if(Math.abs(lastLat-lat)>.001||Math.abs(lastLon-lon)>.001){
   generation++;lastLat=lat;lastLon=lon;traffic=Flight.NONE;status="SYNC";
  }
  if(busy||now<next)return;
  long day=now/86400000L;
  int count=day==p.getLong("airDay",-1)?p.getInt("airCount",0):0;
  long wait=p.getLong("airWait",0);
  if(now<wait&&wait-now<=86400000L){status="LIMIT";return;}
  if(count>=480){status="LIMIT";next=(day+1)*86400000L;return;}
  p.edit().putLong("airDay",day).putInt("airCount",count+1).apply();
  int version=generation;
  busy=true;
  next=now+45000;
  Feeds.pool.execute(()->{
   HttpURLConnection h=null;
   try{
    // 60 NM includes the 100 km circle even after rounding its centre.
    String url=String.format(Locale.US,"https://api.adsb.lol/v2/lat/%.1f/lon/%.1f/dist/60",lat,lon);
    h=(HttpURLConnection)new URL(url).openConnection();
    h.setConnectTimeout(7000);h.setReadTimeout(10000);
    h.setRequestProperty("User-Agent","Orbita83/2.1 (personal Android wallpaper)");
    if(h.getResponseCode()==429){
     long retry=900;
     try{retry=Long.parseLong(h.getHeaderField("Retry-After"));}catch(Exception ignore){}
     synchronized(AirLink.class){
      next=System.currentTimeMillis()+1000L*Math.max(60,Math.min(86400,retry));
      p.edit().putLong("airWait",next).apply();status="LIMIT";traffic=Flight.NONE;
     }
     return;
    }
    String raw;
    try(InputStream in=h.getInputStream()){raw=new String(Feeds.bytes(in,3000000),"UTF-8");}
    Flight[] flights=Flight.decode(raw,lat,lon,System.currentTimeMillis());
    synchronized(AirLink.class){
     if(generation==version&&p.getBoolean("air",true)){
      traffic=flights;status=flights.length>0?"ADS-B":"NO ECHO";
     }
    }
   }catch(Exception e){
    synchronized(AirLink.class){if(generation==version){status="NO DATA";traffic=Flight.NONE;}}
   }finally{
    if(h!=null)h.disconnect();
    synchronized(AirLink.class){busy=false;}
   }
  });
 }
}
