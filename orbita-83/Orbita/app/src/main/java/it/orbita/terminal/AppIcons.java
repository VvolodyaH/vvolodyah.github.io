package it.orbita.terminal;
import android.content.pm.LauncherActivityInfo;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import java.util.concurrent.*;

final class AppIcons {
 private static final Handler ui=new Handler(Looper.getMainLooper());
 static final int budget=(int)Math.min(24L<<20,Runtime.getRuntime().maxMemory()/10);
 private static final Executor executor=Executors.newSingleThreadExecutor(task->new Thread(()->{
  android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
  task.run();
 },"Orbita-Icons"));
 static final IconQueue<Bitmap> queue=new IconQueue<>(executor,ui::post,Bitmap::getAllocationByteCount,budget);
 static Bitmap get(String key,LauncherActivityInfo app,int pixels,IconQueue.Target<Bitmap> target){
  return queue.request(key,()->{
   Drawable icon=app.getIcon(0);
   if(icon==null)return null;
   icon=icon.mutate();
   Bitmap out=Bitmap.createBitmap(pixels,pixels,Bitmap.Config.ARGB_8888);
   icon.setBounds(0,0,pixels,pixels);icon.draw(new Canvas(out));
   out.prepareToDraw();
   return out;
  },target);
 }
}
