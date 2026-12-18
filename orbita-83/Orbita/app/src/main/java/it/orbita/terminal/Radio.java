package it.orbita.terminal;
import android.content.*;
import android.database.Cursor;
import android.provider.CalendarContract;
import java.util.*;
import java.util.concurrent.*;
import java.net.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import static it.orbita.terminal.Wire.*;

final class Radio {
 static final String[] urls={
  "https://www.ansa.it/sito/notizie/topnews/topnews_rss.xml",
  "https://www.ansa.it/sito/notizie/mondo/mondo_rss.xml",
  "https://www.ansa.it/canale_tecnologia/notizie/tecnologia_rss.xml",
  "https://www.ansa.it/sito/notizie/economia/economia_rss.xml",
  "https://www.nasa.gov/feed/",
  "https://query1.finance.yahoo.com/v7/finance/spark?symbols=%5EGSPC,%5EIXIC,FTSEMIB.MI,%5EN225,%5EVIX,EURUSD%3DX,GC%3DF,CL%3DF,HG%3DF&range=1mo&interval=1d",
  "https://query1.finance.yahoo.com/v7/finance/spark?symbols={watch}&range=1mo&interval=1d",
  "https://query1.finance.yahoo.com/v8/finance/chart/{candle}?interval=1d&range=1mo",
  "https://ec.europa.eu/eurostat/api/dissemination/statistics/1.0/data/irt_lt_mcby_m?geo=DE&geo=IT&lastTimePeriod=10",
  "https://www.gdacs.org/xml/rss.xml",
  "https://gcn.nasa.gov/circulars",
  "https://status.openai.com/api/v2/summary.json",
  "https://www.githubstatus.com/api/v2/summary.json",
  "https://discordstatus.com/api/v2/summary.json",
  "https://raw.githubusercontent.com/cisagov/kev-data/develop/known_exploited_vulnerabilities.json",
  "https://wikimedia.org/api/rest_v1/metrics/pageviews/top/it.wikipedia/all-access/{day}",
  "https://hn.algolia.com/api/v1/search?tags=front_page",
  "https://huggingface.co/api/models?sort=trendingScore&limit=8",
  "https://rss.arxiv.org/rss/cs.AI",
  "https://www.ansa.it/sito/notizie/politica/politica_rss.xml",
  "https://www.ansa.it/lazio/notizie/lazio_rss.xml",
  "https://air-quality-api.open-meteo.com/v1/air-quality?latitude={lat}&longitude={lng}&current=european_aqi,pm2_5,pm10,ozone",
  "https://ll.thespacedevs.com/2.3.0/launches/upcoming/?limit=10",
  "https://www.ecb.europa.eu/press/calendars/mgcgc/html/index.en.html",
  "",
  "",
  "",
  "",
  "",
  "https://www.ansa.it/canale_scienza_tecnica/notizie/scienzaetecnica_rss.xml",
  "https://www.ansa.it/sito/notizie/cultura/cinema/cinema_rss.xml",
  "https://store.steampowered.com/api/featuredcategories?cc=IT&l=italian"
 };
 static final int[] minutes={10,20,45,20,60,Markets.MINUTES,Markets.MINUTES,Markets.MINUTES,720,20,30,10,10,10,360,240,90,120,240,30,30,60,90,720,1440,5,30,30,1,60,120,240};
 static final ExecutorService pool=Executors.newFixedThreadPool(3);
 static class Slot{
  volatile List<Item> rows=Collections.emptyList();
  volatile long next,time;String tag="";volatile int rev;volatile boolean failed;
 }
 static final Slot[] slots=new Slot[keys.length];
 static{for(int j=0;j<slots.length;j++)slots[j]=new Slot();}
 static volatile long revision;
 static boolean active(SharedPreferences p,int page){return p.getBoolean("wire"+page,true);}
 static String path(String s){try{return URLEncoder.encode(s,"UTF-8").replace("+","%20");}catch(Exception e){return "";}}
 static List<Item> agenda(Context app,long now){
  ArrayList<Item> a=new ArrayList<>();
  if(app.checkSelfPermission(android.Manifest.permission.READ_CALENDAR)!=0)return a;
  try(Cursor c=CalendarContract.Instances.query(app.getContentResolver(),new String[]{"begin","allDay","visible","selfAttendeeStatus","eventStatus"},now,now+14*86400000L)){
   while(c!=null&&c.moveToNext()&&a.size()<4){
    long at=c.getLong(0);if(at<=now||c.getInt(1)!=0||c.getInt(2)==0||c.getInt(3)==2||c.getInt(4)==2)continue;
    a.add(new Item("AGENDA",Lang.text("Appuntamento"),Lang.text("CALENDARIO LOCALE"),at,0));
   }
  }return a;
 }
 static void poll(Context c,SharedPreferences p,float lat,float lon,boolean known){
  Context app=c.getApplicationContext();
  long now=System.currentTimeMillis();
  boolean online=p.getBoolean("data3",true);
  String town=p.getString("newsCity","Nepi"),watch=p.getString("watch",defaults);
  String pin=p.getString(Markets.KEY,"");
  final String candle=Markets.symbol(pin)?pin:Markets.DEFAULT;
  for(int j=0;j<slots.length;j++){
   final int i=j;String k=keys[i];Slot a=slots[i];
   boolean want=active(p,dest[i])&&online;
   if(k.equals("aqi"))want&=known&&p.getBoolean("web",true);

   if(k.equals("quote"))want&=!watch.isEmpty();
   if(k.equals("lazio"))want&=p.getBoolean("lazio",true);
   if(k.equals("calendar"))want=active(p,13)&&p.getBoolean("diary",false)&&app.checkSelfPermission(android.Manifest.permission.READ_CALENDAR)==0;
   if(k.equals("eclipse"))want=active(p,13);
   if(k.equals("wall")||k.equals("sun")||k.equals("iss"))continue;
   if(!want){
    if(!a.tag.isEmpty()){a.rev++;a.failed=false;a.tag="";a.rows=Collections.emptyList();a.next=0;revision++;}
    continue;
   }
   String tag=k;
   if(k.equals("lazio"))tag="LAZIO"+town;
   if(k.equals("quote"))tag=watch;
   if(k.equals("mkt"))tag=candle;
   if(k.equals("aqi"))tag=Math.round(lat*100)+"/"+Math.round(lon*100);
   tag=(Lang.italian?"it/":"en/")+tag;
   if(!a.tag.equals(tag)){a.rev++;a.failed=false;a.tag=tag;a.rows=Collections.emptyList();a.next=0;revision++;}
   if(now<a.next)continue;
   a.next=now+minutes[i]*60000L;int rev=a.rev;
   pool.execute(()->{
    try{
     List<Item> list;
     if(k.equals("calendar"))list=agenda(app,now);
     else{
      String raw;
      if(a.rev!=rev)return;
      if(k.equals("eclipse")){
       try(InputStream in=app.getAssets().open("eclipses.txt")){raw=new String(Feeds.bytes(in,30000),"UTF-8");}
      }else{
       String url=urls[i].replace("{candle}",path(candle)).replace("{watch}",watch.replace("^","%5E").replace("=","%3D"));
       if(k.equals("wiki"))url=url.replace("{day}",LocalDate.now(ZoneOffset.UTC).minusDays(1).format(DateTimeFormatter.ofPattern("yyyy/MM/dd",Locale.US)));
       if(k.equals("aqi"))url=url.replace("{lat}",String.format(Locale.US,"%.2f",lat)).replace("{lng}",String.format(Locale.US,"%.2f",lon));
       long start=android.os.SystemClock.elapsedRealtime();
       raw=new String(Feeds.read(url,k.equals("cve2")?45000:k.equals("arxiv")?75000:1600000),"UTF-8");
       if(k.equals("ai")||k.equals("gh")||k.equals("discord")){list=parse(k,raw,now);list.get(0).detail+=" / "+(android.os.SystemClock.elapsedRealtime()-start)+" MS";publish(a,rev,list,now);return;}
      }
      list=parse(k,raw,now);
      if(k.equals("lazio")&&!town.isEmpty()){
       String needle=town.toLowerCase(Locale.ITALIAN);
       list.sort(Comparator.comparingInt(x->x.title.toLowerCase(Locale.ITALIAN).contains(needle)?0:1));
      }
      if(k.equals("gcnpage")&&!list.isEmpty()){
       Item first=list.get(0);
       try{org.json.JSONObject x=Weather.read(first.link+".json");first.time=x.getLong("createdOn");first.detail+=" / UTC "+Instant.ofEpochMilli(first.time).toString().substring(11,16);}catch(Exception ignored){}
      }
      if(k.equals("mkt")&&(list.isEmpty()||!list.get(0).symbol.equalsIgnoreCase(candle)||list.get(0).open==null))throw new IOException("No candles");
      if(k.equals("spark")&&a.rev==rev)try{
       long bell=Markets.wallBell(raw);
       List<Item> timer=new ArrayList<>();
       if(bell>now)timer.add(new Item("NYSE",Lang.text("Apertura Wall Street"),Lang.text("SESSIONE USA"),bell,0));
       publish(slots[27],slots[27].rev,timer,now);
      }catch(Exception ignored){}
     }
     publish(a,rev,list,now);
    }catch(Exception e){
     if(a.rev==rev){a.failed=true;a.next=System.currentTimeMillis()+Math.min(15,minutes[i])*60000L;if(now-a.time>Math.max(30,minutes[i]*2)*60000L)publish(a,rev,Collections.emptyList(),now);}
    }
   });
  }
 }
 static synchronized void publish(Slot a,int rev,List<Item> list,long now){
  if(a.rev==rev){if(!list.isEmpty())a.failed=false;a.rows=list;a.time=now;revision++;}
 }
 static List<Item> collect(int page,long now){
  List<Item> all=new ArrayList<>();
  for(int rank=0;rank<12;rank++)for(int i=0;i<slots.length;i++){
   if(dest[i]!=page)continue;
   List<Item> part=slots[i].rows;
   if(rank>=part.size())continue;
   Item x=part.get(rank);
   if(page==13&&x.time<=now)continue;
   all.add(x);
  }
  if(page==13)all.sort(Comparator.comparingLong(x->x.time));
  if(page==7){
   all.sort(Comparator.comparingInt(x->x.open==null?1:0));
   HashSet<String> unique=new HashSet<>();all.removeIf(x->!unique.add(x.symbol));
  }
  return all;
 }
}
