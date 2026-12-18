package it.orbita.terminal;
final class Telemetry {
 static int channel(int f){
  if(f==2484)return 14;
  if(f==5935)return 2;
  if(f>=58320&&f<=70200&&(f-56160)%2160==0)return (f-56160)/2160;
  if(f%5==2&&f>=2412&&f<=2472)return (f-2407)/5;
  if(f%5!=0)return -1;
  if(f>=5955&&f<=7115)return (f-5950)/5;
  if(f>=4910&&f<=4980)return (f-4000)/5;
  if(f>=5005&&f<=5895)return (f-5000)/5;
  return -1;
 }
 static float shift(float delta,float seconds){
  if(delta<=0)return 0;
  float duration=delta/22f;
  return Math.min(delta,Math.max(0,(seconds%(duration+3)-1.5f)*22f));
 }
 static boolean fresh(long fix,long status){
  return status>0&&Math.abs(fix-status)<=5000;
 }
}
