package it.orbita.terminal;
import android.app.*;
import android.widget.FrameLayout;
import android.content.*;
import android.graphics.*;
import android.view.*;
class Surface extends View {
 final Panel panel;
 boolean active;
 Surface(Activity a){super(a);panel=new Panel(a);setBackgroundColor(0xff020908);}
 void live(boolean on){if(active==on)return;active=on;panel.listen(on);if(on)invalidate();}
 protected void onDraw(Canvas c){
  if(!active||!panel.power.isInteractive())return;
  panel.draw(c,getWidth(),getHeight());
  postInvalidateDelayed(panel.p.getBoolean("eco",false)||panel.power.isPowerSaveMode()?125:42);
 }
 static void bars(Activity a){
  Window w=a.getWindow();
  w.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
  w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
  if(android.os.Build.VERSION.SDK_INT>=30){
   WindowInsetsController c=w.getInsetsController();
   if(c!=null){c.setSystemBarsAppearance(0,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);c.show(WindowInsets.Type.systemBars());}
  }
 }
 static int[] edges(WindowInsets i){
  if(android.os.Build.VERSION.SDK_INT>=30){
   android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
   return new int[]{a.left,a.top,a.right,a.bottom};
  }
  return new int[]{i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom()};
 }
 static FrameLayout safe(Activity a,View child){
  FrameLayout box=new FrameLayout(a);
  box.setBackgroundColor(0xff020908);
  box.setOnApplyWindowInsetsListener((v,i)->{int[] e=edges(i);v.setPadding(e[0],e[1],e[2],e[3]);return i;});
  box.addView(child);return box;
 }
}
