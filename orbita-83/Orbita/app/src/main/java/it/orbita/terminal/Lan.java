package it.orbita.terminal;
import android.app.KeyguardManager;
import android.content.Context;
import android.net.*;
import android.net.nsd.*;
import android.net.wifi.*;
import android.os.*;
import java.util.*;

final class Lan {
 static final Lan instance=new Lan();
 final Handler main=new Handler(Looper.getMainLooper());
 static final String[] types={"_ipp._tcp","_googlecast._tcp","_airplay._tcp","_smb._tcp","_http._tcp","_workstation._tcp","_raop._tcp","_printer._tcp","_ipps._tcp","_androidtvremote2._tcp","_googlezone._tcp","_hap._tcp","_matter._tcp","_companion-link._tcp","_device-info._tcp","_spotify-connect._tcp"};
 String ssid="",ap="",state="WAIT",id="";
 int freq,rate,rssi;
 long next,stamp,poll;
 final Map<String,String> hosts=new TreeMap<>();
 Cycle active;
 List<String> arrivals=Collections.emptyList();
 String report(long now){
  long elapsed=now-stamp;
  if(elapsed<0||elapsed>=60000||arrivals.isEmpty())return "";
  String ip=arrivals.get((int)(elapsed/3500%arrivals.size()));
  return "WLAN + "+ip+" "+hosts.get(ip);
 }
 void clear(){hosts.clear();arrivals=Collections.emptyList();stamp=0;}
 boolean locked(Context c){return c.getSystemService(KeyguardManager.class).isKeyguardLocked();}
 void reset(){
  if(active!=null)active.end(false);
  clear();next=0;id="";ssid=ap="";state="OFFLINE";
 }
 void tick(Context c,long now){
  if(now<poll)return;
  poll=now+3000;
  try{
   if(locked(c)){reset();return;}
   Context app=c.getApplicationContext();
   ConnectivityManager cm=app.getSystemService(ConnectivityManager.class);
   Network net=cm.getActiveNetwork();
   NetworkCapabilities caps=cm.getNetworkCapabilities(net);
   if(caps==null||!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)||caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)){
    reset();if(caps!=null&&caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))state="VPN / PAUSE";return;
   }
   WifiInfo w=app.getSystemService(WifiManager.class).getConnectionInfo();
   if(w==null){reset();return;}
   String mac=w.getBSSID(),name=w.getSSID();
   String key=net+"|"+mac+"|"+name;
   if(!key.equals(id)){reset();id=key;}
   ssid=name==null||WifiManager.UNKNOWN_SSID.equals(name)?Lang.text("SSID / PERMESSO POSIZIONE"):name.replaceAll("^\"|\"$","");
   ap=mac==null||mac.equals("02:00:00:00:00:00")?"--":mac.toUpperCase(Locale.ROOT);
   freq=w.getFrequency();rate=w.getLinkSpeed();rssi=w.getRssi();
   if(!Fix.prefs(c).getBoolean("lanAuto",true)){
    if(active!=null)active.end(false);clear();next=0;state="OFF";return;
   }
   if(active==null&&now>=next){
    next=now+300000;
    active=new Cycle(app.getSystemService(NsdManager.class),net);
    active.begin(cm.getLinkProperties(net));
   }
  }catch(RuntimeException e){reset();state=Lang.text("WIFI / N.D.");}
 }
 class Cycle {
  final NsdManager nsd;final Network net;
  final ArrayList<Watch> watches=new ArrayList<>();
  final ArrayDeque<NsdServiceInfo> queue=new ArrayDeque<>();
  final Set<String> seen=new HashSet<>();
  final Devices devices=new Devices();
  final Map<String,String> found=devices.names;
  final LocalDiscovery upnp=new LocalDiscovery();
  boolean busy;int started;
  Cycle(NsdManager n,Network network){nsd=n;net=network;}
  void begin(LinkProperties link){
   LocalDiscovery.endpoints(link,devices);
   upnp.start(net,link,(ip,packet)->main.post(()->{if(active==this)devices.ssdp(ip,packet);}));
   state="LISTEN";
   // Keep room for resolution on Android versions with a per-client NSD limit.
   watch(0,8);
   main.postDelayed(()->{if(active==this)stopWatching();},6800);
   main.postDelayed(()->{if(active==this)watch(8,types.length);},7000);
   main.postDelayed(()->end(true),14000);
  }
  void stopWatching(){
   for(Watch w:watches)try{nsd.stopServiceDiscovery(w);}catch(RuntimeException ignored){}
   watches.clear();
  }
  void watch(int first,int limit){
   for(int index=first;index<limit;index++){
    String type=types[index];
    Watch w=new Watch();
    try{
     if(Build.VERSION.SDK_INT>=33)nsd.discoverServices(type,1,net,main::post,w);
     else nsd.discoverServices(type,1,w);
     watches.add(w);
    }catch(RuntimeException ignored){}
   }
  }
  void end(boolean save){
   if(active!=this)return;
   active=null;upnp.cancel();
   stopWatching();
   if(!save){next=0;state="PAUSE";return;}
   arrivals=devices.arrivals(hosts,stamp!=0);hosts.clear();hosts.putAll(found);stamp=SystemClock.elapsedRealtime();
   state=started==0&&found.isEmpty()?Lang.text("N.D."):started<types.length?"PARTIAL":"READY";
  }
  class Watch implements NsdManager.DiscoveryListener {
   public void onDiscoveryStarted(String s){main.post(()->started++);}
   public void onDiscoveryStopped(String s){}
   public void onStopDiscoveryFailed(String s,int e){}
   public void onStartDiscoveryFailed(String s,int e){}
   public void onServiceLost(NsdServiceInfo info){}
   public void onServiceFound(NsdServiceInfo info){
    main.post(()->{
     if(active!=Cycle.this||seen.size()>=64||!seen.add(info.getServiceType()+"/"+info.getServiceName()))return;
     queue.add(info);resolve();
    });
   }
  }
  void resolve(){
   if(active!=this||busy||queue.isEmpty())return;
   busy=true;
   try{nsd.resolveService(queue.remove(),new NsdManager.ResolveListener(){
    public void onResolveFailed(NsdServiceInfo i,int e){main.post(()->{busy=false;resolve();});}
    public void onServiceResolved(NsdServiceInfo i){
     main.post(()->{
      if(active!=Cycle.this)return;
      java.net.InetAddress host=i.getHost();
      if(Build.VERSION.SDK_INT>=34)for(java.net.InetAddress a:i.getHostAddresses())
       if(a instanceof java.net.Inet4Address){host=a;break;}
      if(host!=null){
       String addr=host.getHostAddress().split("%")[0];
       devices.mdns(addr,i.getServiceName(),i.getAttributes());
      }
      busy=false;resolve();
     });
    }
   });}catch(RuntimeException e){busy=false;main.post(this::resolve);}
  }
 }
}
