package it.orbita.terminal;

// Pure transition logic. Opening is different from a dark or locked cover.
final class FlipLogic {
 static final int NONE=0, SHOW=1, EXIT=2;
 boolean ready,session,opening;
 long last=-10000;
 int step(long now,boolean opened,boolean active,boolean visible,boolean home){
  if(opened){
   boolean exit=session||visible;
   ready=session=false;
   opening=true;
   return exit?EXIT:NONE;
  }
  opening=false;
  if(!active){ready=false;return NONE;}
  boolean wake=!ready;
  ready=true;
  if(visible){session=true;return NONE;}
  if(wake||(session&&home&&now-last>950)){
   session=true;last=now;return SHOW;
  }
  return NONE;
 }
 static boolean size(int w,int h,float density){
  int large=Math.max(w,h),small=Math.min(w,h);
  return small>0&&large<=small*1.48f&&large/density<540;
 }
 static boolean launcher(String pkg,String name){
  if(pkg==null||name==null)return false;
  String n=name.toLowerCase(java.util.Locale.ROOT);
  if(n.contains("recents")||n.contains("settings")||n.contains("keyguard")||n.contains("aod"))return false;
  if(pkg.equals("com.android.systemui"))
   return n.contains("subhome")||n.contains("coverhome")||n.contains("subscreenhome")||n.contains("coverlauncher");
  if(pkg.equals("com.sec.android.app.launcher")||pkg.equals("com.android.launcher3")||pkg.equals("com.samsung.android.app.cocktailbarservice"))
   return n.contains("launcher")||n.contains("home");
  return false;
 }
}
