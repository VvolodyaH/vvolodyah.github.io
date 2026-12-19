package it.orbita.terminal;
import android.content.*;
import android.graphics.*;
import android.hardware.*;
import android.os.*;
import android.view.*;
import java.util.*;
import java.text.SimpleDateFormat;

class Panel implements SensorEventListener {
 final Context ctx;
 final SharedPreferences p;
 final PowerManager power;
 final SensorManager sm;
 final java.util.List<Wire.Item>[] pages=new java.util.List[17];
 {for(int i=0;i<pages.length;i++)pages[i]=Collections.emptyList();}
 long wireTime,noticeUntil;
 int priority;
 String quoteLine="",newsLine="";
 Wire.Item notice;
 float scrollA,scrollB;
 long scrollTime;
 boolean band=true;
 int nextPage(){
  if(page==0&&(ctx instanceof Home||ctx instanceof Main))return 14;
  if(page==14&&p.getBoolean("hf60",true))return 15;
  if((page==14||page==15)&&p.getBoolean("cell60",true)&&CellRF.available(ctx))return 16;
  if(page>=14)return 1;
  for(int n=1;n<=14;n++){
   int t=(page+n)%14;
   if(t<6||p.getBoolean("wire"+t,true))return t;
  }
  return 0;
 }
 Wire.Item focus(){
  List<Wire.Item> data=pages[page];
  if(page==7){
   String pin=p.getString(Markets.KEY,"");
   if(!pin.isEmpty()){
    for(Wire.Item item:data)if(item.open!=null&&pin.equalsIgnoreCase(item.symbol))return item;
    return null;
   }
  }
  if(data.isEmpty())return null;
  if(notice!=null&&noticeUntil>SystemClock.elapsedRealtime()&&data.contains(notice))return notice;
  int i=(int)(elapsed/(page==7?6:page==13?8:9));
  return data.get((i+offset[page])%data.size());
 }
 void bands(){
  StringBuilder a=new StringBuilder(),b=new StringBuilder();
  double eur=0;
  for(Wire.Item x:pages[7])if(x.symbol.equals("EURUSD=X"))eur=x.value;
  for(Wire.Item x:pages[7])a.append(x.unit.equals("USD")&&eur>0?x.title+" ~"+Wire.fmt(x.value/eur,2)+" EUR "+Wire.sum(x.delta):x.shortPrice()).append("    /    ");
  for(int i=0;i<5;i++)for(int j:new int[]{6,12,8,9,11}){
   if(i>=pages[j].size())continue;
   Wire.Item x=pages[j].get(i);b.append(x.src).append(" ").append(x.stamp()).append(" > ").append(x.title).append("     +++     ");
  }
  quoteLine=a.toString();newsLine=b.toString();
 }
 void ticker(float w,float y){
  if(!band)return;
  long now=SystemClock.elapsedRealtime();
  float dt=Math.max(0f,Math.min(.12f,(now-scrollTime)*.001f));
  if(now!=scrollTime){scrollA+=dt*31;scrollB+=dt*39;scrollTime=now;}
  c.save();c.translate(0,y);
  box(0,0,w,31,0xff04130e);line(0,0,w,0,dim);line(0,31,w,31,dim);
  for(int i=0;i<2;i++){
   String text=i==0?quoteLine:newsLine;
   if(text.isEmpty())text=i==0?"NO MARKET DATA    /    ":"NO NEWS DATA    /    ";
   int len=text.length(),chars=(int)(w/6)+4;
   float scroll=i==0?scrollA:scrollB;
   int off=(int)(scroll/6)%len;
   StringBuilder strip=new StringBuilder(chars);
   for(int j=0;j<chars;j++)strip.append(text.charAt((off+j)%len));
   int color=i==0?green:orange;
   c.save();c.clipRect(43,i*15,w,i*15+16);
   label(strip.toString(),44-scroll%6,11+i*15,10,i==0?white:green);c.restore();
   box(0,2+i*15,40,12,color);label(i==0?"MKT":"NEWS",7,11+i*15,10,0xff04100d);
  }
  c.restore();
 }
 float heading,declination;
 boolean compass;
 Flight[] flights=Flight.NONE;
 String airStatus="SYNC";
 long flightNow;
 float field=-1,pressure=-1;
 boolean adapt;
 float[][] eq=new float[64][3],track=new float[97][2];
 int channel;
 int eqN,depth,alt,velocity,memory,storage,page;
 long uptime,rxRate,txRate;
 float satLat,satLon,sunLat,sunLon,kp=-1,speed=-1,density,range;
 float[] levels=new float[60];
 int[] precip;
 boolean satOK,low,offline,passing;
 String eqTime="",region="",rainTime="",solarTime="",pass="",voltage="--",amps="--",heat="--",event="";
 long start=-1,eventUntil;
 float elapsed;
 final String[] titles={Lang.text("NAV / TERRA"),"SEISMIC / USGS","ISS / 25544","HELIO / NOAA","RAINVIEWER / WX","SYSTEM / BUS","WORLD NEWS","MARKET / TAPE","WORLD / GDACS","COSMIC / GCN","NET / STATUS","TREND / DATA","LOCAL / NEWS","COUNTDOWN","WLAN / LINK","HF / PROPAGATION","CELL / RF"};
 int[] offset=new int[17];
 void change(int n){
  if(elapsed>=35.9f&&page>=6&&pages[page].size()>1)offset[page]=(offset[page]+(page==7?6:4))%pages[page].size();
  page=n%titles.length;start=SystemClock.elapsedRealtime();elapsed=0;
 }
 void tap(){ping=SystemClock.elapsedRealtime();change(nextPage());}
 void alert(String msg,int n){
  if(!p.getBoolean("events",true)||noticeUntil>SystemClock.elapsedRealtime()&&priority>=2)return;
  event=msg;eventUntil=SystemClock.elapsedRealtime()+5500;
  if(n>=0)change(n);
 }
 float[] earth=new float[0],points=new float[0];
 float latitude,lng;
 boolean fix;
 String coords="",fixTime="",source="GPS";
 final String[] bytes=new String[64];
 void loadMap(java.io.InputStream stream){
  try(java.io.DataInputStream in=new java.io.DataInputStream(new java.io.BufferedInputStream(stream))){
   int n=in.readInt();
   earth=new float[n*4];points=new float[n*2];
   for(int i=0;i<earth.length;i+=4){
    double lon=Math.toRadians(in.readShort()/100d),lat=Math.toRadians(in.readShort()/100d);
    earth[i]=cos(lat)*sin(lon);earth[i+1]=sin(lat);earth[i+2]=cos(lat)*cos(lon);earth[i+3]=in.readByte();
   }
   Random r=new Random(1983);
   for(int i=0;i<64;i++)bytes[i]=String.format(Locale.US,"%04X",r.nextInt(65536));
  }catch(java.io.IOException e){throw new IllegalStateException(e);}
 }
 float[] scan;
 final Paint pen=new Paint(3);
 final Path path=new Path();
 final Random rng=new Random();
 final float[] down=new float[64],up=new float[64];
 long netTime;
 boolean netOK;
 void sample(long now,long rx,long tx){
  if(now-lastNet<700&&now>=lastNet)return;
  long dt=now-lastNet;
  netOK=lastNet>0&&dt>0&&dt<4000&&lastRx>=0&&lastTx>=0&&rx>=lastRx&&tx>=lastTx;
  if(!netOK){java.util.Arrays.fill(up,0);java.util.Arrays.fill(down,0);}
  float a=netOK?(rx-lastRx)*1000f/dt/1024:0,b=netOK?(tx-lastTx)*1000f/dt/1024:0;
  rxRate=Math.round(a);txRate=Math.round(b);
  System.arraycopy(down,1,down,0,63);System.arraycopy(up,1,up,0,63);
  down[63]=a;up[63]=b;netTime=SystemClock.elapsedRealtime();
  lastRx=rx;lastTx=tx;lastNet=now;
 }
 String rate(float a){return !netOK?"--":a>=1024?fmt(a/1024)+" MiB/s":fmt(a)+" KiB/s";}
 void traffic(float w,float h){
  label("RX "+rate(down[63]),81,11,10,green);
  label("TX "+rate(up[63]),-w+38,11,10,orange);
  float mid=(h+15)/2,step=(w-8)/62,half=(h-21)/2;
  float shift=Math.min(1,(SystemClock.elapsedRealtime()-netTime)*.001f);
  for(int j=0;j<=8;j++)line(4+j*(w-8)/8,17,4+j*(w-8)/8,h-3,dim);
  line(3,mid,w-3,mid,dim);
  for(int i=1;i<64;i++){
   float pos=4+(i-1-shift)*step;
   float a=half*(float)Math.min(1,Math.log1p(down[i]*8)/11);
   float b=half*(float)Math.min(1,Math.log1p(up[i]*8)/11);
   if(a>0)box(pos,mid-1-a,step*.68f,a,green);
   if(b>0)box(pos,mid+1,step*.68f,b,orange);
  }
  float sweep=4+(w-8)*(t%5)/5;
  line(sweep,17,sweep,h-3,white);box(sweep-2,16,5,2,white);
 }

