package it.orbita.terminal;
final class PositionPolicy {
 static final long HOUR=3600000, RETRY=300000, RECENT=120000;
 static long delay(long now,long fix,long attempt){
  long elapsed=now-attempt;
  if(attempt<=0||elapsed<0)return 0;
  return Math.max(0,((fix>0&&fix>=attempt)?HOUR:RETRY)-elapsed);
 }
 static boolean usable(long age,float accuracy,double lat,double lon){
  return age>=0&&age<=RECENT&&accuracy>0&&accuracy<=200&&Math.abs(lat)<=90&&Math.abs(lon)<=180;
 }
 static boolean accurate(String source,float accuracy){
  return accuracy>0&&accuracy<=("NET".equals(source)?100:200);
 }
 static boolean accept(String source,float accuracy,long age,long sinceRequest,double distance){
  if(!accurate(source,accuracy)||age<0||age>RECENT||sinceRequest< -2000)return false;
  if(distance>2000){
   if("NET".equals(source))return false;
   if("FUSED".equals(source)&&accuracy>50)return false;
  }
  return true;
 }
 static boolean early(String source,float accuracy,long age,long elapsed){
  return !"NET".equals(source)&&accuracy<=50&&age>=0&&age<15000&&
   ("GPS".equals(source)||elapsed>=5000);
 }
 static double score(String source,float accuracy,long age){
  return accuracy+age*.002+("NET".equals(source)?200:"FUSED".equals(source)?15:0);
 }
 static boolean better(float accuracy,long age,float oldAccuracy,long oldAge){
  return accuracy+age*.002<oldAccuracy+oldAge*.002;
 }
 static String source(String name){
  return "gps".equals(name)?"GPS":"network".equals(name)?"NET":"FUSED";
 }
}
