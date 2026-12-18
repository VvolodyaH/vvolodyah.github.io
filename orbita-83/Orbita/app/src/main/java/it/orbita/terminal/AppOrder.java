package it.orbita.terminal;

import java.util.List;
import java.util.function.ToLongFunction;

final class AppOrder {
 static final int ABC=0, DATE=1, USE=2;
 static final String[] labels={"A → Z","DATE ↓","USE ↓"};
 static final String[] names={"Alphabetical order","Newest first","Most opened in Orbita"};
 static int next(int mode){return (mode+1)%labels.length;}
 static long increment(long count){return count==Long.MAX_VALUE?count:count+1;}
 // The input is already alphabetical. Stable sorting preserves that order for ties.
 static <T> void sort(List<T> rows,int mode,ToLongFunction<T> installed,ToLongFunction<T> launches){
  if(mode==ABC)return;
  ToLongFunction<T> score=mode==USE?launches:installed;
  rows.sort((a,b)->Long.compare(score.applyAsLong(b),score.applyAsLong(a)));
 }
}
