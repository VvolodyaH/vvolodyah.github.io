package it.orbita.terminal;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.net.Uri;

public class Main extends Activity {
 Panel panel;
 TextView status;
 Button versionButton;
 void versionLabel(){
  if(versionButton==null)return;
  String name=Updates.available(this);
  boolean it=Lang.italian;
  versionButton.setEnabled(!Updates.busy);
  versionButton.setText(Updates.busy?(it?"Verifica in corso…":"Checking…"):
    !name.isEmpty()?(it?"Aggiorna a ":"Update to ")+name+" / GitHub":
    panel.p.getLong(Updates.LAST,0)==0?(it?"Controlla aggiornamenti":"Check for updates"):
    panel.p.getBoolean(Updates.OK,false)?(it?"App aggiornata · Ricontrolla":"Up to date · Check again"):
    (it?"Verifica fallita · Riprova":"Check failed · Retry"));
 }
 Button gps;
 final SharedPreferences.OnSharedPreferenceChangeListener observer=(prefs,key)->{
  if(Updates.LAST.equals(key))versionLabel();
  if(("fix".equals(key)||"posState".equals(key)||"town55".equals(key))&&status!=null)status.post(()->{if(!isFinishing()&&!isDestroyed())showStatus();});
 };
 void showStatus(){
  boolean on=panel.p.getBoolean("gps",false);
  SharedPreferences p=panel.p;
  String mode=Fix.background(this)?"AUTO":"HOME / APP";
  String msg=Fix.pending!=null?Lang.text("Ricerca in corso…"):Lang.status(p.getString("posState","In attesa"));
  boolean ok=Fix.valid(p);
  String last=ok?"\n"+p.getString("provider","GPS")+" · "+android.text.format.DateFormat.format("HH:mm",p.getLong("fix",0))+" · ±"+p.getInt("accuracy",0)+" m\n"+String.format(Lang.locale(),"%.4f   %.4f",p.getFloat("lat",0),p.getFloat("lon",0)):Lang.text("\nNessun fix valido · città di riserva");
  if(ok&&Fix.key(p).equals(p.getString("townKey55","")))last+="\n"+p.getString("town55","");
  status.setText(on?"POS / "+mode+"\n"+msg+last:Lang.text("POS / MANUALE · ")+p.getString("city","Nepi"));
 }
 void sync(){
  if(!Fix.allowed(this)&&panel.p.getBoolean("gps",false))Fix.disable(this);
  boolean on=panel.p.getBoolean("gps",false);
  gps.setText(on?Lang.text("Disattiva posizione"):Lang.text("Attiva posizione"));
  showStatus();
  Fix.schedule(this);
  if(on)Fix.check(this,null);
 }
 void enable(){
  if(!Fix.allowed(this)){requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION},83);return;}
  panel.p.edit().putBoolean("gps",true).remove("try55").apply();sync();
 }
 public void onRequestPermissionsResult(int n,String[] a,int[] r){
  super.onRequestPermissionsResult(n,a,r);
  if(n==87||n==88){selectSteps(n==87?1:2,false);return;}
  if(n==86){Toast.makeText(this,Fix.fine(this)?Lang.text("CELL / RF autorizzato"):Lang.text("Abilita la posizione precisa nei permessi Android"),1).show();return;}
  if(n==85){panel.p.edit().putBoolean("diary",checkSelfPermission(android.Manifest.permission.READ_CALENDAR)==0).apply();diaryLabel();return;}
  if(n==83&&Fix.allowed(this))enable();else if(n==83)Toast.makeText(this,Lang.text("Posizione non autorizzata. Resta attiva la città manuale."),1).show();
 }

 View preview;
 LinearLayout menu;
 int mint=0xff87ffc2;
 boolean full;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView text(String s,int size){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(mint);v.setTypeface(Typeface.MONOSPACE);v.setPadding(0,dp(8),0,dp(8));menu.addView(v);return v;
 }
 Button button(String s,View.OnClickListener l){
  Button b=new Button(this);b.setText(s);b.setTypeface(Typeface.MONOSPACE,1);b.setTextColor(0xff001511);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(mint));b.setOnClickListener(l);menu.addView(b,-1,dp(54));return b;
 }
 void toggle(String s,String key,boolean def){
  Switch v=new Switch(this);v.setText(s);v.setTextSize(16);v.setTextColor(Color.WHITE);v.setChecked(panel.p.getBoolean(key,def));v.setOnCheckedChangeListener((b,on)->{panel.p.edit().putBoolean(key,on).apply();Weather.next=0;});menu.addView(v,-1,dp(48));
 }
 Button stepButton;
 void stepLabel(){
  if(stepButton==null)return;
  int mode=Steps.mode(this);
  stepButton.setText(Lang.text("SYSLOG / Contapassi · ")+(mode==0?Lang.text("Attiva"):mode==1?"Health Connect":Lang.text("Sensore")));
 }
 void selectSteps(int mode,boolean ask){
  if(mode!=0&&!Steps.allowed(this,mode)){
   if(ask)requestPermissions(new String[]{mode==1?Steps.HEALTH:Steps.ACTIVITY},mode==1?87:88);
   else Toast.makeText(this,Lang.text("Permesso mancante. Puoi autorizzarlo dalle impostazioni Android."),1).show();
   return;
  }
  Steps.live.set(this,mode);stepLabel();
 }
 void chooseSteps(){
  boolean health=Steps.health(this);
  String[] options=health?new String[]{"Health Connect",Lang.text("Sensore del telefono"),Lang.text("Disattiva")}:new String[]{Lang.text("Sensore del telefono"),Lang.text("Disattiva")};
  new AlertDialog.Builder(this).setTitle(Lang.text("Passi di oggi · SYSLOG")).setItems(options,(dialog,i)->{
   int mode=i==options.length-1?0:health&&i==0?1:2;
   selectSteps(mode,true);
  }).show();
 }
 public void onCreate(Bundle b){
  super.onCreate(b);if(Home.compact(this)&&!getIntent().getBooleanExtra("config",false)){startActivity(new Intent(this,Cover.class));finish();return;}panel=new Panel(this);full=b!=null&&b.getBoolean("full");
  preview=new View(this){
   protected void onDraw(Canvas c){panel.draw(c,getWidth(),getHeight());postInvalidateDelayed(55);}
  };
  preview.setOnClickListener(v->{if(full)panel.tap();else{full=true;show();}});
  show();
 }
 void choose(){
  new AlertDialog.Builder(this).setTitle(Lang.text("Canale iniziale")).setItems(panel.titles,(d,index)->{
   panel.p.edit().putInt("channel",index).apply();panel.change(index);
   channelButton.setText(Lang.text("Avvio / ")+panel.titles[index]);
  }).show();
 }
 Button channelButton,agendaButton,lockButton;
 void lockLabel(){if(lockButton!=null)lockButton.setText(panel.p.getBoolean("cleanLock",false)?Lang.text("Disattiva Orbita sul blocco"):android.provider.Settings.canDrawOverlays(this)?Lang.text("Attiva Orbita sul blocco"):Lang.text("Blocco / Autorizza Orbita"));}
 void diaryLabel(){if(agendaButton!=null)agendaButton.setText(panel.p.getBoolean("diary",false)&&checkSelfPermission(android.Manifest.permission.READ_CALENDAR)==0?Lang.text("Disattiva agenda"):Lang.text("Attiva agenda locale"));}
 void readFeed(){
  java.util.ArrayList<Wire.Item> entries=new java.util.ArrayList<>();
  java.util.ArrayList<String> choices=new java.util.ArrayList<>();
  for(int n=6;n<14;n++)for(Wire.Item x:panel.pages[n]){
   if(x.link.isEmpty())continue;
   entries.add(x);choices.add(x.src+"  "+x.stamp()+"\n"+x.title+"  "+x.detail);
  }
  if(entries.isEmpty()){Toast.makeText(this,Lang.text("Nessun dato disponibile"),0).show();return;}
  new AlertDialog.Builder(this).setTitle(Lang.text("Apri la fonte nel browser")).setItems(choices.toArray(new String[0]),(d,n)->{
   try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(entries.get(n).link)));}catch(Exception ignored){}
  }).show();
 }
 void candleLabel(Button b){
  String pin=panel.p.getString(Markets.KEY,"");
  b.setText(Lang.text("Candele / ")+(pin.isEmpty()?Lang.text("Rotazione"):pin));
 }
 void selectCandle(Button b,String pin){
  panel.p.edit().putString(Markets.KEY,pin).apply();
  candleLabel(b);panel.last=-5000;panel.rev=-1;
  Toast.makeText(this,pin.isEmpty()?Lang.text("Rotazione ripristinata"):Lang.text("Grafico a candele · ")+pin,Toast.LENGTH_SHORT).show();
 }
 void candleMenu(Button b,EditText watch){
  String symbols;
  try{symbols=Markets.checked(watch.getText().toString());}
  catch(IllegalArgumentException ex){watch.setError(ex.getMessage());return;}
  String[] options=Markets.options(symbols,panel.p.getString(Markets.KEY,""));
  String[] labels=new String[options.length+1];
  labels[0]=Lang.text("Rotazione · candele S&P 500");
  for(int i=0;i<options.length;i++)labels[i+1]=options[i].equals("^GSPC")?"S&P 500 · ^GSPC":options[i];
  new AlertDialog.Builder(this).setTitle(Lang.text("MARKET / TAPE · Grafico fisso"))
   .setItems(labels,(d,i)->selectCandle(b,i==0?"":options[i-1])).show();
 }
 void addMarket(String ticker,String info,EditText watch,Button chart){
  new AlertDialog.Builder(this).setTitle(info)
   .setItems(new String[]{Lang.text("Aggiungi ai seguiti"),Lang.text("Aggiungi e fissa il grafico"),Lang.text("Solo grafico a candele")},(d,i)->{
    if(i!=2){
     try{
      String symbols=Markets.checked(watch.getText().toString()+","+ticker);
      watch.setText(symbols);panel.p.edit().putString("watch",symbols).apply();
     }catch(IllegalArgumentException ex){watch.setError(ex.getMessage());Toast.makeText(this,ex.getMessage(),1).show();return;}
    }
    if(i>0)selectCandle(chart,ticker);
    else Toast.makeText(this,Lang.text("Elenco salvato · ")+ticker,0).show();
   }).show();
 }
 void lookup(EditText search,EditText watch,Button chart,Button find){
  String value=Markets.normalize(search.getText().toString());
  if(value.isEmpty()){search.setError(Lang.text("Inserisci un ISIN o un simbolo"));return;}
  if(Markets.symbol(value)){
   addMarket(value,value+Lang.text(" · Simbolo manuale"),watch,chart);return;
  }
  if(!Markets.isin(value)){search.setError(Lang.text("ISIN non valido. Verifica le 12 cifre e lettere."));return;}
  if(!panel.p.getBoolean("data3",true)){search.setError(Lang.text("Attiva Dati online per la ricerca ISIN"));return;}
  find.setEnabled(false);find.setText(Lang.text("Ricerca in corso…"));
  Radio.pool.execute(()->{
   java.util.List<Markets.Hit> found=null;
   try{
    String url="https://query1.finance.yahoo.com/v1/finance/search?q="+value+"&quotesCount=20&newsCount=0&enableFuzzyQuery=false";
    found=Markets.results(new String(Feeds.read(url,350000),"UTF-8"));
   }catch(Exception ignored){}
   java.util.List<Markets.Hit> hits=found;
   runOnUiThread(()->{
    if(isDestroyed()||isFinishing())return;
    find.setEnabled(true);find.setText(Lang.text("Cerca ISIN / Aggiungi simbolo"));
    if(!find.isAttachedToWindow()||!value.equals(Markets.normalize(search.getText().toString())))return;
    if(hits==null||hits.isEmpty()){
     search.setError(hits==null?Lang.text("Ricerca non disponibile. Riprova o inserisci il ticker."):Lang.text("Nessun risultato. Usa il simbolo Yahoo della borsa desiderata."));return;
    }
    String[] choices=new String[hits.size()];
    for(int j=0;j<hits.size();j++)choices[j]=hits.get(j).text;
    new AlertDialog.Builder(this).setTitle(value+Lang.text(" · Verifica titolo e borsa"))
     .setItems(choices,(d,j)->addMarket(hits.get(j).ticker,hits.get(j).text,watch,chart))
     .setNegativeButton(Lang.text("Annulla"),null).show();
   });
  });
 }
 void wireSettings(){
  text(Lang.text("BOLLETTINI / 03"),20);
  button(Lang.text("Leggi notizie e apri le fonti"),v->readFeed());
  toggle(Lang.text("Banda mercati e notizie"),"band",true);
  toggle(Lang.text("Dati online dei nuovi canali"),"data3",true);
  String[] menuLabels=Wire.buttons();
  for(int j=0;j<menuLabels.length;j++)toggle(menuLabels[j],"wire"+(6+j),true);
  text(Lang.text("Titoli seguiti · fino a 10 simboli Yahoo Finance separati da virgole"),14);
  EditText watch=new EditText(this);watch.setText(panel.p.getString("watch",Wire.defaults));watch.setSingleLine();menu.addView(watch);
  Button chart=button("",v->candleMenu((Button)v,watch));candleLabel(chart);
  text(Lang.text("Quotazioni ogni 15 minuti con Orbita visibile. Candele giornaliere su un mese. In modalità fissa gli altri titoli restano nella banda MKT."),14);
  EditText search=new EditText(this);search.setSingleLine();search.setHint(Lang.text("ISIN o ticker Yahoo, es. SWDA.MI"));menu.addView(search);
  button(Lang.text("Cerca ISIN / Aggiungi simbolo"),v->lookup(search,watch,chart,(Button)v));
  text(Lang.text("La ricerca invia l’ISIN a Yahoo Finance. Verifica il mercato proposto. Per un’altra borsa puoi usare il ticker esatto. Le aggiunte salvano anche le modifiche all’elenco."),14);
  text(Lang.text("ANSA Lazio · dai precedenza ai titoli con questa parola. Il filtro rimane sul dispositivo."),14);
  EditText town=new EditText(this);town.setText(panel.p.getString("newsCity","Nepi"));town.setSingleLine();town.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});menu.addView(town);
  toggle(Lang.text("Notizie ANSA Lazio"),"lazio",true);
  button(Lang.text("Salva titoli e filtro"),v->{
   String symbols;
   try{symbols=Markets.checked(watch.getText().toString());}
   catch(IllegalArgumentException ex){watch.setError(ex.getMessage());return;}
   watch.setText(symbols);
   panel.p.edit().putString("watch",symbols).putString("newsCity",town.getText().toString().trim()).apply();
   Toast.makeText(this,Lang.text("Preferenze aggiornate"),0).show();
  });
  text(Lang.text("Agenda facoltativa. Sullo sfondo comparirà solo l’orario del prossimo appuntamento. Nessun titolo o dettaglio personale viene trasmesso."),14);
  agendaButton=button(Lang.text("Attiva agenda locale"),v->{
   if(panel.p.getBoolean("diary",false))panel.p.edit().putBoolean("diary",false).apply();
   else if(checkSelfPermission(android.Manifest.permission.READ_CALENDAR)==0)panel.p.edit().putBoolean("diary",true).apply();
   else requestPermissions(new String[]{android.Manifest.permission.READ_CALENDAR},85);
   diaryLabel();
  });diaryLabel();
  text(Lang.text("Uso personale. I simboli vengono inviati a Yahoo Finance. Il filtro delle notizie resta sul dispositivo. Le quotazioni possono essere differite. Open-Meteo riceve anche la zona per la qualità dell’aria con meteo online attivo. Gli eventi sono informativi. Per emergenze consulta i canali ufficiali."),14);
 }
 void flexMenu(){
  LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(dp(20),dp(8),dp(20),dp(8));
  ScrollView scroll=new ScrollView(this);scroll.addView(layout);
  TextView info=new TextView(this);info.setTextColor(mint);info.setTextSize(15);
  info.setText(Lang.text("1   In Impostazioni Samsung → Schermo esterno → Widget cerca Orbita 83 Flex. Mostra ora, data e Terra. Tocca il widget per provare ad aprire il terminale.\n\n2   Per la versione animata apri Good Lock → MultiStar → I ♡ Galaxy Foldable → Launcher Widget. Seleziona Orbita Flex e abilita il widget Launcher. A telefono chiuso apri il widget e tocca l’icona. Se compare solo Orbita 83, scegli quella.\n\nLa disponibilità dipende da One UI. La prova interna mostra le proporzioni del display esterno."));
  TextView help=new TextView(this);help.setTextColor(mint);
  help.setText(Lang.text("FLEX AUTOMATICO  /  BETA\nAttiva il servizio per aprire Flex a telefono chiuso e sbloccato. Il permesso sopra altre app serve per richiamare Flex. L’accesso ai dati di utilizzo consente di riconoscere il ritorno alla Home Samsung. Orbita verifica le attività recenti in locale e non salva la cronologia delle app. La Home di sistema può comparire brevemente. Per uscire tieni premuto lo sfondo e disattiva il servizio."));
  layout.addView(help);
  Button overlay=new Button(this),usage=new Button(this),auto=new Button(this);
  TextView diag=new TextView(this);diag.setTextColor(0xffffb180);diag.setTextSize(13);
  Runnable labels=()->{
   overlay.setText(android.provider.Settings.canDrawOverlays(this)?Lang.text("1   Sopra altre app · OK"):Lang.text("1   Consenti sopra altre app"));
   usage.setText(FlipAgent.access(this)?Lang.text("2   Dati di utilizzo · OK"):Lang.text("2   Consenti dati di utilizzo"));
   auto.setText(FlipAgent.enabled(this)?Lang.text("Disattiva Flex automatico"):Lang.text("3   Attiva Flex automatico"));
   diag.setText(FlipAgent.status(this));
  };
  overlay.setOnClickListener(v->{try{startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}catch(Exception e){startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}});
  usage.setOnClickListener(v->{try{startActivity(new Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS));}catch(Exception e){startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}});
  auto.setOnClickListener(v->{
   if(FlipAgent.enabled(this))FlipAgent.set(this,false);
   else if(!android.provider.Settings.canDrawOverlays(this)){overlay.performClick();return;}
   else{
    FlipAgent.set(this,true);
    if(!FlipAgent.access(this))Toast.makeText(this,Lang.text("Per rilevare la Home Samsung attiva anche i dati di utilizzo"),1).show();
   }
   labels.run();
  });
  layout.addView(overlay);layout.addView(usage);layout.addView(auto);layout.addView(diag);
  labels.run();
  Runnable update=new Runnable(){public void run(){if(!diag.isAttachedToWindow())return;labels.run();diag.postDelayed(this,1500);}};
  Switch stack=new Switch(this);stack.setText(Lang.text("Apri le app nello stesso schermo"));stack.setChecked(panel.p.getBoolean("flexStack",true));
  stack.setOnCheckedChangeListener((v,on)->panel.p.edit().putBoolean("flexStack",on).apply());layout.addView(stack,-1,dp(54));
  Switch handle=new Switch(this);handle.setText(Lang.text("Pulsante di ritorno 83"));
  handle.setChecked(panel.p.getBoolean("flexReturn",false)&&android.provider.Settings.canDrawOverlays(this));
  handle.setOnCheckedChangeListener((v,on)->{
   if(on&&!android.provider.Settings.canDrawOverlays(this)){
    v.setChecked(false);
    try{startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
    catch(RuntimeException e){Toast.makeText(this,Lang.text("Apri il permesso Mostra sopra altre app"),1).show();}
    return;
   }
   panel.p.edit().putBoolean("flexReturn",on).apply();if(!on)FlexReturn.clear();
  });layout.addView(handle,-1,dp(48));
  TextView note=new TextView(this);note.setText(Lang.text("Usa Indietro per tornare a Orbita Flex. Il tasto Home rimane sotto il controllo di One UI. Per il pulsante 83 consenti la visualizzazione sopra altre app, poi riattiva l’opzione. Appare sul display compatto dopo un avvio da Flex. Trascina per spostarlo, tieni premuto per nasconderlo. Alcune app bloccano le sovrapposizioni."));note.setTextColor(0xffffb180);layout.addView(note);
  layout.addView(info);
  Switch dock=new Switch(this);dock.setText(Lang.text("Barra preferiti sul Flip"));dock.setChecked(panel.p.getBoolean("coverDock",true));dock.setOnCheckedChangeListener((v,on)->panel.p.edit().putBoolean("coverDock",on).apply());layout.addView(dock,-1,dp(50));
  TextView pad=new TextView(this);layout.addView(pad);SeekBar bar=new SeekBar(this);bar.setMax(72);
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar b,int n,boolean user){pad.setText(Lang.text("Margine fotocamere   ")+n+" dp");if(user)panel.p.edit().putInt("coverInset",n).apply();}
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){FlexWidget.sync(Main.this);}
  });
  int n=panel.p.getInt("coverInset",38);bar.setProgress(n);pad.setText(Lang.text("Margine fotocamere   ")+n+" dp");layout.addView(bar,-1,dp(44));
  Button preview=new Button(this);preview.setText(Lang.text("Prova Orbita Flex"));preview.setOnClickListener(v->startActivity(new Intent(this,Cover.class)));layout.addView(preview);
  Button good=new Button(this);good.setText(Lang.text("Apri Good Lock"));good.setOnClickListener(v->{
   try{Intent app=getPackageManager().getLaunchIntentForPackage("com.samsung.android.goodlock");
    startActivity(app!=null?app:new Intent(Intent.ACTION_VIEW,Uri.parse("https://galaxystore.samsung.com/detail/com.samsung.android.goodlock")));
   }catch(Exception e){Toast.makeText(this,Lang.text("Cerca Good Lock nel Galaxy Store"),1).show();}
  });layout.addView(good);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("ORBITA / FLEX").setView(scroll).setPositiveButton(Lang.text("Chiudi"),null).show();
  dialog.setOnDismissListener(d->diag.removeCallbacks(update));diag.postDelayed(update,800);
 }
 void show(){
  if(preview.getParent()!=null)((ViewGroup)preview.getParent()).removeView(preview);
  Surface.bars(this);if(full){setContentView(Surface.safe(this,preview));return;}
  getWindow().getDecorView().setSystemUiVisibility(0);
  ScrollView s=new ScrollView(this);s.setBackgroundColor(0xff030c0a);
  menu=new LinearLayout(this);menu.setOrientation(1);s.addView(menu);
  s.setOnApplyWindowInsetsListener((v,i)->{int pad=Math.max(dp(20),(v.getResources().getDisplayMetrics().widthPixels-dp(520))/2);int[] edges=Surface.edges(i);v.setPadding(pad+edges[0],edges[1]+dp(8),pad+edges[2],edges[3]+dp(20));return i;});
  text("ORBITA  /  83   REV.67",26);
  versionButton=button("",v->{
   if(Updates.available(this).isEmpty()){Updates.check(this,true);versionLabel();}
   else try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(Updates.SITE)));}
   catch(ActivityNotFoundException ex){Toast.makeText(this,Updates.SITE,Toast.LENGTH_LONG).show();}
  });
  versionLabel();
  button(Lang.text("Flip / Configura schermo esterno"),v->flexMenu());
  button(Lang.text("Prova Home Orbita"),v->startActivity(new Intent(this,Home.class).putExtra("trial",true)));
  button(Lang.text("Scegli Home predefinita"),v->{try{startActivity(new Intent(android.provider.Settings.ACTION_HOME_SETTINGS));}catch(Exception e){startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}});
  text(Lang.text("Home e Flex · Tocca uno spazio vuoto nella barra per assegnare un’app. Tieni premuta un’icona per cambiarla o rimuoverla. Scorri verso l’alto per la griglia. Tieni premuto lo sfondo per le impostazioni."),14);
  lockButton=button("",v->{
   if(panel.p.getBoolean("cleanLock",false))Wake.enable(this,false);
   else if(!android.provider.Settings.canDrawOverlays(this)){
    try{startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}catch(Exception e){startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}
   }else Wake.enable(this,true);
   lockLabel();
  });lockLabel();
  text(Lang.text("Blocco sperimentale · Consenti a Orbita di comparire sopra altre app, poi torna e attiva il blocco. Usa un servizio con notifica. Chiunque può vedere i dati del terminale, inclusa la posizione. Disattiva prima CleanLock. Scorri in alto o tocca due volte per lo sblocco Android."),14);
  text(Lang.text("Per l’orologio a schermo spento attiva Always On Display nelle impostazioni Samsung e scegli Sempre, se disponibile."),14);
  button(Lang.text("Imposta sfondo animato"),v->{
   try{startActivity(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(this,Orbit.class)));}
   catch(Exception e){try{startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));}catch(Exception ex){Toast.makeText(this,Lang.text("Apri Sfondi animati dalle impostazioni Android"),1).show();}}
  });
  text(Lang.text("Tocca per ingrandire, poi tocca per cambiare canale"),13);
  menu.addView(preview,-1,dp(308));
  String[] names={Lang.text("Fosforo verde"),Lang.text("Ambra"),Lang.text("Ghiaccio")};
  button("CRT  /  "+names[panel.p.getInt("theme",0)],v->{int n=(panel.p.getInt("theme",0)+1)%3;panel.p.edit().putInt("theme",n).apply();((Button)v).setText("CRT  /  "+names[n]);});
  text(Lang.text("Oscuramento dietro le icone"),15);
  SeekBar bar=new SeekBar(this);bar.setMax(75);bar.setProgress(panel.p.getInt("shade",15));bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int n,boolean u){panel.p.edit().putInt("shade",n).apply();}
   public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
  });menu.addView(bar,-1,dp(46));
  channelButton=button(Lang.text("Avvio / ")+panel.titles[panel.p.getInt("channel",0)],v->choose());
  stepButton=button("",v->chooseSteps());stepLabel();
  text(Lang.text("Azzeramento a mezzanotte locale. Health Connect legge il totale di oggi quando disponibile. Il sensore conta dalla prima lettura e può perdere passi in pausa. Dati solo sul dispositivo."),14);
  wireSettings();
  toggle(Lang.text("Adatta luminosità CRT"),"light",true);
  toggle("HF / PROPAGATION · WSPR.live","hf60",true);
  text(Lang.text("Ricezioni HF mondiali su 9 bande. Campione di 10 minuti aggiornato ogni 5 minuti durante la rotazione. Il filtro entro 150 km usa la posizione solo sul dispositivo."),14);
  toggle(Lang.text("CELL / RF · Segnale LTE e 5G"),"cell60",true);
  text(Lang.text("Richiede la posizione precisa di Android. Il grafico mostra gli ultimi 48 campioni RSRP. Le celle restano in memoria locale. I trattini indicano dati mancanti."),14);
  button(Lang.text("CELL / RF · Permesso posizione precisa"),v->{
   if(!Fix.fine(this))requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION},86);
   else Toast.makeText(this,Lang.text("Posizione precisa già autorizzata"),0).show();
  });
  toggle(Lang.text("WLAN / Rileva dispositivi ogni 5 min"),"lanAuto",true);
  text(Lang.text("WLAN / LINK mostra telefono, gateway e dispositivi rilevati tramite mDNS e SSDP. I nuovi indirizzi appaiono nel SYSLOG. Per leggere SSID e BSSID abilita la posizione precisa. NAV mostra i satelliti GPS usati / ricevuti al rilevamento. I trattini indicano dati mancanti."),14);
  toggle(Lang.text("Rotazione canali · 36 s"),"rotate",true);
  toggle(Lang.text("Eventi automatici"),"events",true);
  toggle(Lang.text("USGS, NOAA e orbita ISS"),"feeds",true);
  toggle(Lang.text("Radar locale RainViewer"),"rain",true);
  toggle(Lang.text("Glitch CRT"),"glitch",true);toggle(Lang.text("Aerei entro 100 km"),"air",true);toggle(Lang.text("Bussola radar"),"compass",true);toggle(Lang.text("Risparmio energetico · 8 fps"),"eco",false);toggle(Lang.text("Meteo online"),"web",true);
  status=text("",15);
  text(Lang.text("Posizione per Terra, meteo e radar. GPS e rete per massimo 30 s. NET accettata solo entro ±100 m. Per spostamenti oltre 2 km serve GPS o FUSED preciso. Controllo orario, nuovo tentativo dopo 5 min se fallisce con Home, Flex o app visibili. Disattiva per eliminare la posizione."),14);
  button(Lang.text("Aggiorna posizione ora"),v->{
   if(!panel.p.getBoolean("gps",false)||!Fix.allowed(this))enable();
   else Fix.check(this,null,true);
   showStatus();
  });
  button(Lang.text("Localizzazione Android"),v->{try{startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));}catch(Exception ignored){}});
  Switch nameOption=new Switch(this);nameOption.setText(Lang.text("Mostra comune nel meteo"));nameOption.setChecked(panel.p.getBoolean("townOpt",false));
  nameOption.setOnCheckedChangeListener((v,on)->{
   panel.p.edit().putBoolean("townOpt",on).remove("town55").remove("townKey55").apply();
   if(on)Fix.town(this);showStatus();
  });menu.addView(nameOption,-1,dp(48));
  text(Lang.text("Opzionale. Il servizio geografico Android può inviare le coordinate arrotondate a due decimali al suo fornitore. Senza nome disponibile resta la sigla della fonte. Il filtro ANSA Lazio è manuale."),13);
  gps=button(Lang.text("Attiva posizione"),v->{if(panel.p.getBoolean("gps",false)){Fix.disable(this);sync();}else enable();});
  if(Build.VERSION.SDK_INT>=29){
   text(Lang.text("Per tentare gli aggiornamenti anche in background scegli Autorizzazioni → Posizione → Consenti sempre. Android può ritardarli. Con il permesso durante l’uso basta tenere visibile Home, Flex o Orbita."),14);
   button(Lang.text("Permessi Android"),v->startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))));
  }
  text(Lang.text("Città di riserva"),16);
  EditText city=new EditText(this);city.setSingleLine();city.setText(panel.p.getString("city","Nepi"));city.setHint(Lang.text("Città"));city.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});menu.addView(city);
  button(Lang.text("Aggiorna località"),v->{String name=city.getText().toString().trim();if(name.length()<2){city.setError(Lang.text("Inserisci una città"));return;}panel.p.edit().putString("city",name).remove("time").apply();Weather.next=0;panel.last=-5000;Toast.makeText(this,Lang.text("Località salvata"),0).show();});
  text(Lang.text("Open-Meteo riceve le coordinate arrotondate a due decimali oppure la città di riserva se manca una posizione recente. Con il meteo attivo, il radar invia a RainViewer le coordinate arrotondate a due decimali. Il radar aereo invia ad adsb.lol la zona arrotondata a un decimo di grado. Per evitare le richieste disattiva Dati online dei nuovi canali, Meteo online, USGS, NOAA e orbita ISS e Aerei entro 100 km. Terra Natural Earth. Dati USGS, NOAA SWPC e CelesTrak. I comandi e i dump sono scenografici. I passaggi ISS sopra 10° sono stime geometriche."),14).setTextColor(0xffb0c9bc);
  text(Lang.text("Meteo e geocodifica · Open-Meteo / GeoNames ↗"),13).setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://open-meteo.com/")));}catch(Exception ignored){}});
  text(Lang.text("AIR · MAG segue il nord magnetico, TRUE indica nord geografico fisso. GPS usa il rilevamento, CITY la città di riserva. Quota in metri, velocità al suolo in km/h. Dati parziali e differiti, solo per uso illustrativo."),14);
  text(Lang.text("Dati © adsb.lol · ODbL 1.0 ↗"),13).setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.adsb.lol/docs/open-data/api")));}catch(Exception ignored){}});
  text("Radar © RainViewer ↗",13).setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.rainviewer.com/")));}catch(Exception ignored){}});
  setContentView(s);sync();
 }
 public void onBackPressed(){if(full){full=false;show();}else super.onBackPressed();}
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("full",full);}
 protected void onResume(){super.onResume();Updates.check(this,false);versionLabel();Fix.foreground(this,true);FlipAgent.config=Home.compact(this);
  if(getIntent().getBooleanExtra("showFlex",false)){getIntent().removeExtra("showFlex");flexMenu();}
  if(FlipAgent.enabled(this)&&FlipAgent.instance==null)FlipAgent.set(this,true);
  lockLabel();panel.p.registerOnSharedPreferenceChangeListener(observer);panel.listen(true);if(gps!=null)sync();else if(panel.p.getBoolean("gps",false))Fix.check(this,null);preview.invalidate();}
 protected void onPause(){FlipAgent.config=false;FlipAgent.notifyChange();panel.p.unregisterOnSharedPreferenceChangeListener(observer);Fix.foreground(this,false);panel.listen(false);super.onPause();}
}
