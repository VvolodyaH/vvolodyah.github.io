package it.orbita.terminal;
import static it.orbita.terminal.FlipLogic.*;
class FlipTest {
 public static void main(String[] args){
  FlipLogic s=new FlipLogic();
  assert size(720,748,2.1f);
  assert !size(1080,2640,2.8f);
  assert !size(2960,1848,2f);
  assert s.step(0,true,false,false,false)==NONE;
  assert s.step(1100,false,false,false,false)==NONE;
  assert s.step(1800,false,true,false,false)==SHOW;
  assert s.step(2000,false,true,true,true)==NONE;
  assert s.step(2600,false,true,false,false)==NONE;
  assert s.step(4800,false,true,false,false)==NONE;
  assert s.step(5300,false,true,false,true)==SHOW;
  assert s.step(5400,false,true,false,true)==NONE;
  assert s.step(6000,false,true,true,false)==NONE;
  assert s.step(7100,false,false,false,true)==NONE;
  assert s.step(8100,false,false,false,false)==NONE;
  assert s.step(10400,false,true,false,false)==SHOW;
  assert s.step(10800,true,false,true,false)==EXIT;
  assert s.step(10900,true,false,false,false)==NONE;
  assert launcher("com.android.systemui","com.android.systemui.subscreen.SubHomeActivity");
  assert launcher("com.sec.android.app.launcher","com.android.launcher3.Launcher");
  assert !launcher("com.android.systemui","KeyguardActivity");
  assert !launcher("com.android.systemui","NotificationShade");
  assert !launcher("com.sec.android.app.launcher","com.android.launcher3.RecentsActivity");
  assert !launcher("example.app","HomeActivity");
  System.out.println("22 assertions passed");
 }
}
