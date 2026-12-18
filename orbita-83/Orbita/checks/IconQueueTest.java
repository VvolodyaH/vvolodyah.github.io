package it.orbita.terminal;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
class IconQueueTest {
 static class Tile implements IconQueue.Target<String>{
  volatile String key;
  String icon;
  int updates;
  Tile(String k){key=k;}
  public String iconKey(){return key;}
  public void receive(String s){assert key.equals(s);icon=s;updates++;}
 }
 public static void main(String[] args)throws Exception{
  Queue<Runnable> worker=new ArrayDeque<>(),ui=new ArrayDeque<>();
  IconQueue<String> q=new IconQueue<>(worker::add,ui::add,x->1,3);
  List<String> order=new ArrayList<>();
  Tile a=new Tile("A"),b=new Tile("A"),c=new Tile("C");
  q.request("B",()->{order.add("B");return "B";},null);
  q.request("A",()->{order.add("A");return "A";},null);
  q.request("A",()->{throw new AssertionError();},a);
  q.request("A",()->{throw new AssertionError();},b);
  q.request("C",()->{throw new AssertionError();},c);
  c.key="D";
  assert worker.size()==1;
  worker.remove().run();
  assert order.equals(Arrays.asList("A","B"));
  a.key="Z";
  ui.remove().run();
  assert a.updates==0&&b.updates==1&&c.updates==0;
  assert q.request("A",()->null,b).equals("A");
  q.trim(1);
  assert q.request("A",()->null,b).equals("A");
  assert q.request("B",()->{throw new IllegalStateException();},null)==null;
  q.request("C",()->"C",null);
  worker.remove().run();
  assert q.request("C",()->null,null).equals("C");
  System.out.println("Priority, deduplication, delayed callbacks, eviction and failure recovery OK");

  ExecutorService pool=Executors.newSingleThreadExecutor();
  try{
   Queue<Runnable> main=new ConcurrentLinkedQueue<>();
   AtomicInteger reads=new AtomicInteger();
   IconQueue<String> live=new IconQueue<>(pool,main::add,x->1,160);
   Tile[] cells=new Tile[32];
   for(int i=0;i<32;i++)cells[i]=new Tile("");
   CountDownLatch started=new CountDownLatch(1),release=new CountDownLatch(1);
   live.request("slow",()->{
    started.countDown();
    try{if(!release.await(5,TimeUnit.SECONDS))throw new AssertionError();}catch(InterruptedException e){throw new AssertionError();}
    return "slow";
   },null);
   assert started.await(2,TimeUnit.SECONDS);
   for(int i=0;i<5000;i++){
    String key="app"+i;Tile cell=cells[i%32];cell.key=key;
    live.request(key,()->{reads.incrementAndGet();return key;},cell);
   }
   release.countDown();
   pool.submit(()->{}).get(5,TimeUnit.SECONDS);
   while(!main.isEmpty())main.remove().run();
   assert reads.get()==32;
   for(Tile cell:cells){
    assert cell.updates==1&&cell.key.equals(cell.icon);
    assert live.request(cell.key,()->null,cell).equals(cell.key);
   }
   System.out.println("5000 binds with blocked worker, 32 visible loads, 32 cache hits OK");
  }finally{pool.shutdownNow();}
 }
}
