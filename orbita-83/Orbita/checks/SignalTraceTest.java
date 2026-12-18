package it.orbita.terminal;
class SignalTraceTest {
 public static void main(String[] args){
  SignalTrace t=new SignalTrace();
  assert t.accept(2000,-90,"LTE01",2010);
  assert !t.accept(2000,-88,"LTE01",2500);
  assert !t.accept(1400,-120,"LTE09",2600);
  assert t.count==1&&t.changed==0;
  assert t.accept(3000,Integer.MAX_VALUE,"NR02",3100);
  assert t.changed==3100&&t.count==1;
  assert SignalTrace.value(Integer.MAX_VALUE).equals("--");
  assert t.accept(5000,-105,"LTE03",90000)&&t.changed==3100;
  t.clear();
  assert t.count==0&&t.changed==0;
  for(int n=0;n<50;n++)assert t.accept(n+1,-100+n,null,n+1);
  assert t.history.length==48&&t.history[1]==-51&&t.history[2]==-98;
  System.out.println("SignalTraceTest OK");
 }
}
