package it.orbita.terminal;
import java.time.*;

final class StepDay {
 static long start(long now,ZoneId zone){
  return Instant.ofEpochMilli(now).atZone(zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli();
 }
 long midnight,total,last=-1,boot=-1;
 boolean advance(long start){return advance(start,false);}
 boolean advance(long start,boolean listening){
  if(midnight==start)return false;
  midnight=start;total=0;if(!listening)last=boot=-1;return true;
 }
 void add(long raw,long session){
  if(raw<0)return;
  if(last>=0){
   if(boot!=session||raw<last)total+=raw;
   else total+=raw-last;
  }
  boot=session;last=raw;
 }
}
