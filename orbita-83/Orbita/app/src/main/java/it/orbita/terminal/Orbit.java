package it.orbita.terminal;
import android.service.wallpaper.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.hardware.*;
import android.graphics.*;
import java.util.*;
import java.net.*;
import org.json.*;

public class Orbit extends WallpaperService {
 public Engine onCreateEngine(){return new Live();}
 class Live extends Engine implements Runnable {
  Handler h=new Handler(Looper.getMainLooper());
  Panel panel=new Panel(Orbit.this);
  boolean visible,ready;
  public void onCreate(SurfaceHolder s){super.onCreate(s);setTouchEventsEnabled(true);setOffsetNotificationsEnabled(false);}
  float downX,downY;
  public void onTouchEvent(MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();}
   if(e.getAction()==MotionEvent.ACTION_UP&&e.getEventTime()-e.getDownTime()<450&&Math.hypot(e.getX()-downX,e.getY()-downY)<ViewConfiguration.get(Orbit.this).getScaledTouchSlop())panel.tap();
  }
  public void onVisibilityChanged(boolean v){visible=v;panel.listen(v);if(v&&Fix.background(Orbit.this)){Fix.schedule(Orbit.this);Fix.check(Orbit.this,null);}run();}
  public void onSurfaceChanged(SurfaceHolder s,int f,int w,int ht){super.onSurfaceChanged(s,f,w,ht);ready=true;run();}
  public void onSurfaceDestroyed(SurfaceHolder s){ready=false;h.removeCallbacks(this);super.onSurfaceDestroyed(s);}
  public void onDestroy(){h.removeCallbacks(this);panel.listen(false);super.onDestroy();}
  public void run(){
   h.removeCallbacks(this);if(!ready||!visible)return;
   SurfaceHolder holder=getSurfaceHolder();
   Canvas c=null;
   try{c=holder.lockHardwareCanvas();}catch(Exception ignored){try{c=holder.lockCanvas();}catch(Exception skip){}}
   if(c!=null)try{
    android.util.DisplayMetrics m=new android.util.DisplayMetrics();
    ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);
    int w=Math.min(c.getWidth(),m.widthPixels), ht=Math.min(c.getHeight(),m.heightPixels);
    if((c.getWidth()>c.getHeight())!=(m.widthPixels>m.heightPixels)&&c.getWidth()<=m.widthPixels){w=c.getWidth();ht=c.getHeight();}
    c.drawColor(0xff020908);c.translate((c.getWidth()-w)/2f,(c.getHeight()-ht)/2f);
    panel.draw(c,w,ht);
   }finally{holder.unlockCanvasAndPost(c);}
   h.postDelayed(this,panel.p.getBoolean("eco",false)||panel.power.isPowerSaveMode()?125:42);
  }
 }
}
class Weather {
 static volatile long next;
 static boolean busy;
 static String target="";
 static JSONObject read(String url)throws Exception{
  HttpURLConnection h=(HttpURLConnection)new URL(url).openConnection();
  h.setConnectTimeout(8000);h.setReadTimeout(10000);
  try(Scanner s=new Scanner(h.getInputStream(),"UTF-8")){return new JSONObject(s.useDelimiter("\\A").next());}finally{h.disconnect();}
 }
 static synchronized void update(SharedPreferences p){
  String city=Fix.key(p);if(!target.equals(city)){target=city;next=0;}
  if(busy||System.currentTimeMillis()<next||!p.getBoolean("web",true))return;
  long saved=p.getLong("time",0);
  if(city.equalsIgnoreCase(p.getString("place",""))&&saved<=System.currentTimeMillis()&&System.currentTimeMillis()-saved<1800000){next=saved+1800000;return;}

  busy=true;
  new Thread(()->{
   long delay=300000;
   try{
    double lat=42.242,lon=12.346;
    if(city.startsWith("@")){String[] ll=city.substring(1).split(",");lat=Double.parseDouble(ll[0]);lon=Double.parseDouble(ll[1]);}
    else if(!city.equalsIgnoreCase("Nepi")){
     JSONObject r=read("https://geocoding-api.open-meteo.com/v1/search?count=1&language="+(Lang.italian?"it":"en")+"&name="+URLEncoder.encode(city,"UTF-8")).getJSONArray("results").getJSONObject(0);
     lat=r.getDouble("latitude");lon=r.getDouble("longitude");
    }
    JSONObject r=read("https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon+"&current=temperature_2m,weather_code,wind_speed_10m,relative_humidity_2m").getJSONObject("current");
    int n=r.getInt("weather_code");
    String sky=n==0?"SERENO":n<3?"POCO NUV.":n==3?"COPERTO":n<50?"NEBBIA":n<60?"PIOVIGGINE":n<70?"PIOGGIA":n<80?"NEVE":n<83?"ROVESCI":n<90?"NEVE":"TEMPORALE";
    if(!city.equals(Fix.key(p))||!p.getBoolean("web",true))return;
    p.edit().putString("wxKey",city.startsWith("@")?"":city).putFloat("wxLat",city.startsWith("@")?42.24f:(float)lat).putFloat("wxLon",city.startsWith("@")?12.35f:(float)lon).putString("place",city).putString("temp",Math.round(r.getDouble("temperature_2m"))+"°C").putString("sky",sky).putString("wind",Math.round(r.getDouble("wind_speed_10m"))+" KM/H").putInt("hum",r.getInt("relative_humidity_2m")).putLong("time",System.currentTimeMillis()).apply();
    delay=1800000;
   }catch(Exception ignored){}finally{
    synchronized(Weather.class){next=city.equals(Fix.key(p))?System.currentTimeMillis()+delay:0;busy=false;}
   }
  }).start();
 }
}
