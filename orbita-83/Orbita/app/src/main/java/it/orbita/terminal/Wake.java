package it.orbita.terminal;
import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
public class Wake extends Service {
 static boolean enabled(Context c){return c.getSharedPreferences("orbita",0).getBoolean("cleanLock",false)&&Settings.canDrawOverlays(c);}
 static boolean locked(Context c){return enabled(c)&&c.getSystemService(PowerManager.class).isInteractive()&&c.getSystemService(KeyguardManager.class).isKeyguardLocked();}
 static void enable(Context c,boolean on){
  c.getSharedPreferences("orbita",0).edit().putBoolean("cleanLock",on).apply();
  Intent i=new Intent(c,Wake.class);
  if(on){try{c.startForegroundService(i);}catch(Exception ex){enable(c,false);}}
  else {Lock.hide();c.stopService(i);}
 }
 public static class Boot extends BroadcastReceiver{
  public void onReceive(Context c,Intent i){if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())){if(enabled(c))enable(c,true);if(FlipAgent.enabled(c))FlipAgent.set(c,true);}}
 }
 final Handler h=new Handler(Looper.getMainLooper());
 final BroadcastReceiver receiver=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){
   h.removeCallbacksAndMessages(null);
   if(!Intent.ACTION_SCREEN_ON.equals(i.getAction())){Lock.hide();return;}
   show();h.postDelayed(()->{if(Lock.current==null)show();},650);
  }
 };
 void show(){
  if(!enabled(this)){stopSelf();return;}
  if(locked(this)&&Lock.current==null)try{
   startActivity(new Intent(this,Lock.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS|Intent.FLAG_ACTIVITY_NO_ANIMATION));
  }catch(Exception ignored){}
 }
 private boolean notificationItalian;
 private Notification serviceNotification(){
  notificationItalian=Lang.italian;
  String id="wake";
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(id,Lang.text("Orbita al risveglio"),NotificationManager.IMPORTANCE_LOW));
  PendingIntent prefs=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
  return new Notification.Builder(this,id).setSmallIcon(R.drawable.icon).setContentTitle(Lang.text("Orbita 83 · Blocco attivo")).setContentText(Lang.text("Tocca per configurare o disattivare")).setContentIntent(prefs).setOngoing(true).build();
 }
 public void onConfigurationChanged(android.content.res.Configuration config){
  super.onConfigurationChanged(config);
  if(notificationItalian!=Lang.italian){
   Notification updated=serviceNotification();
   try{getSystemService(NotificationManager.class).notify(83,updated);}catch(SecurityException ignored){}
  }
 }
 public void onCreate(){
  super.onCreate();
  startForeground(83,serviceNotification());
  IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_USER_PRESENT);
  if(Build.VERSION.SDK_INT>=33)registerReceiver(receiver,f,RECEIVER_NOT_EXPORTED);else registerReceiver(receiver,f);
 }
 public int onStartCommand(Intent i,int flags,int id){if(!enabled(this))stopSelf();return START_STICKY;}
 public void onDestroy(){h.removeCallbacksAndMessages(null);unregisterReceiver(receiver);Lock.hide();super.onDestroy();}
 public IBinder onBind(Intent i){return null;}
}
