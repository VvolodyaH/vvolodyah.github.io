package it.orbita.terminal;

import java.nio.charset.StandardCharsets;
import java.util.*;

// A single discovery window. Never persisted or sent to an external service.
final class Devices {
 final Map<String,String> names=new TreeMap<>();
 private final Map<String,Integer> ranks=new HashMap<>();
 static boolean sameSubnet(byte[] local,byte[] address,int prefix){
  if(local.length!=4||address.length!=4||prefix<1||prefix>32)return false;
  for(int i=0;i<4&&prefix>0;i++,prefix-=8){
   int mask=(255<<(8-Math.min(8,prefix)))&255;
   if(((local[i]^address[i])&mask)!=0)return false;
  }
  return true;
 }
 static String clean(String value){
  if(value==null)return "";
  String s=value.substring(0,Math.min(160,value.length())).replaceAll("[\\p{Cc}\\p{Cf}]"," ").trim()
    .replaceFirst("(?i)^[0-9a-f]{12}@","")
    .replaceFirst("(?i)[-_ ][a-f0-9]{12,}$","").trim();
  return s.matches("(?i)[a-f0-9-]{16,}")?"":s;
 }
 void add(String ip,String name,int rank){
  if(ip==null||ip.isEmpty()||(!names.containsKey(ip)&&names.size()>=128))return;
  String s=clean(name);
  if(s.isEmpty()){s="DEVICE";rank=0;}
  if(rank>ranks.getOrDefault(ip,-1)){names.put(ip,s);ranks.put(ip,rank);}
 }
 void mdns(String ip,String instance,Map<String,byte[]> attributes){
  add(ip,instance,3);
  String[] keys={"fn","friendlyname","devicename","name","ty","md","model"};
  for(int n=0;n<keys.length;n++)for(Map.Entry<String,byte[]> e:attributes.entrySet()){
   if(!keys[n].equalsIgnoreCase(e.getKey())||e.getValue()==null)continue;
   String value=clean(new String(e.getValue(),StandardCharsets.UTF_8));
   if(!value.isEmpty())add(ip,value,n<4?7:2);
  }
 }
 void ssdp(String ip,String packet){
  String[] lines=packet.split("\\r?\\n");
  if(lines.length==0||!lines[0].matches("HTTP/1\\.[01] 200( .*)?"))return;
  String type="",name="",model="";
  for(String row:lines){
   int i=row.indexOf(':');if(i<=0)continue;
   String key=row.substring(0,i).trim().toLowerCase(Locale.ROOT),value=row.substring(i+1).trim();
   if(key.equals("st"))type=value;
   if(key.equals("friendlyname")||key.equals("friendlyname.dlna.org")||key.equals("x-friendly-name"))name=value;
   if(key.equals("modelname")||key.equals("x-model-name"))model=value;
  }
  if(type.isEmpty())return;
  add(ip,"UPnP",1);
  if(!model.isEmpty())add(ip,model,2);
  if(!name.isEmpty())add(ip,name,6);
 }
 List<String> arrivals(Map<String,String> previous,boolean baseline){
  List<String> fresh=new ArrayList<>();
  if(baseline)for(String ip:names.keySet())if(!previous.containsKey(ip))fresh.add(ip);
  return fresh;
 }
}
