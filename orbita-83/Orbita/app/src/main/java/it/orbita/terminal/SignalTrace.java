package it.orbita.terminal;

// Timestamps use elapsed realtime. Never append a duplicate cached measurement.
final class SignalTrace {
 final int[] history=new int[48];
 int count;
 long changed,last=-1;
 String key;
 void clear(){count=0;changed=0;last=-1;key=null;}
 boolean accept(long at,int dbm,String id,long now){
  if(at<0||at<=last||at>now+1000)return false;
  if(key!=null&&id!=null&&!key.equals(id)&&now-at<45000)changed=now;
  key=id;last=at;
  if(dbm>=-160&&dbm<=-20)history[count++%history.length]=dbm;
  return true;
 }
 static String value(int n){return n==Integer.MAX_VALUE?"--":Integer.toString(n);}
}
