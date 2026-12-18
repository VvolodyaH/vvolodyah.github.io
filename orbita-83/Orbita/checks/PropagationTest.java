package it.orbita.terminal;
import java.io.*;
public class PropagationTest{
 public static void main(String[] args)throws Exception{
  long now=1797584297000L;
  String data="14\tAA00aa\t42.2\t12.35\t8\t1980\t30\t24\tA1\tI1\t14097120\t-23\t1797584100\n"+
   "7\tBB00bb\t-40\t175\t15\t880\t-42\t166\tZL2\tZL4\t7040100\t-19\t1797584000\n"+
   "bogus\n14\tAA00aa\t42.2\t12.35\t50\t1980\t30\t24\tA1\tI1\t14097120\t-23\t1700000000\n";
  Propagation d=new Propagation(new BufferedReader(new StringReader(data)),now);
  assert d.total==23&&d.routes.size()==2&&Propagation.meters[d.top]==40;
  Propagation.Sample s=new Propagation.Sample(d,true,42.22,12.37);
  assert s.near==8&&s.local!=null&&s.local.km==1980&&s.show.size()==2;
  assert new Propagation.Sample(d,false,42.22,12.37).local==null;
  assert Math.abs(Propagation.distance(0,179.5,0,-179.5)-111.19)<.1;
  assert Propagation.region("EA5RKP").equals("ES");
  assert Propagation.region("ZL2BKW").equals("NZ");
  if(args.length>0){
   Propagation reports=new Propagation(new BufferedReader(new FileReader(args[0])),now);
   System.out.println(reports.total+" reports, "+reports.routes.size()+" groups, peak band "+Propagation.meters[reports.top]+"m, maximum "+reports.routes.get(0).km+" km");
   assert reports.total==25490&&reports.routes.size()==2030&&reports.counts[reports.top]==11343;
  }
  System.out.println("PropagationTest OK");
 }
}
