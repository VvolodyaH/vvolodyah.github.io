package it.orbita.terminal;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.hardware.display.DisplayManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
/** Optional, user-operated shortcut on the display where Flex launched an app. */
final class FlexReturn implements DisplayManager.DisplayListener {
 static FlexReturn current;
 final Context app,window;
 final Display display;
 final DisplayManager manager;
 final WindowManager wm;
 final Handler h=new Handler(Looper.getMainLooper());
 final TextView tab;
 final WindowManager.LayoutParams lp;
 final int size;
 static void clear(){
  FlexReturn r=current;if(r==null)return;current=null;
  r.h.removeCallbacksAndMessages(null);r.manager.unregisterDisplayListener(r);
  try{r.wm.removeViewImmediate(r.tab);}catch(RuntimeException ignored){}
 }
 static void attach(Home a,Display d){
  if(!a.prefs.getBoolean("flexReturn",false)||!Settings.canDrawOverlays(a)||!Home.compact(a))return;
  clear();
  try{
   FlexReturn r=new FlexReturn(a.getApplicationContext(),d);
   if(!r.valid())return;
   current=r;r.wm.addView(r.tab,r.lp);
   r.manager.registerDisplayListener(r,r.h);r.check();
  }catch(RuntimeException err){
   clear();Toast.makeText(a,Lang.text("Pulsante 83 non disponibile su questo display"),0).show();
  }
 }
 FlexReturn(Context c,Display d){
  app=c;display=d;manager=c.getSystemService(DisplayManager.class);
  Context visual=c.createDisplayContext(d);
  int type=WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
  window=Build.VERSION.SDK_INT>=30?visual.createWindowContext(type,null):visual;
  wm=window.getSystemService(WindowManager.class);
  size=Math.round(40*window.getResources().getDisplayMetrics().density);
  lp=new WindowManager.LayoutParams(size,size,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
  lp.gravity=Gravity.TOP|Gravity.LEFT;lp.x=0;lp.y=size*2;
  tab=new TextView(window);tab.setGravity(Gravity.CENTER);tab.setText("83");tab.setTextSize(15);
  tab.setTypeface(Typeface.MONOSPACE,1);tab.setTextColor(0xff91ffca);tab.setContentDescription(Lang.text("Torna a Orbita Flex"));
  GradientDrawable shape=new GradientDrawable();shape.setColor(0xee03231c);shape.setCornerRadius(size/3f);shape.setStroke(2,0xff75ffc1);tab.setBackground(shape);
  tab.setOnLongClickListener(v->{clear();return true;});
  tab.setOnClickListener(v->{
   if(!valid()){clear();return;}
   Intent i=new Intent(app,Cover.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_REORDER_TO_FRONT|Intent.FLAG_ACTIVITY_SINGLE_TOP);
   try{ActivityOptions o=ActivityOptions.makeBasic().setLaunchDisplayId(display.getDisplayId());app.startActivity(i,o.toBundle());}
   catch(RuntimeException e){Toast.makeText(app,Lang.text("One UI ha bloccato il ritorno"),0).show();}
  });
  tab.setOnTouchListener(new View.OnTouchListener(){
   float x,y;int sx,sy;boolean drag;
   public boolean onTouch(View v,MotionEvent e){
    if(e.getActionMasked()==0){x=e.getRawX();y=e.getRawY();sx=lp.x;sy=lp.y;drag=false;}
    if(e.getActionMasked()==2){
     int dx=(int)(e.getRawX()-x),dy=(int)(e.getRawY()-y);
     if(!drag&&Math.hypot(dx,dy)>size/5f){drag=true;v.cancelLongPress();v.setPressed(false);}
     if(drag&&current==FlexReturn.this){
      Point bounds=new Point();display.getSize(bounds);
      lp.x=Math.max(0,Math.min(bounds.x-size,sx+dx));lp.y=Math.max(0,Math.min(bounds.y-size,sy+dy));
      try{wm.updateViewLayout(tab,lp);}catch(RuntimeException gone){clear();}
     }
    }
    return drag;
   }
  });
 }
 boolean valid(){
  if(!display.isValid()||display.getState()!=Display.STATE_ON||!Settings.canDrawOverlays(app)||app.getSystemService(KeyguardManager.class).isKeyguardLocked())return false;
  android.util.DisplayMetrics m=new android.util.DisplayMetrics();display.getRealMetrics(m);
  int w=Math.max(m.widthPixels,m.heightPixels);
  return w/m.density<530&&w<1.46f*Math.min(m.widthPixels,m.heightPixels);
 }
 void check(){if(current!=this)return;if(!valid()){clear();return;}h.postDelayed(this::check,1500);}
 public void onDisplayAdded(int id){}
 public void onDisplayChanged(int id){if(current==this&&!valid())clear();}
 public void onDisplayRemoved(int id){if(current==this&&id==display.getDisplayId())clear();}
}