 Canvas c;
 float lux=-1,t,age;
 long ping=-10000,last=-5000;
 int bat=-1,green,dim,white,orange;
 boolean charging;
 String clock="",date="",sec="",city="",sky="",temp="",wind="",hum="",stamp="";
 Panel(Context a){
  try{loadMap(a.getAssets().open("earth.bin"));}catch(java.io.IOException e){throw new IllegalStateException(e);}
  ctx=a;p=a.getSharedPreferences("orbita",0);
  power=a.getSystemService(PowerManager.class);sm=a.getSystemService(SensorManager.class);
  pen.setTypeface(Typeface.MONOSPACE);
 }
 final float[] matrix=new float[9],mag=new float[3],gravity=new float[3];
 long compassTime;
 float lastDeclLat=999,lastDeclLon;
 long declUntil;
 boolean vector;
 void direction(){
  int rot=ctx.getSystemService(WindowManager.class).getDefaultDisplay().getRotation();
  // Screen top in east/north/up coordinates. Near vertical use the back-facing axis.
  int i=(rot==0||rot==2)?1:0;
  float sign=(rot==1||rot==2)?-1:1;
  float east=matrix[i]*sign,north=matrix[3+i]*sign;
  if(matrix[6+i]*sign>.73f){east=-matrix[2];north=-matrix[5];}
  if(Math.hypot(east,north)<.18)return;
  float a=(float)Math.atan2(east,north);
  long now=SystemClock.elapsedRealtime();
  heading=now-compassTime>2500?a:heading+.17f*(float)Math.atan2(Math.sin(a-heading),Math.cos(a-heading));
  compassTime=now;
 }
 void updateAir(float la,float lo,boolean known,long now){
  if(!p.getBoolean("air",true))AirLink.clear("OFF");
  else if(!known)AirLink.clear("NO FIX");
  else AirLink.poll(p,la,lo,now);
  if(known&&(now>declUntil||Math.abs(lastDeclLat-la)+Math.abs(lastDeclLon-lo)>.03)){
   declination=(float)Math.toRadians(new GeomagneticField(la,lo,0,now).getDeclination());
   declUntil=now+86400000L;lastDeclLat=la;lastDeclLon=lo;
  }
  compass=known&&p.getBoolean("compass",true)&&compassTime>0&&SystemClock.elapsedRealtime()-compassTime<3500;
  airStatus=AirLink.status;
  Flight[] data=AirLink.traffic;
  int size=0;
  for(Flight f:data)if(now-f.at<=90000)size++;
  if(size==data.length)flights=data;
  else{
   flights=new Flight[size];int i=0;
   for(Flight f:data)if(now-f.at<=90000)flights[i++]=f;
   if(size==0)airStatus="STALE";
  }
  flightNow=now;
 }
 void listen(boolean on){
  if(!on)radioVisible=false;
  sm.unregisterListener(this);
  compassTime=0;vector=false;
  if(on){
   Sensor rv=sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
   if(rv!=null)vector=sm.registerListener(this,rv,50000);
  }
  if(on)for(int type:new int[]{1,5,2,6}){
   if(type==1&&vector)continue; Sensor s=sm.getDefaultSensor(type);if(s!=null)sm.registerListener(this,s,50000);
  }
  last=-5000;
 }
 public void onAccuracyChanged(Sensor s,int i){}
 public void onSensorChanged(SensorEvent e){
  if(e.sensor.getType()==Sensor.TYPE_ROTATION_VECTOR){
   if(e.accuracy!=SensorManager.SENSOR_STATUS_UNRELIABLE){SensorManager.getRotationMatrixFromVector(matrix,e.values);direction();}
   return;
  }
  if(!vector&&(e.sensor.getType()==1||e.sensor.getType()==2)){
   float[] filtered=e.sensor.getType()==1?gravity:mag;
   for(int i=0;i<3;i++)filtered[i]+=.3f*(e.values[i]-filtered[i]);
   if(SensorManager.getRotationMatrix(matrix,null,gravity,mag))direction();
  }
  if(e.sensor.getType()==6){pressure=e.values[0];return;}
  if(e.sensor.getType()==2){field=(float)Math.sqrt(e.values[0]*e.values[0]+e.values[1]*e.values[1]+e.values[2]*e.values[2]);return;}
  if(e.sensor.getType()==5){lux=e.values[0];return;}

 }
 String oldTle="";
 Scope.Sat satellite;
 long passRefresh,pathRefresh;
 volatile long passAt;
 volatile boolean predicting;
 float passLat,passLon;
 int prevCharge=-1;
 long lastRx,lastTx,lastNet;
 boolean storm;
 long lastSeismic;
 long rev=-1,refresh,dayRefresh;
 final HashSet<String> seenWire=new HashSet<>();
 long quiet;
 void wire(long now,float lat,float lon,boolean known){
  Radio.poll(ctx,p,lat,lon,known);
  band=p.getBoolean("band",true);
  wireTime=now;
  if(now>=dayRefresh){
   dayRefresh=now+600000;
   ArrayList<Wire.Item> events=new ArrayList<>();
   if(known&&Radio.active(p,13)){
    double la=Math.toRadians(lat),lo=Math.toRadians(lon);
    boolean up=false;
    for(int i=0;i<=1500;i+=2){
     double[] su=Scope.sun(now+i*60000L);
     boolean light=Math.sin(la)*Math.sin(su[0])+Math.cos(la)*Math.cos(su[0])*Math.cos(lo-su[1])>-.01454;
     if(i>0&&light!=up)events.add(new Wire.Item("SOL / "+(fix?source:"CITY"),light?Lang.text("Alba"):Lang.text("Tramonto"),Lang.text("STIMA LOCALE"),now+i*60000L,0));
     up=light;
    }
   }
   Radio.slots[26].rows=events;
  }
  if(rev==Radio.revision&&now<refresh)return;
  rev=Radio.revision;refresh=now+10000;
  int best=-1,target=-1;Wire.Item found=null;
  for(int n=6;n<14;n++){
   List<Wire.Item> rows=Radio.active(p,n)?Radio.collect(n,now):new ArrayList<>();
   if(n==13&&Radio.active(p,13)&&known&&passAt>now&&passAt<now+86400000L&&satOK){
    rows.add(new Wire.Item("ISS / SGP4",Lang.text("Passaggio ISS"),Lang.text("ELEVAZIONE > 10°"),passAt,0));
    rows.sort(Comparator.comparingLong(x->x.time));
   }
   pages[n]=rows;
   for(Wire.Item x:rows){
    if(x.level==0||now-x.time>1800000||x.time>now+300000)continue;
    String key=x.src+x.title+(n==7?x.stamp().substring(0,5):n==10?""+x.level:x.detail);
    if(!seenWire.add(key))continue;
    if(x.level>best){best=x.level;target=n;found=x;}
   }
  }
  bands();
  if(found!=null&&p.getBoolean("events",true)&&(now>quiet||best==3||best>priority)){
   priority=best;notice=found;noticeUntil=SystemClock.elapsedRealtime()+(best>=2?13500:5000);
   quiet=now+(best>=2?180000:60000);
   if(best>=2)change(target);
  }
 }
 void input(long now){
  Feeds.poll(ctx,p);
  android.net.ConnectivityManager cm=ctx.getSystemService(android.net.ConnectivityManager.class);
  boolean down=cm.getActiveNetwork()==null;
  if(down!=offline){offline=down;alert(down?"UPLINK LOST":"UPLINK RESTORED",-1);}
  if(clock.equals("00:00")&&sec.equals("00")&&SystemClock.elapsedRealtime()>=eventUntil)alert("REBOOT / POST",0);
  if(prevCharge>=0&&charging!=(prevCharge==1))alert(charging?"EXTERNAL POWER":"BATTERY MODE",5);
  prevCharge=charging?1:0;
  if(bat>=0&&bat<15&&!charging&&!low)alert("LOW POWER",5);
  low=bat>=0&&bat<15&&!charging;
  if(sky.equals(Lang.text("TEMPORALE"))&&!storm)alert("WX / STORM",4);
  storm=sky.equals(Lang.text("TEMPORALE"));
  if(battery==null||now-nextBattery>=0){
   battery=ctx.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));nextBattery=now+30000;
  }
  if(battery!=null){
   int v=battery.getIntExtra(BatteryManager.EXTRA_VOLTAGE,0),b=battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-999);
   voltage=v>0?v+" mV":"--";heat=b> -999?fmt(b/10f)+"°C":"--";
  }
  int current=ctx.getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
  amps=current==Integer.MIN_VALUE?"--":current/1000+" mA";
  android.app.ActivityManager.MemoryInfo info=new android.app.ActivityManager.MemoryInfo();
  ctx.getSystemService(android.app.ActivityManager.class).getMemoryInfo(info);
  memory=(int)(100-100*info.availMem/Math.max(1,info.totalMem));
  StatFs fs=new StatFs(Environment.getDataDirectory().getPath());
  storage=(int)(100-100*fs.getAvailableBytes()/Math.max(1,fs.getTotalBytes()));
  long rx=android.net.TrafficStats.getTotalRxBytes(),tx=android.net.TrafficStats.getTotalTxBytes();
  sample(now,rx,tx);
  uptime=SystemClock.elapsedRealtime()/60000;
  double[] solar=Scope.sun(now);sunLat=(float)solar[0];sunLon=(float)solar[1];
  boolean web=p.getBoolean("feeds",true);
  Scope.Quake[] qs=Feeds.events;
  eqN=0;
  if(web)for(Scope.Quake q:qs){
   if(!Scope.recent(q.at,24*Scope.HOUR))continue;
   if(eqN==0){region=q.area();eqTime=Scope.time(q.at);depth=Math.round(q.depth);}
   eq[eqN][0]=q.lat;eq[eqN][1]=q.lon;eq[eqN++][2]=q.mag;
   if(eqN==eq.length)break;
  }
  if(eqN>0&&eq[0][2]>=5.5&&qs[0].at>lastSeismic){
   if(lastSeismic!=0||Scope.recent(qs[0].at,30*Scope.MIN))alert("SEISMIC / M"+fmt(eq[0][2]),1);
   lastSeismic=qs[0].at;
  }
  Scope.Kp k=Feeds.kp;Scope.Wind sw=Feeds.wind;
  if(web&&k!=null&&Scope.recent(k.at,2*Scope.HOUR)){
   if(k.value>=5&&kp<5)alert("GEOMAG / Kp "+fmt(k.value),3);
   kp=k.value;levels=k.levels;solarTime=Scope.time(k.at);
  }else kp=-1;
  if(web&&sw!=null&&Scope.recent(sw.at,2*Scope.HOUR)){speed=sw.speed;density=sw.density;}else speed=-1;
  Feeds.Rain ra=Feeds.rain;
  if(ra!=null&&ra.center.equals(Fix.key(p))&&Scope.recent(ra.at,90*Scope.MIN)&&p.getBoolean("web",true)&&p.getBoolean("rain",true)){
   rainTime=Scope.time(ra.at);precip=ra.grid;
  }else precip=null;
  float obsLat=fix?latitude:p.getFloat("wxLat",42.24f), obsLon=fix?lng:p.getFloat("wxLon",12.35f);
  boolean known=fix||p.getString("city","Nepi").equalsIgnoreCase("Nepi")||Fix.key(p).equals(p.getString("wxKey",""));
  if(!fix&&p.getString("city","Nepi").equalsIgnoreCase("Nepi")){obsLat=42.24f;obsLon=12.35f;}
  wire(now,obsLat,obsLon,known);
  updateAir(obsLat,obsLon,known,now);
  range=(float)(156.54*Math.cos(obsLat*Scope.D));
  String tle=Feeds.tle;
  satOK=false;
  try{
   if(tle!=null&&!tle.equals(oldTle)){satellite=new Scope.Sat(tle);oldTle=tle;pathRefresh=passRefresh=0;}
   if(satellite==null||Math.abs(now-satellite.epoch)>7*24*Scope.HOUR)return;
   double[] r=satellite.pos(now);
   satLat=(float)(r[0]/Scope.D);satLon=(float)(r[1]/Scope.D);alt=(int)Math.round(r[2]);velocity=(int)Math.round(r[3]);
   if(now>=pathRefresh){
    for(int i=0;i<track.length;i++){
     double[] q=satellite.pos(now+(i-48)*60000L);track[i][0]=(float)q[0];track[i][1]=(float)q[1];
    }
    pathRefresh=now+30000;
   }
   satOK=true;
   boolean overhead=known&&satellite.elevation(r,obsLat*Scope.D,obsLon*Scope.D)>=10;
   if(overhead&&!passing)alert("ISS / AOS",2);
   passing=overhead;
   if(known&&!predicting&&(now>passRefresh||Math.abs(obsLat-passLat)+Math.abs(obsLon-passLon)>.1f)){
    predicting=true;passRefresh=now+5*Scope.MIN;passLat=obsLat;passLon=obsLon;
    double la=obsLat*Scope.D,lo=obsLon*Scope.D;
    Feeds.pool.execute(()->{try{passAt=new Scope.Sat(tle).pass(now,la,lo);}catch(Exception ex){passAt=0;}finally{predicting=false;}});
   }
   long dt=(passAt-now)/1000;
   pass=overhead?"IN RANGE":known&&dt>0?String.format(Locale.US,"-%02d:%02d:%02d",dt/3600,dt/60%60,dt%60):"--:--:--";
  }catch(Exception ignored){satOK=false;}
 }
 Intent battery;long nextBattery;
 String positionKey="";long displayedFix;
 void data(){
  if((ctx instanceof Home||ctx instanceof Main)&&Fix.clients.contains(ctx))Updates.check(ctx,false);
  if((ctx instanceof Home||ctx instanceof Main)&&Fix.clients.contains(ctx))Lan.instance.tick(ctx,SystemClock.elapsedRealtime());
  titles[0]=Lang.text("NAV / TERRA");
  Date now=new Date();
  clock=new SimpleDateFormat("HH:mm",Locale.US).format(now);
  sec=new SimpleDateFormat("ss",Locale.US).format(now);
  date=new SimpleDateFormat("EEE dd MMM yyyy",Lang.locale()).format(now).toUpperCase(Lang.locale());
  BatteryManager bm=ctx.getSystemService(BatteryManager.class);
  bat=bm.getIntProperty(4);charging=bm.isCharging();
  if(p.getBoolean("gps",false)&&!Fix.allowed(ctx))Fix.disable(ctx);
  fix=Fix.valid(p);
  latitude=p.getFloat("lat",0);lng=p.getFloat("lon",0);
  source=p.getString("provider","GPS");
  coords=String.format(Locale.US,"%.2f%s %.2f%s",Math.abs(latitude),latitude<0?"S":"N",Math.abs(lng),lng<0?"W":"E");
  fixTime=new SimpleDateFormat("HH:mm",Locale.US).format(new Date(p.getLong("fix",0)));
  String locationKey=Fix.key(p);
  if(!positionKey.equals(locationKey)){
   positionKey=locationKey;dayRefresh=passRefresh=refresh=0;passAt=0;rev=-1;
  }
  long currentFix=fix?p.getLong("fix",0):0;
  if(currentFix!=displayedFix&&currentFix!=0&&page==0){
   start=SystemClock.elapsedRealtime();elapsed=0;
  }
  displayedFix=currentFix;radioTick();
  if(ctx instanceof Home||ctx instanceof Main)Steps.live.tick(ctx);
  Weather.update(p);
  city=fix?source+" / LOCAL":p.getString("city","Nepi").toUpperCase(Lang.locale());
  if(fix&&p.getBoolean("townOpt",false)&&locationKey.equals(p.getString("townKey55","")))city=p.getString("town55",city).toUpperCase(Lang.locale());
  if(!fix)city="CITY "+city;
  boolean online=p.getBoolean("web",true);
  long when=p.getLong("time",0);
  boolean has=online&&Fix.key(p).equalsIgnoreCase(p.getString("place",""))&&now.getTime()-when<21600000;

  sky=has?Lang.text(p.getString("sky","")):online?Lang.text("ATTESA DATI"):"OFFLINE";
  temp=has?p.getString("temp",""):"--°C";
  wind=has?p.getString("wind",""):"-- KM/H";
  hum=has?p.getInt("hum",0)+"%":"--%";
  input(now.getTime());
  stamp=has?new SimpleDateFormat("HH:mm",Locale.US).format(new Date(when)):"--:--";
 }
 void ink(int color,float width){pen.setColor(color);pen.setStyle(width>0?Paint.Style.STROKE:Paint.Style.FILL);pen.setStrokeWidth(width);}
 void line(float a,float b,float d,float e,int col){ink(col,.8f);c.drawLine(a,b,d,e,pen);}
 void box(float a,float b,float w,float h,int col){ink(col,0);c.drawRect(a,b,a+w,b+h,pen);}
 void dot(float a,float b,float r,int col){ink(col,0);c.drawCircle(a,b,r,pen);}
 void ring(float a,float b,float r,int col){ink(col,.7f);c.drawCircle(a,b,r,pen);}
 void label(String s,float a,float b,float size,int color){
  ink(color,0);pen.setTextSize(size);pen.setFakeBoldText(size>=12);
  pen.setTextAlign(a<0?Paint.Align.RIGHT:Paint.Align.LEFT);c.drawText(s,Math.abs(a),b,pen);
 }
 float sin(double v){return (float)Math.sin(v);}
 float cos(double v){return (float)Math.cos(v);}
 void frame(float w,float h,String title){
  line(0,0,w,0,dim);line(0,0,0,9,green);line(w-1,0,w-1,9,green);
  box(0,2,title.length()*5.55f+13,12,green);
  label(title,5,11,9,0xff03110a);
  for(int j=0;j<7;j++)box(w-5-j*4,4,2,7,j==((int)(t*6)%7)?orange:dim);
  line(w-9,h-1,w,h-1,green);line(w-1,h-6,w-1,h,green);
  line(0,h-1,7,h-1,dim);
 }
 void draw(Canvas canvas,int width,int height){
  c=canvas;long ms=SystemClock.elapsedRealtime();
  if(start<0){start=ms;page=p.getInt("channel",0);}
  if(channel!=p.getInt("channel",0)){channel=p.getInt("channel",0);change(channel);}
  elapsed=(ms-start)/1000f;
  if(elapsed>=36&&p.getBoolean("rotate",true)){
   int q=nextPage();while(q>=6&&q<14&&(pages[q].isEmpty()||!p.getBoolean("wire"+q,true)))q=(q+1)%14;
   change(q);
  }
  if(ms/1000!=last/1000||ms-last>750){data();last=ms;}
  t=(ms%86400000)/1000f;age=(ms-ping)/1000f;
  int theme=p.getInt("theme",0);
  green=new int[]{0xff64ffac,0xffffb554,0xff64dbff}[theme];
  orange=theme==1?0xff94ffdb:0xffff885a;
  white=new int[]{0xffc2ffdb,0xffffe7b6,0xffcef7ff}[theme];
  if((priority==3&&noticeUntil>ms)||low){green=0xffff6154;white=0xffffcabb;}
  dim=green&0xffffff|0x50000000;
  c.drawColor(0xff020908);
  layout(width,height);
  if(p.getBoolean("glitch",true)){
   float pulse=t%8.7f;
   if(pulse<.15f||(kp>=5&&t%3.1f<.11f)||t%13.17f<.08f){
    rng.setSeed((long)(t*19));
    float off=width*.015f;
    float cut=height*(.18f+.62f*rng.nextFloat());
    c.save();c.clipRect(0,cut,width,cut+height*.032f);
    box(0,0,width,height,0xff020908);c.translate(off,0);layout(width,height);c.restore();
    for(int j=0;j<17;j++)box(width*rng.nextFloat(),cut+height*.047f*rng.nextFloat(),width*rng.nextFloat()*.21f,1+j%3,dim);
   }
   float v=height*((t*.095f)%1);
   for(int i=1;i<13;i++)box(0,v-i*height*.004f,width,height*.004f,green&0xffffff|((14-i)<<24));
  }
  if(scan==null||scan.length<height+4)scan=new float[height+4];
  int count=0;
  for(int i=1;i<height;i+=4){scan[count++]=0;scan[count++]=i;scan[count++]=width;scan[count++]=i;}
  ink(0x63000000,.92f);c.drawLines(scan,0,count,pen);
  int shade=p.getInt("shade",15);
  if(p.getBoolean("light",true)&&lux>=0)shade+=Math.round(17*Math.max(0,1-lux/40));
  box(0,0,width,height,shade*255/100<<24);
 }
 void layout(int width,int height){
  c.save();
  float ratio=(float)width/Math.max(1,height);
  if((ctx instanceof Home && ((Home)ctx).flip)||(ratio>.74f&&ratio<1.34f&&Math.max(width,height)<1150)){
   float k=Math.min(width/360f,height/265f);
   c.scale(k,k);
   float cw=width/k-16,ch=height/k;
   c.translate(8,4);
   float side=(cw-8)/2;
   module(0,0,side,74,0);module(side+8,0,side,74,2);
   module(0,79,cw,ch-87,3);
   c.restore();return;
  }
  boolean wide=width>height*1.14;
  float scale=wide?Math.min(width/660f,height/428f):Math.min(width/360f,height/716f);
  c.scale(scale,scale);
  float W=width/scale,H=height/scale;
  for(float i=0;i<W;i+=16)line(i,0,i,H,0x0e80ffce);
  for(float i=0;i<H;i+=16)line(0,i,W,i,0x0e80ffce);
  boolean tall=height>width*1.55f;
  float w=Math.min(W-20,wide?820:416),h=tall?H-(band?32:0)-22:Math.min(H*.9f-(band?32:0),wide?440:780);
  c.translate((W-w)/2,(H-h-(band?32:0))*.5f);
  ticker(w,h+2);
  label("ORBITA-83",0,11,14,white);
  boolean active=SystemClock.elapsedRealtime()<noticeUntil;
  String marker=active?Wire.labels[priority]+" / "+notice.src:SystemClock.elapsedRealtime()<eventUntil?event:"// "+(page+1)+"  "+bytes[(int)(t*3)&63];
  if(!active&&(ctx instanceof Home||ctx instanceof Main)){
   String version=Updates.available(ctx);
   if(!version.isEmpty())marker="UPDATE "+version+" > CFG";
  }
  label(clipText(marker,21),90,10,10,active?code(priority):SystemClock.elapsedRealtime()<eventUntil?orange:green);
  label(offline?"LINK OFF":"RX  "+bytes[(int)(t*9)&63],-w,10,10,orange);
  for(int i=0;i<15;i++)box(w-56-i*3,2,1.8f,9,i%4==0?orange:dim);
  line(0,17,w,17,dim);
  c.translate(0,24);
  h-=24;
  if(wide){
   float a=w*.263f,b=w-2*a-16;
   module(0,0,a,90,0);module(0,98,a,(h-114)*.55f,1);
   module(0,106+(h-114)*.55f,a,h-106-(h-114)*.55f,2);
   module(a+8,0,b,h-56,3);module(a+8,h-50,b,50,5);
   module(w-a,0,a,h*.52f,4);module(w-a,h*.52f+8,a,h*.48f-8,6);
  }else{
   float a=(w-8)/2,b=Math.min(137,h*.214f),term=Math.max(72,h*.205f);
   float extra=h>615?68:54;
   float g=h-b-term-98-extra;
   module(0,0,a,74,0);module(a+8,0,a,74,2);
   module(0,80,w,g,3);
   module(0,86+g,a,b,4);module(a+8,86+g,a,b,1);
   module(0,92+g+b,w,term,6);
   module(0,h-extra,w,extra,5);
  }
  c.restore();
 }
 void module(float left,float top,float w,float h,int id){
  c.save();c.translate(left,top);c.clipRect(-1,-1,w+2,h+2);
  frame(w,h,new String[]{"RTC:00","WX / DATA","DC BUS",titles[page],"AIR / 100 KM","NET / IO","SYSLOG > TTY01"}[id]);
  if(id==6)shell(w,h);
  else if(id==0){
   label(clock,8,51,37,white);label(sec,-w+9,50,18,orange);
   label(date,10,66,10,green);if(h>=90)label("CLOCK   /   SYNC",10,82,9,green);
  }else if(id==2){
   label(bat<0?"--":bat+"%",9,46,24,white);
   label(charging?"CHARGE":"BATT",-w+9,44,10,charging?orange:green);
   for(int i=0;i<24;i++)box(9+i*(w-17)/24,54,(w-17)/24-2,11,i*100<bat*24?(bat<=20?orange:green):dim);
   if(h>84)label(power.isPowerSaveMode()?"ECO MODE":"DC  /  INTERNAL",9,81,9,green);
  }else if(id==1){
   float q=(h-20)/100;
   marquee(city,9,18+16*q,w-52,11,white);label(stamp,-w+9,18+16*q,9,orange);
   label(temp,8,18+45*q,Math.min(24,23*q),white);label(sky,-w+9,18+43*q,9,green);
   line(9,18+53*q,w-9,18+53*q,dim);
   label("WIND",9,18+67*q,9,green);label(wind,-w+9,18+67*q,10,white);
   label("RH",9,18+81*q,9,green);label(hum,-w+9,18+81*q,10,white);
   label("LIGHT",9,18+95*q,9,green);label(lux<0?"--":Math.round(lux)+" LX",-w+9,18+95*q,10,white);
  }else if(id==3)scope(w,h);
  else if(id==4)radar(w,h);
  else if(h>46)traffic(w,h);
  c.restore();
 }
 String fmt(float n){return Float.toString(Math.round(n*10)/10f);}
 void radar(float w,float h){
  float r=Math.min(w*.247f,(h-37)*.47f);
  float cx=w*.273f,cy=(h+16)/2;
  float zero=compass?heading+declination:0;
  float n=compass?-heading:0;
  c.save();c.translate(cx,cy);
  for(int j=1;j<=3;j++)ring(0,0,r*j/3,j==3?green:dim);
  for(int i=0;i<24;i++){
   float b=n+i*.2617994f;
   line(sin(b)*r,-cos(b)*r,sin(b)*r*.9f,-cos(b)*r*.9f,i%6==0?green:dim);
  }
  float ex=r*sin(n),ny=-r*cos(n);
  line(-ex,-ny,ex,ny,dim);line(-ny,ex,ny,-ex,dim);
  label("N",ex*1.03f-2.5f,ny*1.03f+3,9,orange);
  for(int i=0;i<20;i++){ink(green&0xffffff|((20-i)*3<<24),0);c.drawArc(-r,-r,r,r,t*74-i*2,-2.1f,true,pen);}
  line(0,0,r*cos(t*1.291544),r*sin(t*1.291544),green);
  dot(0,0,1.7f,white);
  int index=flights.length==0||t%12>=9?-1:((int)(t/12))%flights.length;
  for(int i=0;i<flights.length;i++){
   Flight f=flights[i];
   float b=f.bearing-zero,u=r*f.km*.01f*sin(b),v=-r*f.km*.01f*cos(b);
   if(Float.isFinite(f.track))line(u,v,u-4*sin(f.track-zero),v+4*cos(f.track-zero),green);
   dot(u,v,1.45f,white);
  }
  Flight pick=index<0?null:flights[index];
  if(pick!=null){
   float b=pick.bearing-zero,u=r*pick.km*.01f*sin(b),v=-r*pick.km*.01f*cos(b);
   line(0,0,u,v,orange);ring(u,v,4.7f+sin(t*4),orange);dot(u,v,2,orange);
  }
  c.restore();
  float xx=w*.552f,dy=Math.min(16,(h-19)/6),yy=19+dy*.72f;
  label((compass?"MAG":"TRUE")+"  "+(fix?source:"CITY"),xx,yy,8.5f,green);
  if(pick!=null){
   label(pick.id,xx,yy+dy,11,orange);
   label(pick.alt,xx,yy+2*dy,10,white);
   label(pick.speed,xx,yy+3*dy,10,white);
   label(fmt(pick.km)+" KM",xx,yy+4*dy,9,green);
   label("AGE "+Math.max(0,(flightNow-pick.at)/1000)+" S",xx,yy+5*dy,8.5f,green);
  }else{
   label(airStatus,xx,yy+dy*1.4f,10,orange);
   label("AC "+flights.length,xx,yy+dy*2.7f,10,white);
   label("R 100 KM",xx,yy+dy*4,9,green);
   label("adsb.lol",xx,yy+dy*5,9,white);
  }
 }
 int code(int n){return n==3?0xffff5948:n==2?orange:n==1?0xff67d5ff:green;}
 String clipText(String s,int n){return s.length()>n?s.substring(0,Math.max(1,n-2))+"..":s;}
 void wrap(String str,float x,float y,float width,float fs,int maxRows,int color){
  int len=Math.max(3,(int)(width/(fs*.615f)));
  for(int j=0;j<maxRows&&!str.isEmpty();j++){
   int end=Math.min(len,str.length());
   if(end<str.length()&&j<maxRows-1){
    int space=str.lastIndexOf(' ',end);if(space>len/3)end=space;
   }
   label(j==maxRows-1?clipText(str,len):str.substring(0,end),x,y+j*fs*1.25f,fs,color);
   str=str.substring(end).trim();
  }
 }
 String remain(long at){
  long secs=Math.max(0,(at-wireTime)/1000);
  return String.format(Locale.US,"%s%02d:%02d:%02d",secs>=86400?secs/86400+"D ":"",secs/3600%24,secs/60%60,secs%60);
 }
 void dashboard(float w,float h){
  Wire.Item x=focus();
  if(x==null){
   label(">> "+titles[page],10,40,12,white);
   if(page==7&&!p.getString(Markets.KEY,"").isEmpty()){
    label(p.getString(Markets.KEY,"")+" / "+(offline?"OFFLINE":Radio.slots[7].failed?"NO OHLC DATA":"LOADING"),10,62,11,orange);
   }else label(offline?"UPLINK LOST":Lang.text("ATTESA DATI"),10,62,11,orange);
   for(int j=0;j<24;j++)box(9+j*6,76,4,8,j==((int)(t*8)%24)?green:dim);
   return;
  }
  List<Wire.Item> items=pages[page];int index=items.indexOf(x);
  label(page==7&&x.open!=null?(Radio.slots[7].failed?"OHLC / CACHE":"OHLC / 1D"):x.src,9,30,10,orange);label(x.stamp(),-w+8,30,10,green);
  if(page==7){marketPanel(w,h,x);return;}
  if(page==8){mapEvents(w,h,x,items);return;}
  if(page==13){
   label("T- "+remain(x.time),8,57,Math.min(23,w/13),white);
   wrap(x.title,9,76,w-18,12,2,green);
   label(clipText(x.detail,32),9,109,9,orange);
  }else if(page==10){
   float yy=49;
   for(int j=0;j<Math.min(items.size(),(int)((h-40)/22));j++){
    Wire.Item z=items.get((index+j)%items.size());
    box(9,yy-7,5,6,code(z.level));
    label(clipText(z.title,23),20,yy,10,white);
    label(z.src,-w+8,yy,8,green);
    label(clipText(z.detail,(int)((w-20)/5.5f)),20,yy+10,9,code(z.level));yy+=22;
   }
   return;
  }else{
   int n=h>210?4:3;
   float fs=h>210?14:11;
   int chars=Math.min(x.title.length(),(int)((elapsed%9)*53)+3);
   String printed=x.title.substring(0,chars);
   wrap(printed+(chars<x.title.length()?"_":""),9,49,w-18,fs,n,white);
   if(!x.detail.isEmpty())label(clipText(x.detail,(int)((w-18)/5.6f)),9,49+fs*n*1.25f,9,orange);
   if(page==9&&h>211){
    for(int j=0;j<50;j++){float a=(w-20)/50;box(9+j*a,140,a*.6f,2+8*Math.abs(sin(j*.71+t*2)),dim);}
   }
  }
  float yy=page==13?119:h>210?(page==9?161:139):104;
  line(9,yy,w-9,yy,dim);
  for(int j=1;j<items.size()&&yy+16<h-12;j++){
   yy+=16;Wire.Item z=items.get((index+j)%items.size());
   label(page==13?z.stamp().substring(0,5):clipText(z.src,8),9,yy,9,code(z.level));
   label(clipText(z.title,(int)((w-68)/5.7f)),58,yy,9,green);
  }
  label(Wire.labels[x.level]+" / "+(index+1)+" OF "+items.size(),9,h-5,8,code(x.level));
 }
 void marketPanel(float w,float h,Wire.Item x){
  label(x.title,9,48,13,white);label(x.symbol.equals("SPREAD")?Lang.text("MEDIA MESE"):Lang.text("1 MESE"),-w+9,47,9,green);
  label(x.detail,9,64,11,x.delta<0?orange:white);
  float bot=h-20;double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
  int count=x.close.length;
  for(int j=0;j<count;j++){
   double a=x.lo==null?x.close[j]:x.lo[j],b=x.hi==null?x.close[j]:x.hi[j];
   if(Double.isFinite(a)&&Double.isFinite(b)){min=Math.min(a,min);max=Math.max(b,max);}
  }
  if(!Double.isFinite(min)||count<2)return;
  double scale=(bot-75)/Math.max(.000001,max-min);
  for(int j=0;j<5;j++)line(9,75+(bot-75)*j/4,w-9,75+(bot-75)*j/4,dim);
  float gap=(w-18)/count;
  for(int i=0;i<count;i++){
   if(!Double.isFinite(x.close[i]))continue;
   float u=9+(i+.5f)*gap,v=bot-(float)((x.close[i]-min)*scale);
   if(x.open!=null&&Double.isFinite(x.open[i]+x.lo[i]+x.hi[i])){
    float o=bot-(float)((x.open[i]-min)*scale);int col=o<=v?orange:green;
    line(u,bot-(float)((x.hi[i]-min)*scale),u,bot-(float)((x.lo[i]-min)*scale),col);
    box(u-gap*.27f,Math.min(o,v),gap*.54f,Math.max(1,Math.abs(v-o)),col);
   }else if(i>0&&Double.isFinite(x.close[i-1]))line(u-gap,bot-(float)((x.close[i-1]-min)*scale),u,v,green);
  }
  String foot=x.symbol.equals("SPREAD")?Lang.text("IT - DE / PB"):Lang.text("DATI DIFFERITI");
  if(x.unit.equals("USD"))for(Wire.Item q:pages[7])if(q.symbol.equals("EURUSD=X")&&q.value>0)foot="~"+Wire.fmt(x.value/q.value,2)+Lang.text(" EUR / DIFF.");
  label(foot,9,h-6,9,green);
  label(x.symbol,-w+9,h-6,9,orange);
 }
 void mapEvents(float w,float h,Wire.Item focus,List<Wire.Item> all){
  float r=Math.min(w*.21f,(h-51)*.45f),cx=r+9,cy=(h+26)/2;
  float lat=focus.lat*.017453293f,lon=focus.lon*.017453293f+.9f*(1-smooth(elapsed%9/2));
  float st=sin(lat),ct=cos(lat),sn=sin(lon),cs=cos(lon);
  ring(cx,cy,r,green);ring(cx,cy,r*.7f,dim);
  path.reset();boolean start=true;
  for(int i=0;i<earth.length;i+=4){
   float a=earth[i],b=earth[i+1],d=earth[i+2],z=d*cs+a*sn;
   if(earth[i+3]==2)break;
   if(z*ct+b*st<0){start=true;continue;}
   float u=cx+r*(a*cs-d*sn),v=cy+r*(z*st-b*ct);
   if(start||earth[i+3]==1)path.moveTo(u,v);else path.lineTo(u,v);start=false;
  }
  ink(green,.65f);c.drawPath(path,pen);
  for(Wire.Item q:all){
   float a=q.lat*.017453293f,b=q.lon*.017453293f-lon;
   if(cos(a)*cos(b)*ct+sin(a)*st<0)continue;
   float u=cx+r*cos(a)*sin(b),v=cy+r*(cos(a)*cos(b)*st-sin(a)*ct);
   dot(u,v,2,code(q.level));if(q==focus)ring(u,v,4+10*(t%1),orange);
  }
  float left=cx+r+10;
  label(Wire.labels[focus.level],left,48,11,code(focus.level));
  wrap(focus.title,left,65,w-left-6,10,Math.max(2,(int)((h-74)/13)),white);
  label(fmt(focus.lat)+" / "+fmt(focus.lon),left,h-7,9,orange);
 }
 void marquee(String value,float x,float y,float width,float size,int color){
  pen.setTextSize(size);pen.setFakeBoldText(size>=12);
  float excess=pen.measureText(value)-width;
  if(excess<=0){label(value,x,y,size,color);return;}
  c.save();c.clipRect(x,y-size-2,x+width,y+4);
  c.translate(x-Telemetry.shift(excess,t),0);
  label(value,0,y,size,color);c.restore();
 }
 void wlan(float w,float h){
  Lan l=Lan.instance;
  if(!(ctx instanceof Home||ctx instanceof Main)||l.locked(ctx)){
   label("WLAN / PRIVATE",9,39,12,orange);return;
  }
  if(l.id.isEmpty()){label(l.state,9,38,12,orange);label("WI-FI / NO LINK",9,59,10,green);return;}
  marquee(l.ssid,9,35,w-111,14,white);
  int ch=Telemetry.channel(l.freq);
  label("CH "+(ch<0?"--":ch),-w+9,34,12,orange);
  label("AP  "+l.ap,9,52,10,green);
  label(l.freq>0?l.freq+" MHz":"-- MHz",-w+9,52,10,white);
  int bars=Math.min(16,Math.max(0,(l.rssi+100)/4));
  for(int j=0;j<16;j++)box(9+j*5,62,3,7,j<bars?(bars<5?orange:green):dim);
  label(l.rssi<=-127?"-- dBm":l.rssi+" dBm",96,69,10,white);
  label(l.rate>0?l.rate+" Mb/s":"-- Mb/s",-w+9,69,10,green);
  line(9,77,w-9,77,dim);
  Map<String,String> list=l.active!=null?l.active.found:l.hosts;
  label("LAN / "+list.size()+" HOST",9,91,10,green);
  long seconds=(SystemClock.elapsedRealtime()-l.stamp)/1000;
  label(l.state+(l.stamp>0&&l.active==null?"  "+seconds+" s":""),-w+9,91,10,orange);
  if(list.isEmpty()){
   label(l.active!=null?"> LISTENING ...":l.state.equals("OFF")?"DISCOVERY OFF":"NO HOST DATA",9,113,11,white);return;
  }
  int rows=Math.max(1,(int)((h-99)/18)),first=((int)(elapsed/8)%((list.size()+rows-1)/rows))*rows,i=0;
  for(Map.Entry<String,String> e:list.entrySet()){
   int row=i++-first;if(row<0||row>=rows)continue;
   float y=109+row*18;
   dot(11,y-3,2,green);
   marquee(e.getKey(),19,y,w*.41f-24,10,green);
   marquee(e.getValue(),w*.42f,y,w*.58f-10,10,white);
  }
 }
 Propagation.Sample sampleHF;
 String hfKey="";
 long cellAlert;
 boolean radioVisible;
 void radioTick(){
  radioVisible=(ctx instanceof Home||ctx instanceof Main)&&Fix.clients.contains(ctx)&&!Lan.instance.locked(ctx);
  if(!radioVisible)return;
  long now=SystemClock.elapsedRealtime();
  CellRF rf=CellRF.live;
  if(p.getBoolean("cell60",true)){
   rf.poll(ctx,page==16);
   if(rf.trace.changed>cellAlert&&now-rf.trace.changed<6000){
    cellAlert=rf.trace.changed;alert("CELL / CHANGE",-1);
   }
  }else rf.clear("OFF");
  if(!p.getBoolean("hf60",true))return;
  if(page==15||p.getBoolean("rotate",true))Propagation.update(now);
  Propagation d=Propagation.latest;
  String key=Fix.key(p);
  if(d!=null&&(sampleHF==null||sampleHF.data!=d||!key.equals(hfKey))){
   hfKey=key;sampleHF=new Propagation.Sample(d,fix,latitude,lng);
  }
 }
 String val(int x){return SignalTrace.value(x);}
 void cellPanel(float w,float h){
  CellRF rf=CellRF.live;CellRF.Sample s=rf.current;
  if(!radioVisible||!p.getBoolean("cell60",true)||s==null){
   label(!radioVisible?"CELL / PRIVATE":!p.getBoolean("cell60",true)?"CELL / OFF":rf.status,10,42,12,orange);
   if(radioVisible&&p.getBoolean("cell60",true)&&!Fix.fine(ctx)&&CellRF.available(ctx))label("CFG > CELL / RF",10,62,10,green);
   return;
  }
  long age=Math.max(0,(SystemClock.elapsedRealtime()-s.at)/1000);
  label(s.type,9,34,13,white);marquee("BAND "+s.band,65,34,w-169,10,green);
  label((age>45?"STALE ":"AGE ")+age+" s",-w+8,34,10,age>45?orange:green);
  label("PCI "+val(s.pci),9,51,10,green);
  label((s.type.equals("LTE")?"EARFCN ":"NR-ARFCN ")+val(s.channel),-w+8,51,10,white);
  float top=62,bottom=h-46;
  for(int j=0;j<=4;j++){
   float y=top+(bottom-top)*j/4;line(34,y,w-9,y,dim);
   if(j%2==0)label(""+(-60-j*20),6,y+3,8,green);
  }
  for(int j=0;j<=8;j++){float x=34+(w-43)*j/8;line(x,top,x,bottom,dim);}
  int n=Math.min(rf.trace.count,rf.trace.history.length);float x0=0,y0=0;
  for(int i=0;i<n;i++){
   int power=rf.trace.history[(rf.trace.count-n+i)%rf.trace.history.length];
   float x=w-9-(n-1-i)*(w-43)/47f,y=top+(bottom-top)*Math.max(0,Math.min(1,(-power-60)/80f));
   if(i>0)line(x0,y0,x,y,green);x0=x;y0=y;
   if(i==n-1)dot(x,y,2.4f,orange);
  }
  if(n==0)label("RSRP / NO DATA",44,(top+bottom)/2,9,orange);
  for(int i=0;i<3;i++){
   float x=9+i*w/3;
   label(i==0?"RSRP":i==1?"RSRQ":s.type.equals("LTE")?"RSSNR":"SS-SINR",x,h-27,9,green);
   label(val(i==0?s.power:i==1?s.quality:s.noise)+(i==0?" dBm":" dB"),x,h-9,12,i==0?white:orange);
  }
 }
 void propagation(float w,float h){
  Propagation.Sample a=sampleHF;
  if(!radioVisible||!p.getBoolean("hf60",true)||a==null||a.show.isEmpty()||System.currentTimeMillis()-a.data.at>900000){
   label("WSPR.LIVE / "+(!radioVisible?"PRIVATE":!p.getBoolean("hf60",true)?"OFF":Propagation.status),10,41,12,orange);
   label("HF RECEPTION REPORTS   /   10 MIN",10,63,10,green);return;
  }
  Propagation d=a.data;
  int index=(int)(elapsed/6)%a.show.size();
  Propagation.Route f=a.show.get(index);
  double al=Math.toRadians(f.lat),bl=Math.toRadians(f.ty),aa=Math.toRadians(f.lon),bb=Math.toRadians(f.tx);
  float lon=(float)Math.atan2(cos(al)*sin(aa)+cos(bl)*sin(bb),cos(al)*cos(aa)+cos(bl)*cos(bb));
  float lat=(float)Math.atan2(sin(al)+sin(bl),cos(al)*cos(aa-lon)+cos(bl)*cos(bb-lon));
  lon+=.12f*sin(elapsed*1.0472);
  float st=sin(lat),ct=cos(lat),sn=sin(lon),cs=cos(lon);
  float r=Math.min(w*.212f,(h-57)*.44f),cx=w*.237f,cy=(h+16)/2;
  ring(cx,cy,r,green);ring(cx,cy,r+3,dim);ring(cx,cy,r*.7f,dim);
  line(cx-r,cy,cx+r,cy,dim);line(cx,cy-r,cx,cy+r,dim);
  path.reset();boolean start=true;
  for(int i=0;i<earth.length;i+=4){
   float x=earth[i],y=earth[i+1],z=earth[i+2],z0=z*cs+x*sn;
   if(earth[i+3]==2)break;
   if(z0*ct+y*st<0){start=true;continue;}
   float u=cx+r*(x*cs-z*sn),v=cy+r*(z0*st-y*ct);
   if(start||earth[i+3]==1)path.moveTo(u,v);else path.lineTo(u,v);start=false;
  }
  ink(0xaa45bf88,.7f);c.drawPath(path,pen);
  for(int i=1;i<=a.show.size();i++){
   Propagation.Route q=a.show.get((index+i)%a.show.size());
   float u=0,v=0;
   for(int k=0;k<2;k++){
    double la=Math.toRadians(k==0?q.ty:q.lat),lo=Math.toRadians(k==0?q.tx:q.lon)-lon;
    float z=cos(la)*cos(lo);
    if(z*ct+sin(la)*st<0)break;
    float x=cx+r*cos(la)*sin(lo),y=cy+r*(z*st-sin(la)*ct);
    if(k==0){u=x;v=y;continue;}
    float mx=(u+x)*.5f+(y-v)*.26f,my=(y+v)*.5f-(x-u)*.26f;
    boolean active=q==f;
    path.reset();path.moveTo(u,v);path.quadTo(mx,my,x,y);
    ink(active?orange:0x765dffb5,active?1.4f:.7f);c.drawPath(path,pen);
    dot(u,v,active?2.3f:1,green);dot(x,y,active?2.5f:1,active?orange:green);
    if(active){
     float b=elapsed*.5f%1,g=1-b;dot(g*g*u+2*g*b*mx+b*b*x,g*g*v+2*g*b*my+b*b*y,2.1f,white);
     ring(x,y,3+t%1*6,orange);
    }
   }
  }
  float left=w*.49f;
  label("WSPR.LIVE / 10 MIN",8,30,9,green);
  label(d.total+" RX   MAX "+d.routes.get(0).km+" KM",-w+8,30,9,white);
  float gap=(h-62)/7;
  if(f!=lastRoute){lastRoute=f;txText="TX "+f.from+"  "+Propagation.region(f.from);rxText="RX "+f.to+"  "+Propagation.region(f.to);
   freqText=String.format(Locale.US,"%.4f MHz",f.hz/1e6);}
  marquee(txText,left,34+gap,w-left-8,11,green);
  marquee(rxText,left,34+2*gap,w-left-8,11,white);
  label(freqText,left,34+3*gap,10,green);
  label(f.snr+" dB",-w+8,34+3*gap,9,orange);
  label(f.km+" KM  /  "+Propagation.meters[f.band]+"m",left,34+4*gap,12,orange);
  label("TOP "+Propagation.meters[d.top]+"m   "+d.counts[d.top]+" RX",left,34+5*gap,10,white);
  float bw=(w-left-9)/9;
  for(int i=0;i<9;i++){
   float bar=gap*.9f*d.counts[i]/d.counts[d.top];
   box(left+i*bw,34+6.2f*gap-bar,bw-3,bar,i==d.top?orange:green);
   label(""+Propagation.meters[i],left+i*bw,34+6.2f*gap+9,8,green);
  }
  label(fix?"RX <150 KM  "+a.near:"LOCAL / NO FIX",8,h-7,9,f==a.local?orange:green);
  label(("OFFLINE".equals(Propagation.status)?"CACHE ":"")+"SPOT "+Math.max(0,(System.currentTimeMillis()-f.when)/60000)+" MIN",-w+8,h-7,9,white);
 }
 Propagation.Route lastRoute;
 String txText,rxText,freqText;
 void scope(float w,float h){
  if(page==15)propagation(w,h);
  else if(page==16)cellPanel(w,h);
  else if(page==14)wlan(w,h);
  else if(page>=6)dashboard(w,h);
  else if(page==3)helios(w,h);
  else if(page==4)rain(w,h);
  else if(page==5)hardware(w,h);
  else globe(w,h);
  if(notice!=null&&noticeUntil>SystemClock.elapsedRealtime()&&priority==1){
   box(0,h-31,w,31,0xff052025);wrap(notice.title,7,h-19,w-14,10,2,white);
  }
  if(event.startsWith("REBOOT")&&SystemClock.elapsedRealtime()<eventUntil){
   box(0,16,w,h-16,0xff020908);
   String[] post={"ORBITA-83   POST V2.0","> CPU .... OK","> LOAD TERRAIN","> RTC "+clock," > INIT TELEMETRY","SYSTEM READY _"};
   for(int i=0;i<6&&i<elapsed*1.35f;i++)label(post[i],12,36+i*17,12,i==0?orange:green);
  }
  if(elapsed<1.12f){
   float part=Math.min(1,elapsed/.91f);
   float yy=17+(h-17)*part;
   box(0,yy,w,h-yy,0xff020908);line(0,yy,w,yy,green);
   if(part<.7f){
    label("> LOAD "+titles[page],10,h-20,11,white);
    for(int j=0;j<24;j++)box(9+j*5,h-13,4,5,j<part*34?orange:dim);
   }
  }
 }
 void night(float r,float ct,float st,float sn,float cs){
  float dx=cos(sunLat)*(sin(sunLon)*cs-cos(sunLon)*sn);
  float dz=cos(sunLat)*(cos(sunLon)*cs+sin(sunLon)*sn);
  float dy=dz*st-sin(sunLat)*ct;dz=dz*ct+sin(sunLat)*st;
  float d=(float)Math.hypot(dx,dy);
  if(d<.0001f){if(dz<0)dot(0,0,r,0x99000910);return;}
  c.save();c.rotate((float)Math.toDegrees(Math.atan2(dy,dx)));
  path.reset();path.moveTo(0,-r);
  for(int i=0;i<=80;i++){float a=i*.039269908f;path.lineTo(-r*dz*sin(a),-r*cos(a));}
  ink(0x99ffce67,.8f);c.drawPath(path,pen);
  for(int i=80;i>=0;i--){float a=i*.039269908f;path.lineTo(-r*sin(a),-r*cos(a));}
  ink(0xb000040c,0);c.drawPath(path,pen);
  c.restore();
 }
 void helioLoop(float a,float r,float u,float v){
  path.reset();
  for(int i=0;i<=80;i++){
   float b=i*.07854f;
   float x=r*cos(b),y=.32f*r*sin(b);
   float px=x*cos(a)-y*sin(a)+u,py=x*sin(a)+y*cos(a)+v;
   if(i==0)path.moveTo(px,py);else path.lineTo(px,py);
  }
  ink(dim,.64f);c.drawPath(path,pen);
 }
 void helios(float w,float h){
  float m=(h-20)*.56f+17,r=(m-23)*.39f,cy=(m+18)/2,cx=w*.255f;
  for(int i=0;i<10;i++)helioLoop(t*.08f+i*.314f,r,cx,cy);
  for(int i=0;i<90;i++){
   float a=i*.06981f,b=r*(1.09f+.16f*sin(t*2+i)*sin(i*.18f));
   line(cx+r*cos(a),cy+r*sin(a),cx+b*cos(a),cy+b*sin(a),i%4==0?orange:green);
  }
  ring(cx,cy,r,orange);ring(cx,cy,r*.92f,green);
  label("EST. Kp",w*.52f,cy-r*.51f,10,green);
  label(kp<0?"--":fmt(kp),w*.52f,cy+r*.26f,Math.min(32,r*.75f),kp>=5?orange:white);
  label(speed>0?Math.round(speed)+" KM/S   "+fmt(density)+" /cm³":"WIND / NO DATA",w*.52f,cy+.79f*r,9,green);
  float bot=h-20;
  for(int j=0;j<=9;j++)line(9,m+(bot-m)*j/9,w-9,m+(bot-m)*j/9,dim);
  for(int i=0;i<60;i++){
   float a=9+(w-18)*i/60;
   if(kp>=0){float b=levels[i]/9*(bot-m);box(a,bot-b,(w-18)/60-1,Math.max(b,.8f),levels[i]>=5?orange:green);}
  }
  label(kp>=0?"Kp / 5H     "+solarTime:"NOAA / NO DATA",9,h-6,9,white);
  label(kp>=5?"STORM":"SWPC",-w+9,h-6,10,orange);
 }
 void rain(float w,float h){
  float r=Math.min(w*.337f,(h-40)*.46f),cy=h/2+6,cx=w/2;
  for(int i=1;i<=4;i++)ring(cx,cy,i*r/4,dim);
  for(int i=0;i<36;i++){float a=i*.174533f;line(cx+r*cos(a),cy+r*sin(a),cx+r*1.05f*cos(a),cy+r*1.05f*sin(a),green);}
  boolean echo=false;
  if(precip!=null){
   float s=r/64;
   for(int j=0;j<128;j++)for(int i=0;i<128;i++){
    int col=precip[j*128+i];if((col>>>24)<10||(i-64)*(i-64)+(j-64)*(j-64)>4096)continue;
    echo=true;box(cx+(i-64)*s,cy+(j-64)*s,s+.24f,s+.24f,col);
   }
  }
  line(cx-r,cy,cx+r,cy,dim);line(cx,cy-r,cx,cy+r,dim);
  for(int i=0;i<16;i++){ink(green&0xffffff|((16-i)*3<<24),0);c.drawArc(cx-r,cy-r,cx+r,cy+r,t*90-i*2,-2.1f,true,pen);}
  dot(cx,cy,2.4f,orange);ring(cx,cy,5,white);
  label("N",cx-3,cy-r-3,9,white);
  marquee(city,8,31,w*.5f-18,9,green);
  label(precip==null?"--:--":rainTime,-w+8,31,10,white);
  if(precip==null){box(cx-61,cy+10,122,16,0xff020908);label("RADAR / NO DATA",cx-49,cy+22,10,orange);}
  if(precip!=null&&!echo)label("NO ECHO",cx-22,cy+21,9,green);
  label("© RainViewer",8,h-6,9,green);label("R ~"+Math.round(range)+" KM",-w+8,h-6,9,white);
 }
 void hardware(float w,float h){
  float gap=(h-24)/7;
  for(int j=0;j<7;j++){
   float yy=17+(j+.7f)*gap;
   String key="",value="";float level=-1;
   switch(j){
    case 0:key="RAM USED";value=memory+"%";level=memory;break;
    case 1:key="DISK USED";value=storage+"%";level=storage;break;
    case 2:key="CELL TEMP";value=heat;break;
    case 3:key="DC INPUT";value=voltage;break;
    case 4:key="CURRENT";value=amps;break;
    case 5:key="RX / TX";value=rxRate+" / "+txRate+" KiB/s";break;
    case 6:key="UPTIME";value=uptime/60+" H "+uptime%60+" M";break;
   }
   label(key,9,yy,10,green);label(value,-w+9,yy,11,j==2?orange:white);
   if(level>=0)for(int i=0;i<25;i++)box(w*.31f+i*w*.017f,yy-8,w*.013f,8,i*4<level?green:dim);
   else line(9,yy+4,w-9,yy+4,dim);
  }
 }
 void globe(float w,float h){
  float r=Math.min(w*.32f,(h-43)*.432f);
  rng.setSeed(83);
  for(int j=0;j<125;j++){
   float u=rng.nextFloat()*w,v=18+rng.nextFloat()*(h-19);
   dot(u,v,j%9==0?.93f:.55f,j%6==0?green:dim);
  }
  boolean seismic=page==1&&eqN>0,iss=page==2&&satOK;
  float cycle=elapsed%36;
  float lock=page==0&&fix?smooth((cycle-3)/4)*smooth((14-cycle)/4):0;
  float spin=t*.174532925f;
  float lon=page==0&&fix?lng*.017453293f+(cycle<18?cycle-8:cycle-44)*.174532925f*(1-lock):spin;
  float tilt=.26f*(1-lock)+latitude*.017453293f*lock;
  if(iss||seismic){
   float center=(iss?satLon:eq[0][1])*.017453293f;
   lon=center+(1-smooth(cycle/3.5f))*1.28f;
   tilt=(iss?satLat:eq[0][0])*.017453293f*smooth(cycle/3.5f);
  }
  float ct=cos(tilt),st=sin(tilt),sn=sin(lon),cs=cos(lon);
  float cx=w/2,cy=h/2+6;
  for(int i=0;i<20;i++){
   float j=21+i*(h-43)/20;
   line(3,j,i%5==0?13:7,j,dim);line(w-3,j,w-(i%5==0?13:7),j,dim);
  }
  if(page==1){
   label(seismic?"M"+fmt(eq[0][2])+"  / "+eqTime:"NO DATA",9,31,10,orange);
   label(seismic?depth+" KM":"M4.5+",-w+9,31,10,white);
   label(seismic?region:"USGS / 24H",9,h-7,10,white);label("N "+eqN,-w+9,h-7,10,orange);
  }else if(page==2){
   label(iss?alt+" KM":"TLE OFFLINE",9,31,10,orange);
   label(iss?velocity+" KM/H":"--",-w+9,31,10,white);
   label(iss?"PASS >10° "+pass:"ISS / NO DATA",9,h-7,10,white);label("SGP4",-w+9,h-7,10,orange);
  }else{
  label(fix?source+" / "+fixTime:Fix.pending!=null?"NAV / SEARCH":"NAV / FREE",9,31,9,orange);
  label(lock>.96?"LOCKED":lock>0?"SLEW":"ROT +10",-w+9,31,9,lock>0?orange:green);
  label(fix?coords:Fix.pending!=null?"ACQUIRING POSITION":p.getBoolean("gps",false)?"NO FIX   /   AUTOSPIN":"POS OFF  /  AUTOSPIN",9,h-7,10,white);
  int gpsUsed=p.getInt("gpsUsed",-1),gpsSeen=p.getInt("gpsSeen",-1);
  label(fix?"GPS "+(gpsUsed<0?"--/--":gpsUsed+"/"+gpsSeen):age<2?"PING  >>>":"WGS 84",-w+9,h-7,9,orange);
  }
  for(int j=0;j<6;j++){
   label(bytes[(j+(int)(t*6))&63],10,cy-26+j*10,8,j==3?green:dim);
   float e=(.5f+.5f*sin(t*4+j*2))*(w*.073f);
   box(w-11-e,cy-30+j*9,e,4,j==2?orange:dim);
  }
  c.save();c.translate(cx,cy);
  for(int i=0;i<120;i++){
   c.rotate(3);line(0,r*1.07f,0,r*(i%5==0?1.13f:1.095f),i%5==0?green:dim);
  }
  if(age<1.6f)ring(0,0,r*age*1.7f,orange);
  for(int i=8;i>=1;i--)dot(0,0,r*(1+i*.012f),0x075affaa);
  dot(0,0,r,0xff03120e);
  for(int j=0;j<23;j++){
   path.reset();boolean start=true;
   for(int i=0;i<=72;i++){
    float la=j<11?(j-5)*.2617994f:(i-36)*.04363323f;
    float lo=(j<11?i*.08726646f:j*.52359878f)-lon;
    float xx=cos(la)*sin(lo),zz=cos(la)*cos(lo),yy=sin(la);
    if(zz*ct+yy*st<0){start=true;continue;}
    float v=(zz*st-yy*ct)*r;
    if(start)path.moveTo(xx*r,v);else path.lineTo(xx*r,v);start=false;
   }
   ink(j==5?dim:green&0xffffff|0x35000000,.64f);c.drawPath(path,pen);
  }
  path.reset();boolean start=true;int count=0;
  for(int i=0;i<earth.length;i+=4){
   float X=earth[i],Y=earth[i+1],Z=earth[i+2],mode=earth[i+3];
   float depth=Z*cs+X*sn;
   if(depth*ct+Y*st<0){start=true;continue;}
   float u=(X*cs-Z*sn)*r,v=(depth*st-Y*ct)*r;
   if(mode==2){points[count++]=u;points[count++]=v;continue;}
   if(start||mode==1)path.moveTo(u,v);else path.lineTo(u,v);start=false;
  }
  ink(green&0xffffff|0xb0000000,1.23f);c.drawPoints(points,0,count,pen);
  ink(dim,2.1f);c.drawPath(path,pen);ink(green,.74f);c.drawPath(path,pen);
  night(r,ct,st,sn,cs);
  ring(0,0,r,green);ring(0,0,r+2,dim);
  if(iss||seismic){
   int len=iss?track.length:eqN;
   boolean prev=false;float px=0,py=0;
   for(int j=0;j<len;j++){
    float la=iss?track[j][0]:eq[j][0]*.017453293f;
    float dl=(iss?track[j][1]:eq[j][1]*.017453293f)-lon;
    if(cos(la)*cos(dl)*ct+sin(la)*st<0){prev=false;continue;}
    float u=r*cos(la)*sin(dl),v=r*(cos(la)*cos(dl)*st-sin(la)*ct);
    if(iss){
     if(prev)line(px,py,u,v,j<=48?green:orange);
     prev=true;px=u;py=v;
    }else{
     dot(u,v,j==0?3:2,orange);ring(u,v,4+(j==0?19:7)*(t*.66f%1),orange);
     if(j==0){line(-r,v,r,v,orange);line(u,-r,u,r,orange);}
    }
   }
   if(iss){
    float la=satLat*.017453293f,dl=satLon*.017453293f-lon;
    float u=r*cos(la)*sin(dl),v=r*(cos(la)*cos(dl)*st-sin(la)*ct);
    ring(u,v,10+sin(t*3),orange);box(u-2,v-5,4,10,white);line(u-15,v,u+15,v,white);
    for(int j:new int[]{-1,1})box(u+j*9-5,v-3,10,6,orange);
   }
  }
  line(-w*.41f,0,w*.41f,0,dim);line(0,-r*1.15f,0,r*1.15f,dim);
  if(lock>0){
   float la=latitude*.017453293f,delta=lng*.017453293f-lon;
   float u=r*cos(la)*sin(delta),v=r*(cos(la)*cos(delta)*st-sin(la)*ct);
   line(-w*.395f,v,w*.395f,v,orange);line(u,-r*1.1f,u,r*1.1f,orange);
   ring(u,v,6,orange);ring(u,v,9+12*(t%1),orange);dot(u,v,2,white);
   if(lock>.96){
    box(9,8,66,13,orange);label("FIX / "+fixTime,12,17,9,0xff15100a);
   }
  }
  c.restore();
 }
 float smooth(float u){u=Math.min(1,Math.max(0,u));return u*u*(3-2*u);}
 void shell(float w,float h){
  String arrival=radioVisible&&p.getBoolean("lanAuto",true)?Lan.instance.report(SystemClock.elapsedRealtime()):"";
  if(!arrival.isEmpty()){
   label(clipText(arrival,(int)((w-14)/5.8f)),7,28,9.5f,orange);
   c.save();c.translate(0,12);h-=12;
  }
  int row=(int)(t/1.26f),rows=(int)((h-29)/11);
  float phase=t/1.26f-row;
  int cols=(int)((w-17)/5.7f);
  float dock=w>265?w*.65f:w;
  c.save();c.clipRect(0,18,w,h);
  for(int i=0;i<=rows;i++){
   int n=row-rows+i;
   int op=Math.floorMod(n,18);
   String line;
   switch(op){
    case 0:line=page>=6?"> load "+titles[page]:new String[]{"> nav --locate","> usgs -m4.5 -24h","> track 25544","> noaa --kp","> radar --local","> mem --stat"}[page];break;
    case 1:line=page==15?"  WSPR / "+Propagation.status:page==16?"  CELL / "+(radioVisible?CellRF.live.status:"PRIVATE"):page==14?"  WLAN / LINK":page>=6?"  RX "+pages[page].size()+" RECORDS":"  "+new String[]{fix?coords:"NO FIX",eqN>0?"MAX M"+fmt(eq[0][2])+" / "+depth+"KM":"NO DATA",satOK?alt+" KM "+velocity+" KM/H":"NO TLE",kp>=0?"Kp "+fmt(kp):"NO DATA",precip!=null?"RAINVIEWER "+rainTime:"NO RADAR","RAM "+memory+"% DISK "+storage+"%"}[page];break;
    case 2:line=page==2?"> predict --pass":page==3?"> solar -wind":"> nav -read last";break;
    case 3:line=page==2&&satOK?"  "+pass:page==3&&speed>0?"  "+Math.round(speed)+" KM/S":fix?"  "+coords:"  NO FIX / STANDBY";break;
    case 4:line="> wx --decode";break;
    case 5:line="  "+temp+"  "+sky;break;
    case 6:line="> dump 0x"+bytes[n&63];break;
    case 7:case 8:line="  "+bytes[n&63]+" "+bytes[(n+13)&63]+" "+bytes[(n+9)&63]+" "+bytes[(n*5)&63];break;
    case 9:line="> sys -power";break;
    case 10:line="  DC "+bat+"% / "+(charging?"CHG":"BAT");break;
    case 11:line="> adsb --radius 100";break;
    case 12:line="  "+airStatus+" / "+flights.length+" AC";break;
    case 13:line="> read mag / baro";break;
    case 14:line="  "+(field<0?"--":fmt(field))+" uT  "+(pressure<0?"--":Math.round(pressure))+" hPa";break;
    case 15:line="> steps --counter";break;
    case 16:line="  "+(radioVisible?Steps.live.line:"STEPS / PRIVATE");break;
    default:line="  [END OF BLOCK]";break;
   }
   boolean cmd=line.startsWith(">");
   float yy=28+i*11+11*(1-smooth(phase/.14f));
   if(i==rows){if(cmd)line=line.substring(0,Math.min(line.length(),1+(int)(phase*24)));if(t%1<.62)box(8+line.length()*5.72f,yy-8,5,9,orange);}
   label(line,7,yy,9.5f,cmd?white:i==0?dim:green);
   if(w>265){
    int a=(int)(t*7)+n;
    label(bytes[a&63]+" "+bytes[(a+2)&63]+" "+bytes[(a+6)&63],dock+9,yy,8.5f,i%4==0?orange:green);
   }
  }
  if(w>265)line(dock,19,dock,h,dim);
  if(!arrival.isEmpty())c.restore();
  c.restore();
 }
}
