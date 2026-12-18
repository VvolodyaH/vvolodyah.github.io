package it.orbita.terminal;
import java.util.*;
import java.time.*;
import org.json.*;
import sgp4.*;
import static java.lang.Math.*;

final class Scope {
 static final long MIN=60000L, HOUR=60*MIN;
 static final double D=PI/180;
 static String f(double v){return String.format(Locale.US,"%.1f",v);}
 static String cut(String s,int n){return s.substring(0,min(s.length(),n));}
 static long utc(String s){return Instant.parse(s.endsWith("Z")?s:s+"Z").toEpochMilli();}
 static String time(long t){return new java.text.SimpleDateFormat("HH:mm",Locale.US).format(new Date(t));}
 static boolean recent(long t,long ttl){long age=System.currentTimeMillis()-t;return t>0&&age>=-5*MIN&&age<ttl;}
 static class Quake {
  final float lat,lon,mag,depth;
  final long at;
  final String place;
  Quake(JSONObject j)throws Exception{
   JSONObject p=j.getJSONObject("properties");JSONArray a=j.getJSONObject("geometry").getJSONArray("coordinates");
   lat=(float)a.getDouble(1);lon=(float)a.getDouble(0);depth=(float)a.getDouble(2);
   mag=(float)p.getDouble("mag");at=p.getLong("time");place=p.optString("place","--").toUpperCase(Locale.US);
  }
  String area(){int i=place.indexOf(" OF ");return cut(i>=0?place.substring(i+4):place,23);}
 }
 static Quake[] quakes(String s)throws Exception{
  JSONArray a=new JSONObject(s).getJSONArray("features");
  ArrayList<Quake> list=new ArrayList<>();
  for(int i=0;i<min(180,a.length());i++){
   Quake q=new Quake(a.getJSONObject(i));
   if(recent(q.at,24*HOUR))list.add(q);
  }
  list.sort((a1,b)->Float.compare(b.mag,a1.mag));return list.toArray(new Quake[0]);
 }
 static class Kp {
  long at;float[] levels=new float[60];float value;
  Kp(String s)throws Exception{
   JSONArray a=new JSONArray(s);
   for(int i=0;i<60;i++){
    JSONObject j=a.getJSONObject(max(0,a.length()-1-(59-i)*5));
    levels[i]=(float)j.getDouble("estimated_kp");
    if(i==59){value=levels[i];at=utc(j.getString("time_tag"));}
   }
  }
 }
 static class Wind{
  long at;float speed,density;
  Wind(String first)throws Exception{
   int end=0;
   while(true){
    int start=first.indexOf('{',end);if(start<0)break;
    end=first.indexOf('}',start)+1;if(end<=0)break;
    JSONObject j=new JSONObject(first.substring(start,end));
    if(j.optBoolean("active")&&!j.isNull("proton_speed")&&!j.isNull("proton_density")&&j.optInt("overall_quality",0)==0){
     speed=(float)j.getDouble("proton_speed");density=(float)j.getDouble("proton_density");
     at=utc(j.getString("time_tag"));return;
    }
   }
   throw new IllegalArgumentException("No valid solar wind samples");
  }
 }
 static double norm(double a){return atan2(sin(a),cos(a));}
 // Subsolar geodetic coordinates in radians, using the apparent solar longitude.
 static double[] sun(long ms){
  double jd=ms/86400000d+2440587.5,n=jd-2451545;
  double g=(357.528+.9856003*n)*D,L=(280.460+.9856474*n+1.915*sin(g)+.020*sin(2*g))*D;
  double eps=(23.439-.0000004*n)*D;
  return new double[]{asin(sin(eps)*sin(L)),norm(atan2(cos(eps)*sin(L),cos(L))-SGP4.gstime(jd))};
 }
 static class Sat {
  final TLE tle;final long epoch;
  Sat(String s){
   int i=s.indexOf("1 25544"),j=s.indexOf("2 25544",i+69);
   if(i<0||j<0)throw new IllegalArgumentException("ISS elements");
   tle=new TLE(s.substring(i,i+69),s.substring(j,j+69));
   epoch=tle.getEpoch().getTime();
   if(tle.getParseErrors()!=null||tle.getN()<14||tle.getN()>17)throw new IllegalArgumentException("TLE");
  }
  // TEME to approximate earth-fixed WGS84 position. UT1 approximated by UTC.
  double[] pos(long ms){
   double[][] rv=tle.getRV(new Date(ms));double[] r=rv[0],v=rv[1];
   if(tle.getSgp4Error()!=0)throw new IllegalArgumentException("SGP4");
   double h=hypot(r[0],r[1]),la=atan2(r[2],h),N=6378.137;
   for(int i=0;i<5;i++){N=6378.137/sqrt(1-.00669438*sin(la)*sin(la));la=atan2(r[2]+N*.00669438*sin(la),h);}
   return new double[]{la,norm(atan2(r[1],r[0])-SGP4.gstime(ms/86400000d+2440587.5)),h/cos(la)-N,hypot(hypot(v[0],v[1]),v[2])*3600};
  }
  double elevation(double[] pt,double la,double lo){
   double d=sin(la)*sin(pt[0])+cos(la)*cos(pt[0])*cos(pt[1]-lo);
   return atan2(d-6371/(6371+pt[2]),sqrt(max(0,1-d*d)))/D;
  }
  long pass(long ms,double la,double lo){
   for(int i=0;i<1440;i++){
    long u=ms+i*MIN;if(elevation(pos(u),la,lo)>=10)return u;
   }
   return 0;
  }
 }
}
