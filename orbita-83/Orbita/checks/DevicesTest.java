package it.orbita.terminal;
import java.util.*;
import java.nio.charset.StandardCharsets;
class DevicesTest {
 public static void main(String[] args){
  Devices wifi=new Devices();
  assert Devices.sameSubnet(new byte[]{10,0,1,1},new byte[]{10,0,1,124},25);
  assert !Devices.sameSubnet(new byte[]{10,0,1,1},new byte[]{10,0,1,-1},25);
  assert !Devices.sameSubnet(new byte[4],new byte[16],24);
  String monitor="192.0.2.3";
  wifi.ssdp(monitor,"HTTP/1.1 200 OK\r\nST: upnp:rootdevice\r\nLOCATION: http://example.invalid\r\n");
  assert wifi.names.get(monitor).equals("UPnP");
  wifi.mdns(monitor,"M7-0123456789abcdef",Collections.emptyMap());
  assert wifi.names.get(monitor).equals("M7");
  wifi.mdns(monitor,"abc",Collections.singletonMap("FN","Living room\nTV".getBytes(StandardCharsets.UTF_8)));
  wifi.ssdp(monitor,"HTTP/1.1 200 OK\r\nST: upnp:rootdevice\r\n");
  assert wifi.names.size()==1&&wifi.names.get(monitor).equals("Living room TV");
  assert wifi.arrivals(Collections.emptyMap(),false).isEmpty();
  Map<String,String> previous=new HashMap<>(wifi.names);
  wifi.ssdp("192.0.2.4","NOTIFY * HTTP/1.1\r\nST: foo");
  assert wifi.arrivals(previous,true).isEmpty();
  wifi.ssdp("192.0.2.5","HTTP/1.1 200 OK\r\nSt: upnp:rootdevice\r\nX-Friendly-Name: Kitchen");
  assert wifi.arrivals(previous,true).equals(Collections.singletonList("192.0.2.5"));
  assert wifi.names.get("192.0.2.5").equals("Kitchen");
  Devices next=new Devices();
  assert next.arrivals(wifi.names,true).isEmpty()&&next.names.isEmpty();
  System.out.println("DevicesTest OK");
 }
}
