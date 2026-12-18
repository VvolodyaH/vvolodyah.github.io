package it.orbita.terminal;
import java.util.*;
import java.util.regex.*;
import java.time.*;
import java.text.*;
import org.json.*;
import static java.lang.Math.*;

final class Wire {
 static String[] buttons(){return new String[]{Lang.text("News e notizie internazionali"),Lang.text("Mercati e titoli preferiti"),Lang.text("Eventi mondiali GDACS"),Lang.text("Segnali astronomici NASA"),Lang.text("Rete e servizi digitali"),Lang.text("Tendenze e ricerca"),Lang.text("Notizie locali e aria"),Lang.text("Conto alla rovescia")};}
 static final String[] keys={"ansa","world","tech","eco","nasa","spark","quote","mkt","eurostat","gdacs","gcnpage","ai","gh","discord","cve2","wiki","hn","hug","arxiv","politics","lazio","aqi","launch","euro","eclipse","calendar","sun","wall","iss","science","movies","steam"};
 static final int[] dest={6,6,6,6,6,7,7,7,7,8,9,10,10,10,10,11,11,11,11,6,12,12,13,13,13,13,13,13,13,6,11,11};
 static final String defaults="NVDA,AMD,AAPL,MSFT,GOOGL";
 static final String[] labels={"ROUTINE","INFO","WARNING","CRITICAL"};
 static class Item{
  String src,title,detail,link="",symbol="",unit="";
  long time;
  int level;
  float lat=Float.NaN,lon;
  double value,delta;
  double[] close,open,hi,lo;
  Item(String s,String title,String desc,long ts,int prio){
   src=s;this.title=clean(title);detail=clean(desc);time=ts;level=prio;
  }
  Item url(String u){if(u.startsWith("https://")||u.startsWith("http://"))link=u;return this;}
  String stamp(){return time<=0?"--":new SimpleDateFormat("dd/MM HH:mm",Locale.US).format(new Date(time));}
  String shortPrice(){return title+" "+detail;}
 }
 static String clean(String s){
  return Scope.cut(s.replace("<![CDATA[","").replace("]]>","").replace("&amp;","&").replace("&quot;","\"").replace("&#39;","'").replace("&apos;","'").replace("&lt;","<").replace("&gt;",">").replaceAll("<[^>]{1,250}>","").replaceAll("\\s+"," ").trim(),240);
 }
 static String get(String s,String tag){
  int i=s.indexOf("<"+tag+">");if(i<0)return "";int j=s.indexOf("</"+tag+">",i);return j<0?"":clean(s.substring(i+tag.length()+2,j));
 }
 static long rssDate(String s,long def){
  try{return new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss Z",Locale.US).parse(s).getTime();}catch(Exception e){return def;}
 }
 static String fmt(double v,int n){return String.format(Lang.locale(),"%."+n+"f",v);}
 static String sum(double d){return (d>0?"+":"")+fmt(d,2)+"%";}
 static String symbols(String s){
  Set<String> set=new LinkedHashSet<>();
  for(String t:s.toUpperCase(Locale.US).split("[, ;]+"))if(t.matches("[A-Z0-9.^=-]{1,15}")&&set.size()<10)set.add(t);
  return String.join(",",set);
 }
 static double[] values(JSONArray a)throws Exception{
  double[] d=new double[a.length()];for(int i=0;i<d.length;i++)d[i]=a.optDouble(i,Double.NaN);return d;
 }
 static Item market(JSONObject j)throws Exception{
  JSONObject m=j.getJSONObject("meta"),q=j.getJSONObject("indicators").getJSONArray("quote").getJSONObject(0);
  String sym=m.getString("symbol"),unit=m.optString("currency",""),name=sym;
  switch(sym){
   case "^GSPC":name="S&P 500";break;case "^IXIC":name="NASDAQ";break;case "^N225":name="NIKKEI";break;
   case "^VIX":name="VIX";break;case "FTSEMIB.MI":name="FTSE MIB";break;
   case "GC=F":name=Lang.text("ORO FUT");break;case "CL=F":name="WTI FUT";break;case "HG=F":name=Lang.text("RAME FUT");break;case "EURUSD=X":name="EUR/USD";break;
  }
  if(m.optString("instrumentType").equals("INDEX")||sym.startsWith("^")||sym.equals("FTSEMIB.MI"))unit="PT";
  if(sym.equals("EURUSD=X"))unit="";
  Item x=new Item("YAHOO FIN",name,"",m.getLong("regularMarketTime")*1000L,0);
  x.symbol=sym;x.unit=unit;x.value=m.getDouble("regularMarketPrice");x.close=values(q.getJSONArray("close"));
  x.delta=m.optDouble("regularMarketChangePercent",Double.NaN);
  if(!Double.isFinite(x.delta)&&x.close.length>1)x.delta=100*(x.value/x.close[x.close.length-2]-1);
  if(q.has("open")){
   x.open=values(q.getJSONArray("open"));x.hi=values(q.getJSONArray("high"));x.lo=values(q.getJSONArray("low"));
   int n=x.close.length;
   if(n<2||x.open.length!=n||x.hi.length!=n||x.lo.length!=n)throw new IllegalArgumentException("Invalid OHLC length");
   boolean valid=false;
   for(int i=0;i<n;i++)if(Double.isFinite(x.open[i]+x.hi[i]+x.lo[i]+x.close[i])){valid=true;break;}
   if(!valid)throw new IllegalArgumentException("Missing candles");
  }
  x.detail=fmt(x.value,sym.equals("EURUSD=X")?4:2)+" "+unit+" "+(Double.isFinite(x.delta)?sum(x.delta):"--");
  if(Double.isFinite(x.delta)&&abs(x.delta)>=4&&!sym.equals("^VIX"))x.level=2;
  return x.url("https://finance.yahoo.com/quote/"+sym.replace("^","%5E")+"/");
 }
 static ArrayList<Item> parse(String k,String s,long now)throws Exception{
  ArrayList<Item> out=new ArrayList<>();
  if(Arrays.asList("ansa","world","eco","tech","nasa","gdacs","politics","lazio","arxiv","science","movies").contains(k)){
   String src=k.equals("ansa")?"ANSA":k.equals("politics")?Lang.text("ANSA ITALIA"):k.equals("arxiv")?"ARXIV":k.equals("nasa")?"NASA":"ANSA "+k.toUpperCase(Locale.US);
   int pos=0,lim=k.equals("gdacs")?300:12;
   while(out.size()<lim){
    int i=s.indexOf("<item>",pos);if(i<0)break;
    int j=s.indexOf("</item>",i);if(j<0)break;pos=j+7;
    String block=s.substring(i,pos),headline=get(block,"title");if(headline.isEmpty())continue;
    long at=rssDate(get(block,"pubDate"),now);
    if(!k.equals("gdacs")&&now-at>7*86400000L)continue;
    Item row=new Item(src,headline,"",at,k.equals("ansa")?1:0).url(get(block,"link"));
    if(k.equals("gdacs")){
     if(get(block,"gdacs:iscurrent").equals("false"))continue;
     row.time=rssDate(get(block,"gdacs:datemodified"),at);
     if(now-row.time>7*86400000L)continue;
     String level=get(block,"gdacs:alertlevel");
     row.src="GDACS "+get(block,"gdacs:eventtype");row.level=level.equalsIgnoreCase("Red")?3:level.equalsIgnoreCase("Orange")?2:0;
     row.detail=get(block,"gdacs:country");
     try{row.lat=Float.parseFloat(get(block,"geo:lat"));row.lon=Float.parseFloat(get(block,"geo:long"));}catch(Exception e){continue;}
    }
    out.add(row);
   }
   if(k.equals("gdacs"))out.sort((a,b)->a.level!=b.level?b.level-a.level:Long.compare(b.time,a.time));
  }else if(k.equals("spark")||k.equals("quote")){
   JSONArray a=new JSONObject(s).getJSONObject("spark").getJSONArray("result");
   for(int i=0;i<a.length();i++)try{out.add(market(a.getJSONObject(i).getJSONArray("response").getJSONObject(0)));}catch(Exception ignored){}
  }else if(k.equals("mkt")){
   out.add(market(new JSONObject(s).getJSONObject("chart").getJSONArray("result").getJSONObject(0)));
  }else if(k.equals("eurostat")){
   JSONObject obj=new JSONObject(s),data=obj.getJSONObject("value"),dim=obj.getJSONObject("dimension");
   JSONObject countries=dim.getJSONObject("geo").getJSONObject("category").getJSONObject("index");
   JSONObject months=dim.getJSONObject("time").getJSONObject("category").getJSONObject("index");
   int n=months.length();double[] series=new double[n];String period="";
   for(int i=0;i<n;i++)series[i]=100*(data.getDouble(""+(n*countries.getInt("IT")+i))-data.getDouble(""+(n*countries.getInt("DE")+i)));
   Iterator<String> names=months.keys();while(names.hasNext()){String name=names.next();if(months.getInt(name)==n-1)period=name;}
   Item x=new Item("EUROSTAT","IT-DE 10Y",fmt(series[n-1],1)+Lang.text(" PB / ")+period,now,0);
   x.value=series[n-1];x.unit=Lang.text("PB");x.close=series;x.symbol="SPREAD";x.delta=Double.NaN;
   out.add(x.url("https://ec.europa.eu/eurostat/databrowser/view/irt_lt_mcby_m/default/table"));
  }else if(k.equals("gcnpage")){
   Matcher m=Pattern.compile("href=\"/circulars/(\\d+)\">([^<]+)</a>").matcher(s);
   while(m.find()&&out.size()<12)out.add(new Item("NASA GCN",m.group(2),"CIRCULAR "+m.group(1),now,1).url("https://gcn.nasa.gov/circulars/"+m.group(1)));
  }else if(k.equals("gh")||k.equals("ai")||k.equals("discord")){
   JSONObject o=new JSONObject(s),st=o.getJSONObject("status"),p=o.getJSONObject("page");String l=st.getString("indicator");
   out.add(new Item("STATUS",p.getString("name"),st.getString("description"),now,l.equals("none")?0:l.equals("minor")?1:2).url(p.getString("url")));
  }else if(k.equals("cve2")){
   Matcher m=Pattern.compile("\"cveID\"\\s*:\\s*\"(CVE-[0-9-]+)\"[^}]+?\"vendorProject\"\\s*:\\s*\"([^\"]+)\"[^}]+?\"dateAdded\"\\s*:\\s*\"([0-9-]+)\"").matcher(s);
   while(m.find()&&out.size()<4)out.add(new Item("CISA KEV",m.group(1),m.group(2)+" / "+m.group(3),now,1).url("https://www.cisa.gov/known-exploited-vulnerabilities-catalog"));
  }else if(k.equals("wiki")){
   JSONObject o=new JSONObject(s).getJSONArray("items").getJSONObject(0);JSONArray a=o.getJSONArray("articles");
   for(int i=0;i<a.length()&&out.size()<10;i++){JSONObject z=a.getJSONObject(i);String t=z.getString("article");
    if(t.contains("Speciale:")||t.equals("Pagina_principale")||t.startsWith("Wikipedia:")||t.equals("-"))continue;
    out.add(new Item("WIKI IT",t.replace('_',' '),z.getInt("views")+Lang.text(" VISITE ")+o.getString("day")+"/"+o.getString("month"),now,0).url("https://it.wikipedia.org/wiki/"+t));}
  }else if(k.equals("hn")||k.equals("hug")){
   boolean hn=k.equals("hn");JSONArray a=hn?new JSONObject(s).getJSONArray("hits"):new JSONArray(s);
   for(int i=0;i<min(8,a.length());i++){JSONObject z=a.getJSONObject(i);
    out.add(new Item(hn?"HACKER NEWS":"HUGGING FACE",z.getString(hn?"title":"id"),hn?z.optInt("points")+Lang.text(" PUNTI"):Lang.text("MODELLI IA"),now,0).url(hn?"https://news.ycombinator.com/item?id="+z.optString("objectID"):"https://huggingface.co/"+z.optString("id")));}
  }else if(k.equals("aqi")){
   JSONObject z=new JSONObject(s).getJSONObject("current");
   out.add(new Item("OPEN-METEO",Lang.text("INDICE ARIA UE  ")+z.getInt("european_aqi"),"PM2.5 "+z.getDouble("pm2_5")+" / PM10 "+z.getDouble("pm10")+" ug/m³",Scope.utc(z.getString("time")+":00"),0).url("https://open-meteo.com/"));
  }else if(k.equals("steam")){
   JSONArray hits=new JSONObject(s).getJSONObject("top_sellers").getJSONArray("items");
   for(int i=0;i<Math.min(5,hits.length());i++){
    JSONObject hit=hits.getJSONObject(i);
    out.add(new Item("STEAM IT",hit.getString("name"),"TOP SELLER / "+(i+1),now,0).url("https://store.steampowered.com/app/"+hit.getLong("id")+"/"));
   }
  }else if(k.equals("launch")){
   JSONArray a=new JSONObject(s).getJSONArray("results");
   for(int i=0;i<a.length();i++){JSONObject z=a.getJSONObject(i);long t=Scope.utc(z.getString("net"));
    if(t>now)out.add(new Item("LAUNCH LIB",z.getString("name"),Lang.text("LANCIO PREVISTO"),t,0).url("https://thespacedevs.com/"));}
  }else if(k.equals("euro")){
   Matcher m=Pattern.compile("<dt>\\s*(\\d{2}/\\d{2}/\\d{4})\\s*</dt>\\s*<dd>[^<]*?monetary policy meeting[^<]*?Day 2").matcher(s);
   while(m.find()){
    SimpleDateFormat df=new SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.US);df.setTimeZone(TimeZone.getTimeZone("Europe/Rome"));
    long t=df.parse(m.group(1)+" 14:15").getTime();
    if(t>now)out.add(new Item(Lang.text("BCE"),Lang.text("Decisione sui tassi"),Lang.text("ORA INDICATIVA"),t,0).url("https://www.ecb.europa.eu/press/calendars/mgcgc/html/index.en.html"));
   }
  }else if(k.equals("eclipse")){
   for(String line:s.trim().split("\n")){
    String[] pair=line.split(" ");long t=Long.parseLong(pair[1])*1000;
    if(t>now)out.add(new Item("NASA GSFC",pair[0].equals("sol")?Lang.text("Eclissi solare"):Lang.text("Eclissi lunare"),Lang.text("MASSIMO GLOBALE"),t,0).url("https://eclipse.gsfc.nasa.gov/"));
   }
   out.sort(Comparator.comparingLong(x->x.time));
  }
  if(k.equals("lazio"))out.sort((a,b)->Long.compare(b.time,a.time));
  return out;
 }
}
