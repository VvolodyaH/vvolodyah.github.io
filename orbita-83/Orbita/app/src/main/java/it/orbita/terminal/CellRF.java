package it.orbita.terminal;
import android.content.*;
import android.location.LocationManager;
import android.os.*;
import android.telephony.*;
import java.util.*;
import java.util.concurrent.*;

class CellRF {
 static final int NA=Integer.MAX_VALUE;
 static final Handler ui=new Handler(Looper.getMainLooper());
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 static final CellRF live=new CellRF();
 static class Sample {
  String type,band="--",key;
  int pci,channel,power,quality,noise;
  long at;
  Sample(CellInfo cell){
   at=cell.getTimeStamp()/1000000;
   if(cell instanceof CellInfoLte){
    CellInfoLte l=(CellInfoLte)cell;
    CellIdentityLte id=l.getCellIdentity();CellSignalStrengthLte ss=l.getCellSignalStrength();
    type="LTE";pci=id.getPci();channel=id.getEarfcn();
    if(Build.VERSION.SDK_INT>=30)band=bands(id.getBands(),"B");
    power=ss.getRsrp();quality=ss.getRsrq();noise=ss.getRssnr();
    if(id.getCi()!=NA)key="L"+id.getCi();
   }else if(Build.VERSION.SDK_INT>=29)nr(cell);
  }
  void nr(CellInfo c){
   CellInfoNr cell=(CellInfoNr)c;
   CellIdentityNr id=(CellIdentityNr)cell.getCellIdentity();
   CellSignalStrengthNr ss=(CellSignalStrengthNr)cell.getCellSignalStrength();
   type="5G NR";pci=id.getPci();channel=id.getNrarfcn();
   if(Build.VERSION.SDK_INT>=30)band=bands(id.getBands(),"n");
   power=ss.getSsRsrp();quality=ss.getSsRsrq();noise=ss.getSsSinr();
   if(id.getNci()!=Long.MAX_VALUE)key="N"+id.getNci();
  }
  static String bands(int[] a,String prefix){
   StringBuilder b=new StringBuilder();for(int n:a){if(b.length()>0)b.append("/");b.append(prefix).append(n);}
   return b.length()==0?"--":b.toString();
  }
 }
 Sample current;
 final SignalTrace trace=new SignalTrace();int epoch;
 String status="WAIT";
 long next,request;
 void clear(String why){
  if(current!=null||!status.equals(why)){epoch++;current=null;trace.clear();status=why;next=request=0;}
 }
 static boolean available(Context c){return c.getPackageManager().hasSystemFeature("android.hardware.telephony");}
 void poll(Context ctx,boolean selected){
  long now=SystemClock.elapsedRealtime();
  if(!available(ctx)){clear("NO CELL MODEM");return;}
  if(!Fix.fine(ctx)){clear("PRECISE LOCATION REQUIRED");return;}
  if(Build.VERSION.SDK_INT>=28&&!ctx.getSystemService(LocationManager.class).isLocationEnabled()){clear("LOCATION OFF");return;}
  if(now<next&&(!selected||now<request))return;
  next=now+10000;
  boolean fresh=selected&&now>=request&&Build.VERSION.SDK_INT>=29;
  if(fresh)request=now+15000;
  Context app=ctx.getApplicationContext();int token=epoch;
  worker.execute(()->{
   try{
    TelephonyManager tm=app.getSystemService(TelephonyManager.class);
    read(tm.getAllCellInfo(),token);
    if(fresh)try{requestFresh(tm,token);}catch(RuntimeException ignored){}
   }catch(RuntimeException ex){ui.post(()->{if(token==epoch&&current==null)status="MODEM UNAVAILABLE";});}
  });
 }
 void requestFresh(TelephonyManager tm,int token){
  tm.requestCellInfoUpdate(worker,new TelephonyManager.CellInfoCallback(){
   public void onCellInfo(List<CellInfo> cells){read(cells,token);}
  });
 }
 void read(List<CellInfo> cells,int token){
  CellInfo best=null;
  if(cells!=null)for(CellInfo x:cells){
   if(!x.isRegistered())continue;
   if(Build.VERSION.SDK_INT>=29&&x instanceof CellInfoNr){best=x;break;}
   if(x instanceof CellInfoLte&&best==null)best=x;
  }
  try{
   Sample s=best==null?null:new Sample(best);
   ui.post(()->{
    if(token!=epoch)return;
    if(s==null){current=null;trace.clear();status="NO REGISTERED LTE / NR";return;}
    if(!trace.accept(s.at,s.power,s.key,SystemClock.elapsedRealtime()))return;
    current=s;status=s.type;
   });
  }catch(RuntimeException ignored){}
 }
}
