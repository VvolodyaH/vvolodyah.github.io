package it.orbita.terminal;
import android.app.job.*;
import android.content.*;
import android.location.*;
import android.os.*;
import static android.Manifest.permission.*;
import java.util.*;

public class Fix extends JobService {
 static final int ID=8302;
 static final long HOUR=PositionPolicy.HOUR;
 static Request pending;
 static Runnable finish;
 static final Handler ui=new Handler(Looper.getMainLooper());
 static final Handler timer=new Handler(Looper.getMainLooper());
 static final Set<Context> clients=Collections.newSetFromMap(new WeakHashMap<Context,Boolean>());
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("orbita",0);}
 static boolean fine(Context c){return c.checkSelfPermission(ACCESS_FINE_LOCATION)==0;}
 static boolean allowed(Context c){return fine(c)||c.checkSelfPermission(ACCESS_COARSE_LOCATION)==0;}
 static boolean background(Context c){return allowed(c)&&(Build.VERSION.SDK_INT<29||c.checkSelfPermission(ACCESS_BACKGROUND_LOCATION)==0);}
 static boolean valid(SharedPreferences p){
  long age=System.currentTimeMillis()-p.getLong("fix",0);
  return p.getBoolean("gps",false)&&PositionPolicy.accurate(p.getString("provider","NET"),p.getInt("accuracy",0))&&age>=0&&age<6*HOUR&&p.contains("lat")&&p.contains("lon");
 }
 static String key(SharedPreferences p){
  if(!valid(p))return p.getString("city","Nepi");
  return "@"+Math.round(p.getFloat("lat",0)*100)/100d+","+Math.round(p.getFloat("lon",0)*100)/100d;
 }
 static void schedule(Context c){
  JobScheduler js=c.getSystemService(JobScheduler.class);
  if(!prefs(c).getBoolean("gps",false)||!background(c)){js.cancel(ID);return;}
  if(js.getPendingJob(ID)==null)js.schedule(new JobInfo.Builder(ID,new ComponentName(c,Fix.class)).setPeriodic(HOUR).setPersisted(true).build());
 }
 static long delay(SharedPreferences p){
  if(p.getLong("success55",0)>0&&!valid(p))return 0;
  return PositionPolicy.delay(System.currentTimeMillis(),p.getLong("success55",0),p.getLong("try55",0));
 }
 static void plan(Context ctx){
  timer.removeCallbacksAndMessages(null);
  Context c=ctx.getApplicationContext();
  if(clients.isEmpty()||!prefs(c).getBoolean("gps",false)||!allowed(c)||pending!=null)return;
  timer.postDelayed(()->{if(!clients.isEmpty())check(c,null);},Math.max(1000,delay(prefs(c))));
 }
 static void foreground(Context owner,boolean active){
  Context c=owner.getApplicationContext();
  if(active){
   clients.add(owner);
   if(prefs(c).getBoolean("gps",false)){schedule(c);check(c,null);}
  }else{
   clients.remove(owner);
   if(clients.isEmpty()){
    Steps.live.pause();
    timer.removeCallbacksAndMessages(null);
    timer.postDelayed(()->{
     if(clients.isEmpty()&&!background(c)&&pending!=null){
      if(pending.ready())pending.complete();
      else{prefs(c).edit().remove("try55").putString("posState","Ricerca sospesa").apply();stop(c);}
     }
    },1200);
   }
  }
 }
 static void stop(Context c){
  Request old=pending;pending=null;
  ui.removeCallbacksAndMessages(null);
  if(old!=null)old.unwatch();
  if(old!=null)try{old.lm.removeUpdates(old);}catch(RuntimeException ignored){}
  Runnable r=finish;finish=null;if(r!=null)r.run();
  plan(c);
 }
 static void disable(Context c){
  prefs(c).edit().putBoolean("gps",false).remove("lat").remove("lon").remove("fix").remove("attempt").remove("place").remove("time")
   .remove("gpsUsed").remove("gpsSeen").remove("try55").remove("success55").remove("posState").remove("accuracy").remove("provider").remove("town55").remove("townKey55").apply();
  stop(c);schedule(c);Weather.next=0;
 }
 static void town(Context ctx){
  Context c=ctx.getApplicationContext();SharedPreferences p=prefs(c);
  if(!valid(p)||!p.getBoolean("townOpt",false)||!Geocoder.isPresent())return;
  String k=key(p);if(k.equals(p.getString("townKey55","")))return;
  new Thread(()->{
   try{
    String[] xy=k.substring(1).split(",");
    List<Address> list=new Geocoder(c,Lang.locale()).getFromLocation(Double.parseDouble(xy[0]),Double.parseDouble(xy[1]),1);
    if(list==null||list.isEmpty())return;
    String name=list.get(0).getLocality();
    if(name!=null&&!name.trim().isEmpty())ui.post(()->{if(p.getBoolean("townOpt",false)&&valid(p)&&key(p).equals(k))p.edit().putString("town55",name.trim()).putString("townKey55",k).apply();});
   }catch(Exception ignored){}
  },"OrbitaLocality").start();
 }
 static class Request implements LocationListener {
  final Context c;final SharedPreferences p;final LocationManager lm;
  long gpsAt;int used,seen;
  final GnssStatus.Callback satellites=new GnssStatus.Callback(){
   public void onSatelliteStatusChanged(GnssStatus status){
    if(pending!=Request.this)return;
    Set<Integer> all=new HashSet<>(),inFix=new HashSet<>();
    for(int i=0;i<status.getSatelliteCount();i++){
     if(status.getConstellationType(i)!=GnssStatus.CONSTELLATION_GPS||status.getCn0DbHz(i)<=0)continue;
     int id=status.getSvid(i);all.add(id);
     if(status.usedInFix(i))inFix.add(id);
    }
    gpsAt=SystemClock.elapsedRealtime();seen=all.size();used=inFix.size();
   }
  };
  void watch(){if(fine(c))try{lm.registerGnssStatusCallback(satellites,ui);}catch(RuntimeException ignored){}}
  void unwatch(){try{lm.unregisterGnssStatusCallback(satellites);}catch(RuntimeException ignored){}}
  final long began=SystemClock.elapsedRealtime();
  Location best;
  String rejected="";
  Request(Context a){c=a;p=prefs(c);lm=c.getSystemService(LocationManager.class);}
  long age(Location l){return (SystemClock.elapsedRealtimeNanos()-l.getElapsedRealtimeNanos())/1000000;}
  String source(Location l){return PositionPolicy.source(l.getProvider());}
  boolean ready(){
   return best!=null&&PositionPolicy.early(source(best),best.getAccuracy(),age(best),SystemClock.elapsedRealtime()-began);
  }
  void consider(Location l){
   if(l==null)return;
   String src=source(l);
   long ms=age(l);
   if(!PositionPolicy.accurate(src,l.getAccuracy())){
    rejected=src+" ±"+Math.round(l.getAccuracy())+" m · precisione insufficiente";return;
   }
   if(!PositionPolicy.usable(ms,l.getAccuracy(),l.getLatitude(),l.getLongitude()))return;
   double distance=0;
   if(valid(p)){
    float[] result=new float[1];
    Location.distanceBetween(p.getFloat("lat",0),p.getFloat("lon",0),l.getLatitude(),l.getLongitude(),result);
    distance=result[0];
   }
   long offset=l.getElapsedRealtimeNanos()/1000000-began;
   if(!PositionPolicy.accept(src,l.getAccuracy(),ms,offset,distance)){
    rejected=src+(offset< -2000?" · lettura precedente":" · spostamento da confermare");return;
   }
   if(best==null||PositionPolicy.score(src,l.getAccuracy(),ms)<PositionPolicy.score(source(best),best.getAccuracy(),age(best)))
    best=new Location(l);
  }
  void complete(){
   if(pending!=this)return;
   if(!allowed(c)||!p.getBoolean("gps",false)){disable(c);return;}
   if(best==null||age(best)>PositionPolicy.RECENT){
    p.edit().putString("posState",(rejected.isEmpty()?"Nessun nuovo segnale valido":rejected)+
     (valid(p)?"\nUltima posizione mantenuta":"\nUso la città di riserva")+" · riprovo fra 5 min").apply();
   }else{
    long now=System.currentTimeMillis();
    boolean recent=Telemetry.fresh(best.getElapsedRealtimeNanos()/1000000,gpsAt);
    p.edit().putInt("gpsUsed",recent?used:-1).putInt("gpsSeen",recent?seen:-1).putFloat("lat",Math.round(best.getLatitude()*10000)/10000f).putFloat("lon",Math.round(best.getLongitude()*10000)/10000f)
     .putLong("fix",now-Math.max(0,age(best))).putLong("success55",now).putLong("try55",now)
     .putInt("accuracy",Math.max(1,Math.round(best.getAccuracy()))).putString("provider",PositionPolicy.source(best.getProvider()))
     .putString("posState","Posizione acquisita").apply();
    Weather.next=0;Weather.update(p);
   }
   stop(c);town(c);
  }
  public void onLocationChanged(Location l){
   if(pending!=this)return;
   consider(l);
   if(ready())complete();
  }
  public void onProviderDisabled(String name){}
  public void onProviderEnabled(String name){}
  public void onStatusChanged(String s,int n,Bundle b){}
 }
 static boolean check(Context context,Runnable callback){return check(context,callback,false);}
 static boolean check(Context context,Runnable callback,boolean force){
  Context c=context.getApplicationContext();SharedPreferences p=prefs(c);
  if(!allowed(c)||!p.getBoolean("gps",false))return false;
  if(pending!=null){
   if(!force)return false;
   stop(c);
  }
  if(!force&&delay(p)>0){plan(c);return false;}
  Request q=new Request(c);
  boolean registered=false,available=false;
  pending=q;q.watch();
  timer.removeCallbacksAndMessages(null);
  for(String name:new String[]{"gps","network","fused"}){
   if(name.equals("gps")&&!fine(c))continue;
   try{if(!q.lm.isProviderEnabled(name))continue;}catch(RuntimeException e){continue;}
   available=true;
   try{q.lm.requestLocationUpdates(name,1000,0,q,Looper.getMainLooper());registered=true;}catch(RuntimeException ignored){}
  }
  p.edit().putLong("try55",System.currentTimeMillis()).remove("success55").putString("posState",!available?"Posizione di sistema disattivata o non disponibile":!registered&&q.best==null?"Richiesta non disponibile":"Ricerca in corso…").apply();
  if(!registered&&q.best==null){stop(c);return false;}
  finish=callback;
  ui.postDelayed(()->{if(pending==q&&q.ready())q.complete();},5000);
  ui.postDelayed(q::complete,30000);
  return true;
 }
 public boolean onStartJob(JobParameters args){
  if(!background(this)||!prefs(this).getBoolean("gps",false)){schedule(this);return false;}
  return check(this,()->jobFinished(args,false));
 }
 public boolean onStopJob(JobParameters args){if(finish!=null){finish=null;stop(this);}return false;}
}
