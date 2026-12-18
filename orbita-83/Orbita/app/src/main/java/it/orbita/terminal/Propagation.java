package it.orbita.terminal;
import java.io.*;
import java.util.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

final class Propagation {
 static final String SQL="SELECT band,rx_loc,rx_lat,rx_lon,n,km,r.1,r.2,r.3,r.4,r.5,r.6,r.7 FROM ("+
  "SELECT band,rx_loc,rx_lat,rx_lon,count() AS n,max(distance) AS km,"+
  "argMax(tuple(tx_lat,tx_lon,tx_sign,rx_sign,frequency,snr,toUnixTimestamp(time)),tuple(distance,time)) AS r "+
  "FROM wspr.rx WHERE time >= now()-INTERVAL 10 MINUTE AND time <= now() "+
  "AND band IN (3,5,7,10,14,18,21,24,28) AND distance>0 "+
  "GROUP BY band,rx_loc,rx_lat,rx_lon) ORDER BY km DESC LIMIT 6000 FORMAT TabSeparated";
 static final int[] bands={3,5,7,10,14,18,21,24,28},meters={80,60,40,30,20,17,15,12,10};
 static volatile Propagation latest;
 static volatile String status="WAIT";
 static long next;
 static boolean busy;
 static synchronized void update(long ms){
  if(busy||ms<next)return;
  next=ms+300000;busy=true;status="SYNC";
  new Thread(()->{
   HttpURLConnection conn=null;
   try{
    conn=(HttpURLConnection)new URL("https://db1.wspr.live/?query="+URLEncoder.encode(SQL,"UTF-8")).openConnection();
    conn.setConnectTimeout(8000);conn.setReadTimeout(14000);
    conn.setRequestProperty("User-Agent","Orbita83/6.0 Android");
    conn.setRequestProperty("Accept-Encoding","gzip");
    try(InputStream raw=conn.getInputStream();
        BufferedReader reader=new BufferedReader(new InputStreamReader("gzip".equalsIgnoreCase(conn.getContentEncoding())?new GZIPInputStream(raw):raw,StandardCharsets.UTF_8))){
     Propagation data=new Propagation(reader,System.currentTimeMillis());
     latest=data;status=data.routes.isEmpty()?"NO REPORTS":"OK";
    }
   }catch(Exception e){status="OFFLINE";}
   finally{if(conn!=null)conn.disconnect();synchronized(Propagation.class){busy=false;}}
  },"Orbita-WSPR").start();
 }
 static double distance(double lat,double lon,double y,double x){
  double a=Math.sin(Math.toRadians(lat-y)*.5),b=Math.sin(Math.toRadians(lon-x)*.5);
  return 12742*Math.asin(Math.sqrt(Math.min(1,a*a+Math.cos(Math.toRadians(lat))*Math.cos(Math.toRadians(y))*b*b)));
 }
 static String region(String call){
  String[] prefixes={"DL|DK|DO|DF|DG|DJ|DH|DC|DD","G|M|2E","I","F","EA","PA|PE|PD","ON","JA|JH|JF|JR","VK","VE|VA","K|W|N","ZL","HB","OE","OZ","SM","OH","LA","SP","PY","ZS","CT"};
  String[] iso={"DE","GB","IT","FR","ES","NL","BE","JP","AU","CA","US","NZ","CH","AT","DK","SE","FI","NO","PL","BR","ZA","PT"};
  if(!call.contains("/"))for(int i=0;i<iso.length;i++)for(String p:prefixes[i].split("\\|"))
   if(call.startsWith(p)&&call.length()>p.length()&&Character.isDigit(call.charAt(p.length())))return iso[i];
  return "--";
 }
 static class Route {
  final double lat,lon,tx,ty;
  final int band,n,km,hz,snr;
  final long when;
  final String from,to;
  Route(String[] a){
   band=Arrays.binarySearch(bands,Integer.parseInt(a[0]));
   lat=Double.parseDouble(a[2]);lon=Double.parseDouble(a[3]);n=Integer.parseInt(a[4]);km=Integer.parseInt(a[5]);
   ty=Double.parseDouble(a[6]);tx=Double.parseDouble(a[7]);from=a[8];to=a[9];
   hz=Integer.parseInt(a[10]);snr=Integer.parseInt(a[11]);when=Long.parseLong(a[12])*1000;
   if(!(band>=0&&n>0&&km>0&&km<=20100&&Math.abs(lat)<=90&&Math.abs(ty)<=90&&Math.abs(lon)<=180&&Math.abs(tx)<=180&&hz>=3000000&&hz<=30000000))throw new IllegalArgumentException();
  }
 }
 final ArrayList<Route> routes=new ArrayList<>();
 final long at;
 int total,top;
 final int[] counts=new int[bands.length];
 Propagation(BufferedReader in,long now)throws IOException{
  at=now;String line;int rows=0;
  while((line=in.readLine())!=null&&rows++<6000){
   if(line.length()>512)continue;
   try{
    Route r=new Route(line.split("\t",-1));
    if(r.when>now+120000||now-r.when>900000)continue;
    routes.add(r);total+=r.n;counts[r.band]+=r.n;
   }catch(IllegalArgumentException|IndexOutOfBoundsException ignored){}
  }
  if(rows>0&&routes.isEmpty())throw new IOException();
  for(int i=1;i<counts.length;i++)if(counts[i]>counts[top])top=i;
 }
 static class Sample {
  final Propagation data;
  final ArrayList<Route> show=new ArrayList<>();
  int near;Route local;
  Sample(Propagation d,boolean fix,double lat,double lon){
   data=d;
   for(Route r:d.routes){
    if(fix&&distance(lat,lon,r.lat,r.lon)<=150){near+=r.n;if(local==null)local=r;}
   }
   if(local!=null)show.add(local);
   int n=d.routes.size();
   for(int i=0;i<Math.min(n,24);i++){
    Route r=d.routes.get(i*n/Math.min(n,24));if(!show.contains(r))show.add(r);
   }
  }
 }
}
