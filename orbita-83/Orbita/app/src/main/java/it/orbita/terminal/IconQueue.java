package it.orbita.terminal;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

// Never hold the queue lock while loading resources, rasterizing or calling a view.
final class IconQueue<T> {
 interface Target<T> {
  String iconKey();
  void receive(T icon);
 }
 private final class Job {
  final String key;
  final Supplier<T> read;
  final List<WeakReference<Target<T>>> views=new ArrayList<>();
  Job(String k,Supplier<T> loader){key=k;read=loader;}
  boolean visible(){
   for(WeakReference<Target<T>> ref:views){
    Target<T> v=ref.get();
    if(v!=null&&key.equals(v.iconKey()))return true;
   }
   return false;
  }
 }
 private final LinkedHashMap<String,T> cache=new LinkedHashMap<>(64,.75f,true);
 private final Map<String,Job> pending=new HashMap<>();
 private final LinkedHashSet<Job> visible=new LinkedHashSet<>(),warm=new LinkedHashSet<>();
 private final Executor worker,ui;
 private final ToIntFunction<T> size;
 private final int limit;
 private int bytes;
 private boolean running;
 private Job current;
 IconQueue(Executor worker,Executor ui,ToIntFunction<T> size,int limit){
  this.worker=worker;this.ui=ui;this.size=size;this.limit=limit;
 }
 synchronized T request(String key,Supplier<T> read,Target<T> target){
  T hit=cache.get(key);
  if(hit!=null)return hit;
  Job job=pending.get(key);
  if(job==null){job=new Job(key,read);pending.put(key,job);}
  if(target!=null){
   job.views.add(new WeakReference<>(target));
   if(job!=current)visible.add(job);
  }else if(job!=current)warm.add(job);
  if(!running){running=true;worker.execute(this::drain);}
  return null;
 }
 private synchronized Job take(){
  while(!visible.isEmpty()){
   Job j=visible.iterator().next();visible.remove(j);
   if(j.visible()){warm.remove(j);return current=j;}
   if(!warm.contains(j))pending.remove(j.key);
  }
  if(!warm.isEmpty()){
   Job j=warm.iterator().next();warm.remove(j);return current=j;
  }
  running=false;return null;
 }
 private void drain(){
  for(Job job;(job=take())!=null;){
   T value=null;
   try{value=job.read.get();}catch(RuntimeException ignored){}
   finish(job,value);
  }
 }
 private void finish(Job job,T value){
  synchronized(this){
   current=null;pending.remove(job.key);
   if(value==null)return;
   cache.put(job.key,value);bytes+=size.applyAsInt(value);
   trim(limit);
  }
  if(!job.views.isEmpty())ui.execute(()->{
   for(WeakReference<Target<T>> ref:job.views){
    Target<T> v=ref.get();
    if(v!=null&&job.key.equals(v.iconKey()))v.receive(value);
   }
  });
 }
 synchronized void trim(int budget){
  while(bytes>budget&&!cache.isEmpty()){
   String first=cache.keySet().iterator().next();
   bytes-=size.applyAsInt(cache.remove(first));
  }
 }
}
