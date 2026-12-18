package it.orbita.terminal;
import android.app.KeyguardManager;
import android.content.*;
import android.hardware.*;
import android.os.*;
import java.time.ZoneId;

final class Steps implements SensorEventListener {
 static final String HEALTH="android.permission.health.READ_STEPS",ACTIVITY="android.permission.ACTIVITY_RECOGNITION";
 static final Steps live=new Steps();
 static boolean health(Context c){
  try{return Build.VERSION.SDK_INT>=34&&StepHealth.available(c);}catch(RuntimeException|LinkageError e){return false;}
 }
 static boolean allowed(Context c,int mode){
  if(mode==1)return health(c)&&c.checkSelfPermission(HEALTH)==0;
  return mode==2&&(Build.VERSION.SDK_INT<29||c.checkSelfPermission(ACTIVITY)==0);
 }
 static int mode(Context c){return Fix.prefs(c).getInt("stepMode",0);}
 static boolean visible(Context c){return !Fix.clients.isEmpty()&&!c.getSystemService(KeyguardManager.class).isKeyguardLocked();}
 final StepDay day=new StepDay();
 String line="STEPS / CFG";
 int active,version;
 long next,session;
 SensorManager sm;
 SharedPreferences store;
 void pause(){
  if(sm!=null)sm.unregisterListener(this);
  sm=null;active=0;version++;next=0;line="STEPS / CFG";
 }
 void set(Context c,int mode){
  pause();
  Fix.prefs(c).edit().putInt("stepMode",mode).apply();
  if(mode!=2){c.getSharedPreferences("stepCounter",0).edit().clear().apply();day.advance(-1);}
  tick(c);
 }
 void save(){
  store.edit().putLong("day",day.midnight).putLong("count",day.total)
   .putLong("raw",day.last).putLong("boot",day.boot).apply();
 }
 void tick(Context ctx){
  Context c=ctx.getApplicationContext();
  int choice=mode(c);
  if(choice==0||!visible(c)||!allowed(c,choice)){
   if(active!=0)pause();
   line=choice==0?"STEPS / CFG":"STEPS / NO ACCESS";return;
  }
  long now=System.currentTimeMillis(),start=StepDay.start(now,ZoneId.systemDefault());
  boolean continuous=active==2&&sm!=null;
  if(active!=choice){
   pause();active=choice;
   if(choice==2){
    store=c.getSharedPreferences("stepCounter",0);
    day.midnight=store.getLong("day",0);day.total=store.getLong("count",0);
    day.last=store.getLong("raw",-1);day.boot=store.getLong("boot",-1);
    session=android.provider.Settings.Global.getInt(c.getContentResolver(),"boot_count",0);
    sm=c.getSystemService(SensorManager.class);
    Sensor sensor=sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
    boolean ok=false;
    try{if(sensor!=null)ok=sm.registerListener(this,sensor,SensorManager.SENSOR_DELAY_NORMAL);}catch(RuntimeException ignored){}
    if(!ok){sm=null;line="STEPS / NO SENSOR";return;}
   }else line="STEPS / SYNC";
  }
  if(day.advance(start,continuous)){
   version++;next=0;line="STEPS COUNTER  0";
   if(active==2)save();
  }
  if(choice==2){line=sm==null?"STEPS / NO SENSOR":"STEPS COUNTER  "+day.total;return;}
  if(SystemClock.elapsedRealtime()<next||now<=start)return;
  next=SystemClock.elapsedRealtime()+30000;
  int token=++version;
  try{
   StepHealth.read(c,start,now,n->{
    if(token!=version||!visible(c)||!allowed(c,1)||StepDay.start(System.currentTimeMillis(),ZoneId.systemDefault())!=start)return;
    line=n==null?"STEPS COUNTER  0 / NO DATA":n<0?"STEPS / UNAVAILABLE":"STEPS COUNTER  "+n;
   });
  }catch(RuntimeException|LinkageError e){line="STEPS / UNAVAILABLE";}
 }
 public void onAccuracyChanged(Sensor s,int value){}
 public void onSensorChanged(SensorEvent event){
  if(active!=2||sm==null)return;
  long now=System.currentTimeMillis(),start=StepDay.start(now,ZoneId.systemDefault());
  if(day.advance(start,true)){save();line="STEPS COUNTER  0";}
  long when=now-(SystemClock.elapsedRealtimeNanos()-event.timestamp)/1000000;
  long raw=(long)event.values[0];
  if(when<start){if(day.last<raw||day.boot!=session){day.last=raw;day.boot=session;save();}return;}
  if(raw==day.last&&session==day.boot)return;
  day.add(raw,session);save();line="STEPS COUNTER  "+day.total;
 }
}
