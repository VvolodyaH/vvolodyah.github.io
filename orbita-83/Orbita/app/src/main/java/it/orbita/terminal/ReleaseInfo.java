package it.orbita.terminal;

final class ReleaseInfo {
 static final long DAY=86400000L, RETRY=3600000L;
 static boolean due(long now,long last,boolean success){
  return last<=0||now<last||now-last>=(success?DAY:RETRY);
 }
 static boolean valid(int code,String name){
  return code>0&&name!=null&&name.matches("[0-9]{1,3}([.][0-9]{1,3}){1,2}");
 }
 static boolean newer(int installed,int code,String name){
  return installed>0&&valid(code,name)&&code>installed;
 }
}
