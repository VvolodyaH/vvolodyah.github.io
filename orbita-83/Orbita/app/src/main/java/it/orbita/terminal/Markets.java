package it.orbita.terminal;

import java.util.*;
import org.json.*;

final class Markets {
 static final int MINUTES=15;
 static final String DEFAULT="^GSPC",KEY="candleSymbol64";
 static final String FIXED="^GSPC,^IXIC,FTSEMIB.MI,^N225,^VIX,EURUSD=X,GC=F,CL=F,HG=F";
 static String normalize(String s){return s.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s\\u00a0]+","");}
 static boolean looksIsin(String s){return s.matches("[A-Z]{2}[A-Z0-9]{9}[0-9]");}
 static boolean isin(String s){
  if(!looksIsin(s))return false;
  StringBuilder digits=new StringBuilder();
  for(char ch:s.toCharArray())digits.append(Character.digit(ch,36));
  int sum=0;
  for(int i=digits.length()-1,n=0;i>=0;i--,n++){
   int v=(digits.charAt(i)-'0')*(n%2+1);sum+=v>9?v-9:v;
  }
  return sum%10==0;
 }
 static boolean symbol(String s){return s.matches("[A-Z0-9^][A-Z0-9.^=-]{0,14}")&&!looksIsin(s);}
 static String checked(String raw){
  LinkedHashSet<String> out=new LinkedHashSet<>();
  for(String s:raw.toUpperCase(Locale.ROOT).split("[,;\\s]+")){
   if(s.isEmpty())continue;
   if(looksIsin(s))throw new IllegalArgumentException(Lang.text("Usa Cerca ISIN per ")+s);
   if(!symbol(s))throw new IllegalArgumentException(Lang.text("Simbolo non valido: ")+s);
   out.add(s);
  }
  if(out.size()>10)throw new IllegalArgumentException(Lang.text("Massimo 10 titoli. Rimuovine uno oppure scegli solo il grafico."));
  return String.join(",",out);
 }
 static String[] options(String watch,String pin){
  LinkedHashSet<String> out=new LinkedHashSet<>();
  if(symbol(pin))out.add(pin);
  for(String s:(watch+","+FIXED).split(","))if(symbol(s))out.add(s);
  return out.toArray(new String[0]);
 }
 static class Hit {
  final String ticker,text;
  Hit(String t,String name,String venue){
   ticker=t;text=t+"  ·  "+venue+"\n"+name;
  }
 }
 static List<Hit> results(String raw)throws Exception{
  JSONArray q=new JSONObject(raw).getJSONArray("quotes");
  ArrayList<Hit> out=new ArrayList<>();Set<String> seen=new HashSet<>();
  for(int i=0;i<q.length();i++){
   JSONObject x=q.optJSONObject(i);if(x==null)continue;
   String kind=x.optString("quoteType",""),s=x.optString("symbol","");
   if(!("ETF".equals(kind)||"EQUITY".equals(kind)||"MUTUALFUND".equals(kind))||!symbol(s)||!seen.add(s))continue;
   out.add(new Hit(s,x.optString("longname",x.optString("shortname",s)),x.optString("exchDisp",x.optString("exchange","--"))));
  }
  return out;
 }
 static long wallBell(String raw)throws Exception{
  JSONArray a=new JSONObject(raw).getJSONObject("spark").getJSONArray("result");
  for(int i=0;i<a.length();i++){
   JSONObject entry=a.getJSONObject(i);
   if(DEFAULT.equals(entry.optString("symbol"))){
    JSONObject meta=entry.getJSONArray("response").getJSONObject(0).getJSONObject("meta");
    return meta.getJSONObject("currentTradingPeriod").getJSONObject("regular").getLong("start")*1000L;
   }
  }
  return 0;
 }
}
