package it.orbita.terminal;
import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.hardware.*;
import android.hardware.display.DisplayManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;
import java.util.*;

public final class FlipAgent extends Service implements DisplayManager.DisplayListener,SensorEventListener {
 static FlipAgent instance;
 static final Set<Home> screens=Collections.newSetFromMap(new WeakHashMap<Home,Boolean>());
 static Home visible;
 static boolean config;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("orbita",0);}
 static boolean enabled(Context c){return prefs(c).getBoolean("autoFlex",false);}
 static boolean access(Context c){
  AppOpsManager a=c.getSystemService(AppOpsManager.class);
  return a.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;
 }
 static void set(Context c,boolean on){
  prefs(c).edit().putBoolean("autoFlex",on).apply();
  Intent i=new Intent(c,FlipAgent.class);
  if(!on){c.stopService(i);return;}
  try{c.startForegroundService(i);}catch(RuntimeException e){
   prefs(c).edit().putBoolean("autoFlex",false).apply();
   Toast.makeText(c,Lang.text("Riattiva Flex automatico dalle impostazioni di Orbita"),Toast.LENGTH_LONG).show();
  }
 }
 static void notifyChange(){if(instance!=null)instance.signal();}
 static void resume(Home h){
  if(!h.flip)return;
  if(!Home.compact(h)){
   if(h instanceof Cover&&h.getIntent().getBooleanExtra("realFlex",false)&&enabled(h))h.finish();
   return;
  }
  if(h instanceof Cover)h.getIntent().putExtra("realFlex",true);
  screens.add(h);visible=h;
  int id=h.getWindowManager().getDefaultDisplay().getDisplayId();
  if(id!=Display.DEFAULT_DISPLAY&&prefs(h).getInt("flexId",-1)!=id)prefs(h).edit().putInt("flexId",id).apply();
  if(instance!=null&&h instanceof Cover)instance.log("Flex visibile · display "+id);
  notifyChange();
 }
 static void pause(Home h){if(visible==h){visible=null;notifyChange();}}
 static void endScreens(){
  FlexReturn.clear();
  for(Home a:new ArrayList<>(screens))if(a instanceof Cover&&!a.isFinishing())a.finish();
  screens.clear();visible=null;
 }
 static String status(Context c){
  String state=instance==null?Lang.text("Servizio fermo"):instance.state;
  return state+Lang.text("\nCerniera ")+(instance==null||instance.angle<0?Lang.text("n/d"):Math.round(instance.angle)+"°")+"   ·   "+(access(c)?Lang.text("Accesso utilizzo OK"):Lang.text("Accesso utilizzo assente"))+Lang.text("\nUltimo evento   ")+Lang.status(prefs(c).getString("flexLog","—"));
 }
 final Handler h=new Handler(Looper.getMainLooper());
 final FlipLogic logic=new FlipLogic();
 DisplayManager dm;SensorManager sm;
 float angle=-1;
 int lastId=-1;
 long since,stamp,missing;
 boolean registered,paused;
 String state=Lang.text("In ascolto");
 final Runnable tick=this::evaluate;
 final BroadcastReceiver receiver=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){
   if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){logic.ready=false;FlexReturn.clear();}
   signal();
  }
 };
 void signal(){h.removeCallbacks(tick);h.postDelayed(tick,180);}
 void log(String s){prefs(this).edit().putString("flexLog",android.text.format.DateFormat.format("HH:mm:ss",System.currentTimeMillis())+"  "+s).apply();}
 private boolean notificationItalian;
 private Notification serviceNotification(){
  notificationItalian=Lang.italian;
  NotificationManager m=getSystemService(NotificationManager.class);
  m.createNotificationChannel(new NotificationChannel("flex53",Lang.text("Flex automatico"),NotificationManager.IMPORTANCE_LOW));
  PendingIntent stop=PendingIntent.getService(this,530,new Intent(this,FlipAgent.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  PendingIntent settings=PendingIntent.getActivity(this,531,new Intent(this,Main.class).putExtra("config",true).putExtra("showFlex",true),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  return new Notification.Builder(this,"flex53").setSmallIcon(R.drawable.icon).setContentTitle(Lang.text("Orbita · Flex automatico")).setContentText(Lang.text("Gestione schermo esterno")).setContentIntent(settings).addAction(new Notification.Action.Builder(R.drawable.icon,Lang.text("Disattiva"),stop).build()).setOngoing(true).build();
 }
 public void onConfigurationChanged(android.content.res.Configuration config){
  super.onConfigurationChanged(config);
  if(notificationItalian!=Lang.italian){
   state=Lang.text("In ascolto");signal();
   Notification updated=serviceNotification();
   try{getSystemService(NotificationManager.class).notify(530,updated);}catch(SecurityException ignored){}
  }
 }
 public void onCreate(){
  super.onCreate();instance=this;
  startForeground(530,serviceNotification());
  dm=getSystemService(DisplayManager.class);dm.registerDisplayListener(this,h);
  sm=getSystemService(SensorManager.class);
  if(Build.VERSION.SDK_INT>=30){
   Sensor hinge=sm.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE);
   if(hinge!=null)try{sm.registerListener(this,hinge,SensorManager.SENSOR_DELAY_NORMAL);}catch(RuntimeException ignored){}
  }
  IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_USER_PRESENT);
  if(Build.VERSION.SDK_INT>=33)registerReceiver(receiver,f,RECEIVER_NOT_EXPORTED);else registerReceiver(receiver,f);
  registered=true;since=System.currentTimeMillis();signal();
 }
 public int onStartCommand(Intent i,int flags,int id){
  if(i!=null&&"STOP".equals(i.getAction()))prefs(this).edit().putBoolean("autoFlex",false).apply();
  if(!enabled(this)){stopSelf();return START_NOT_STICKY;}
  signal();return START_STICKY;
 }
 public void onDestroy(){
  instance=null;h.removeCallbacksAndMessages(null);
  if(registered)unregisterReceiver(receiver);
  if(dm!=null)dm.unregisterDisplayListener(this);
  if(sm!=null)sm.unregisterListener(this);
  super.onDestroy();
 }
 public IBinder onBind(Intent i){return null;}
 public void onDisplayAdded(int id){signal();}
 public void onDisplayChanged(int id){signal();}
 public void onDisplayRemoved(int id){signal();}
 public void onSensorChanged(SensorEvent e){
  float prev=angle;angle=e.values[0];
  if(prev<0||(prev<=5)!=(angle<=5)||(prev>=12)!=(angle>=12))signal();
 }
 public void onAccuracyChanged(Sensor s,int v){}
 static boolean small(Display d){
  if(d==null||!d.isValid())return false;
  android.util.DisplayMetrics m=new android.util.DisplayMetrics();d.getRealMetrics(m);
  return FlipLogic.size(m.widthPixels,m.heightPixels,m.density);
 }
 boolean homeEvent(){
  long now=System.currentTimeMillis();
  long begin=Math.max(now-2500,since-240);since=now;
  if(!access(this)||begin>=now)return false;
  try{
   UsageStatsManager us=getSystemService(UsageStatsManager.class);
   UsageEvents events=Build.VERSION.SDK_INT>=35?us.queryEvents(new UsageEventsQuery.Builder(begin,now).setEventTypes(UsageEvents.Event.ACTIVITY_RESUMED).build()):us.queryEvents(begin,now);
   UsageEvents.Event ev=new UsageEvents.Event();
   boolean home=false;
   while(events!=null&&events.hasNextEvent()){
    events.getNextEvent(ev);
    if(ev.getEventType()!=UsageEvents.Event.ACTIVITY_RESUMED||ev.getTimeStamp()<=stamp)continue;
    stamp=ev.getTimeStamp();
    home=FlipLogic.launcher(ev.getPackageName(),ev.getClassName());
   }
   return home;
  }catch(RuntimeException e){return false;}
 }
 void evaluate(){
  h.removeCallbacks(tick);
  if(!enabled(this)){stopSelf();return;}
  long now=SystemClock.elapsedRealtime();
  Display inner=dm.getDisplay(Display.DEFAULT_DISPLAY),cover=null;
  boolean internalOn=inner!=null&&inner.getState()==Display.STATE_ON&&!small(inner);
  for(Display d:dm.getDisplays()){
   if(d.getState()!=Display.STATE_ON||!small(d))continue;
   int id=d.getDisplayId();
   if(id==0||id==1||id==prefs(this).getInt("flexId",-1)||d.getName().toLowerCase(Locale.ROOT).contains("cover")){cover=d;if(id!=0)break;}
  }
  boolean awake=getSystemService(PowerManager.class).isInteractive();
  boolean locked=getSystemService(KeyguardManager.class).isKeyguardLocked();
  boolean open=angle>=12||(internalOn&&cover==null&&awake&&angle<0);
  if(open&&angle<12){
   if(missing==0)missing=now;
   if(now-missing<650){h.postDelayed(tick,350);return;}
  }else missing=0;
  if(open){
   if(logic.step(now,true,false,visible!=null||!screens.isEmpty(),false)==FlipLogic.EXIT){
    endScreens();log("Telefono aperto · Flex chiusa");
   }
   state=Lang.text("Display interno");lastId=-1;return;
  }
  if(cover==null||!awake||locked||angle>5){
   logic.step(now,false,false,false,false);
   state=locked?Lang.text("Blocco attivo"):cover==null?Lang.text("Display esterno spento o non esposto"):Lang.text("In attesa di chiusura");
   if(awake&&cover!=null)h.postDelayed(tick,1000);
   return;
  }
  int id=cover.getDisplayId();
  if(id!=lastId){lastId=id;logic.ready=false;}
  state=Lang.text("Display esterno ")+id+Lang.text(" · sbloccato");
  boolean front=visible!=null||config;
  boolean home=false;
  if(front){since=stamp=System.currentTimeMillis();paused=false;}
  else if(logic.ready){
   if(!paused){paused=true;since=System.currentTimeMillis()-900;}
   home=homeEvent();
  }
  if(logic.step(now,false,true,front,home)==FlipLogic.SHOW){
   since=stamp=System.currentTimeMillis();show(id,home);
  }
  if(!front&&access(this))h.postDelayed(tick,600);
 }
 void show(int id,boolean home){
  if(!Settings.canDrawOverlays(this)){state=Lang.text("Autorizza sopra altre app");return;}
  if(getSystemService(KeyguardManager.class).isKeyguardLocked()||!getSystemService(PowerManager.class).isInteractive())return;
  Intent i=new Intent(this,Cover.class).putExtra("realFlex",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_REORDER_TO_FRONT|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_NO_ANIMATION);
  try{
   startActivity(i,ActivityOptions.makeBasic().setLaunchDisplayId(id).toBundle());
   log((home?"Home rilevata":"Risveglio")+" · richiesta su "+id);
  }catch(RuntimeException e){log("Avvio negato su "+id);}
 }
}
