package it.orbita.terminal;
import org.json.*;
import java.util.*;
import static java.lang.Math.*;

final class Flight {
 static final Flight[] NONE=new Flight[0];
 final String id,alt,speed;
 final float km,bearing,track;
 final long at;
 Flight(JSONObject ac,long time,double distance,double angle){
  String name=ac.optString("flight","").trim();
  if(name.isEmpty()||name.equalsIgnoreCase("null"))name=ac.optString("hex","--");
  id=Scope.cut(name.toUpperCase(Locale.ROOT),9);
  double feet=ac.optDouble("alt_baro",ac.optDouble("alt_geom",Double.NaN));
  double kt=ac.optDouble("gs",Double.NaN);
  alt=Double.isFinite(feet)?round(feet*.3048)+" M":"-- M";
  speed=Double.isFinite(kt)?round(kt*1.852)+" KM/H":"-- KM/H";
  km=(float)distance;bearing=(float)angle;at=time;
  track=(float)toRadians(ac.optDouble("track",Double.NaN));
 }
 static Flight[] decode(String json,double lat,double lon,long now)throws Exception{
  JSONObject obj=new JSONObject(json);
  long stamp=obj.getLong("now");if(stamp<100000000000L)stamp*=1000;
  if(now-stamp>90000||stamp-now>60000)throw new IllegalArgumentException("stale");
  JSONArray all=obj.getJSONArray("ac");
  ArrayList<Flight> out=new ArrayList<>();
  double a=toRadians(lat);
  for(int i=0;i<all.length();i++){
   JSONObject p=all.getJSONObject(i);
   if("ground".equalsIgnoreCase(p.optString("alt_baro"))||p.optBoolean("on_ground")||p.optString("category").startsWith("C"))continue;
   double y=p.optDouble("lat",Double.NaN),x=p.optDouble("lon",Double.NaN);
   double age=p.optDouble("seen_pos",p.optDouble("seen",999));
   if(!(abs(y)<=90&&abs(x)<=180&&age>=0&&age<=45))continue;
   long at=stamp-round(age*1000);
   if(now-at>90000)continue;
   double b=toRadians(y),d=toRadians(x-lon);
   double east=sin(d)*cos(b),north=cos(a)*sin(b)-sin(a)*cos(b)*cos(d);
   double km=6371.0088*atan2(hypot(east,north),sin(a)*sin(b)+cos(a)*cos(b)*cos(d));
   if(km<=100)out.add(new Flight(p,at,km,atan2(east,north)));
  }
  out.sort((l,r)->Float.compare(l.km,r.km));
  return out.toArray(NONE);
 }
}
