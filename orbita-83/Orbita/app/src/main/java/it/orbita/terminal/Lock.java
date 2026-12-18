package it.orbita.terminal;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
public class Lock extends Activity {
 Surface wall;
 boolean leaving;
 static Lock current;
 static void hide(){if(current!=null)current.exit();}
 void exit(){if(!isFinishing()){wall.live(false);finishAndRemoveTask();}}
 void unlock(){
  if(leaving)return;
  leaving=true;
  getSystemService(KeyguardManager.class).requestDismissKeyguard(this,new KeyguardManager.KeyguardDismissCallback(){
   public void onDismissSucceeded(){exit();}
   public void onDismissCancelled(){leaving=false;}
   public void onDismissError(){exit();}
  });
 }
 public void onCreate(Bundle b){
  super.onCreate(b);current=this;
  if(Build.VERSION.SDK_INT>=27)setShowWhenLocked(true);else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
  wall=new Surface(this);setContentView(Surface.safe(this,wall));Surface.bars(this);
  wall.setContentDescription(Lang.text("Scorri verso l’alto o tocca due volte per sbloccare"));
  GestureDetector g=new GestureDetector(this,new GestureDetector.SimpleOnGestureListener(){
   public boolean onDown(MotionEvent e){return true;}
   public boolean onDoubleTap(MotionEvent e){unlock();return true;}
   public boolean onScroll(MotionEvent a,MotionEvent b,float dx,float dy){if(a!=null&&a.getY()-b.getY()>60*getResources().getDisplayMetrics().density)unlock();return true;}
  });
  wall.setOnTouchListener((v,e)->{g.onTouchEvent(e);return true;});
 }
 protected void onResume(){
  super.onResume();
  if(!Wake.locked(this)){exit();return;}
  Surface.bars(this);wall.live(true);
 }
 protected void onPause(){wall.live(false);super.onPause();}
 protected void onDestroy(){if(current==this)current=null;super.onDestroy();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)Surface.bars(this);}
}
