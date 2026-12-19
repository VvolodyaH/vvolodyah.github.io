package it.orbita.terminal;
import android.net.*;
import android.os.SystemClock;
import java.net.*;
import java.nio.charset.StandardCharsets;

// Standard UPnP discovery on the selected Wi-Fi only. Never follow LOCATION URLs.
final class LocalDiscovery {
 interface Result { void receive(String address,String packet); }
 private volatile boolean cancelled;
 void cancel(){cancelled=true;}
 static void endpoints(LinkProperties link,Devices devices){
  if(link==null)return;
  boolean v4=false;
  for(LinkAddress local:link.getLinkAddresses())if(local.getAddress() instanceof Inet4Address){
   devices.add(local.getAddress().getHostAddress(),android.os.Build.MODEL,10);v4=true;
  }
  for(RouteInfo route:link.getRoutes()){
   InetAddress gateway=route.getGateway();
   if(route.isDefaultRoute()&&gateway!=null&&!gateway.isAnyLocalAddress()&&(!v4||gateway instanceof Inet4Address))
    devices.add(gateway.getHostAddress().split("%")[0],"GATEWAY",2);
  }
 }
 static boolean onLink(LinkProperties link,InetAddress ip){
  if(link==null||ip.isLoopbackAddress()||ip.isAnyLocalAddress()||ip.isMulticastAddress())return false;
  for(LinkAddress a:link.getLinkAddresses())if(a.getAddress() instanceof Inet4Address&&a.getPrefixLength()>0&&
     Devices.sameSubnet(a.getAddress().getAddress(),ip.getAddress(),a.getPrefixLength()))return true;
  return false;
 }
 void start(Network wifi,LinkProperties link,Result result){
  if(link==null)return;
  new Thread(()->{
   try(MulticastSocket socket=new MulticastSocket(0)){
    wifi.bindSocket(socket);
    socket.setTimeToLive(1);socket.setSoTimeout(350);
    byte[] query=("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: upnp:rootdevice\r\n\r\n").getBytes(StandardCharsets.US_ASCII);
    if(cancelled)return;
    socket.send(new DatagramPacket(query,query.length,InetAddress.getByName("239.255.255.250"),1900));
    long until=SystemClock.elapsedRealtime()+3500;
    byte[] buf=new byte[4096];
    for(int n=0;n<128&&!cancelled&&SystemClock.elapsedRealtime()<until;n++){
     DatagramPacket packet=new DatagramPacket(buf,buf.length);
     try{socket.receive(packet);}catch(SocketTimeoutException timeout){continue;}
     if(onLink(link,packet.getAddress()))result.receive(packet.getAddress().getHostAddress(),
       new String(buf,0,packet.getLength(),StandardCharsets.ISO_8859_1));
    }
   }catch(Exception ignored){/* mDNS remains available when multicast is restricted. */}
  },"Orbita-UPnP").start();
 }
}
