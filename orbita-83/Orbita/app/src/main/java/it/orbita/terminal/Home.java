package it.orbita.terminal;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Home extends Activity {
 Surface wall;
 FrameLayout root;
 LinearLayout drawer,dock;
 boolean flip;
 static final int DOCK_SIZE=6;
 int slot=-1;
 SharedPreferences prefs;
 LauncherApps launch;
 ArrayList<Entry> apps=new ArrayList<>();
 int iconPx;
 static class Entry{
  LauncherActivityInfo app;String name,key,image,counter;long installed,opens;
  Entry(LauncherActivityInfo a,int px){app=a;installed=a.getFirstInstallTime();name=a.getLabel().toString();key=a.getComponentName().flattenToString();counter="opens58/"+a.getComponentName().getPackageName();image=key+"|"+a.getApplicationInfo().sourceDir+"|"+px;}
  public String toString(){return name;}
 }
 static boolean compact(Activity a){
  android.util.DisplayMetrics m=a.getResources().getDisplayMetrics();
  int w=Math.max(m.widthPixels,m.heightPixels);
  return w<=Math.min(m.widthPixels,m.heightPixels)*1.34f&&w/m.density<530;
 }
 class Tile extends View implements IconQueue.Target<Bitmap>{
  Paint p=new Paint(3);
  Bitmap icon;
  final Rect dest=new Rect();
  volatile String bound;
  public String iconKey(){return bound;}
  public void receive(Bitmap bitmap){icon=bitmap;postInvalidateOnAnimation();}
  int color; String title; boolean small;
  Tile(boolean small){super(Home.this);this.small=small;p.setTypeface(Typeface.MONOSPACE);}
  void bind(Entry a,String fallback){
   bound=a==null?null:a.image;
   icon=a==null?null:AppIcons.get(a.image,a.app,iconPx,this);
   title=a==null?fallback:a.name;
   color=0xff87ffc2;
   setContentDescription(title.isEmpty()?Lang.text("Posto libero. Tocca per scegliere un’app"):title);invalidate();
  }
  protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
  protected void onDraw(Canvas c){
   if(title.isEmpty()&&icon==null&&!isPressed()&&!isFocused())return;
   float w=getWidth(),h=getHeight(),x=w/2,y=h*.405f,r=Math.min(w*.44f,h*.375f),j=r*.38f;
   p.setColor(isPressed()||isFocused()?0xff205842:0xff09241c);
   c.drawRoundRect(x-r,y-r,x+r,y+r,dp(6),dp(6),p);
   p.setColor(color);p.setStrokeWidth(dp(1));
   for(int a=-1;a<=1;a+=2)for(int b=-1;b<=1;b+=2){
    float u=x+r*a,v=y+r*b;c.drawLine(u,v,u-a*j,v,p);c.drawLine(u,v,u,v-b*j,p);
   }
   int q=(int)(r*.8f);
   if(icon!=null){dest.set((int)x-q,(int)y-q,(int)x+q,(int)y+q);c.drawBitmap(icon,null,dest,p);}
   else if(bound!=null){p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(16));c.drawText(title.isEmpty()?"·":title.substring(0,title.offsetByCodePoints(0,1)),x,y-(p.descent()+p.ascent())/2,p);}
   else{c.drawLine(x-j,y,x+j,y,p);c.drawLine(x,y-j,x,y+j,p);}
   p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(small?9:11));
   int n=p.breakText(title,true,w-dp(3),null);
   c.drawText(n<title.length()?title.substring(0,Math.max(0,n-1))+"…":title,x,h-dp(2),p);
  }
 }
 int orderMode(){
  int mode=prefs.getInt("order58",prefs.getBoolean("recent",false)?AppOrder.DATE:AppOrder.ABC);
  return mode>=0&&mode<AppOrder.labels.length?mode:AppOrder.ABC;
 }
 void arrange(List<Entry> rows,int mode){
  if(mode==AppOrder.USE)for(Entry a:rows)a.opens=prefs.getLong(a.counter,0);
  AppOrder.sort(rows,mode,a->a.installed,a->a.opens);
 }
 // Home and Flex both dispatch launches on the main thread.
 void opened(Entry a,Display display){
  prefs.edit().putLong(a.counter,AppOrder.increment(prefs.getLong(a.counter,0))).apply();
  if(flip&&display!=null)try{FlexReturn.attach(this,display);}catch(RuntimeException ignored){}
 }
 void start(Entry a){
  close();ComponentName component=a.app.getComponentName();
  if(flip&&compact(this)&&FlipAgent.enabled(this)&&prefs.getBoolean("flexStack",true)){
   try{
    Display d=getWindowManager().getDefaultDisplay();
    ActivityOptions opts=ActivityOptions.makeBasic().setLaunchDisplayId(d.getDisplayId());
    launch.startMainActivity(component,android.os.Process.myUserHandle(),null,opts.toBundle());
    opened(a,d);return;
   }catch(RuntimeException ignored){}
  }
  if(flip||this instanceof ExternalHome){
   Display display=getWindowManager().getDefaultDisplay();
   Intent intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(component);
   if(prefs.getBoolean("flexStack",true)){
    try{
     ActivityOptions options=ActivityOptions.makeBasic();
     if(display.getDisplayId()!=Display.DEFAULT_DISPLAY)options.setLaunchDisplayId(display.getDisplayId());
     startActivity(intent,options.toBundle());
     opened(a,display);
     return;
    }catch(RuntimeException refused){
     try{startActivity(intent);opened(a,display);return;}
     catch(RuntimeException ignored){}
    }
   }
  }
  try{
   launch.startMainActivity(component,android.os.Process.myUserHandle(),null,null);
   opened(a,flip?getWindowManager().getDefaultDisplay():null);
  }catch(RuntimeException e){Toast.makeText(this,"Cannot open this app on this display",0).show();reload();}
 }
 void actions(Entry a){
  String pkg=a.app.getComponentName().getPackageName();
  android.net.Uri uri=android.net.Uri.fromParts("package",pkg,null);
  boolean system=(a.app.getApplicationInfo().flags&ApplicationInfo.FLAG_SYSTEM)!=0;
  String[] labels=system?new String[]{"Open","App info","Notifications","Share Play Store link"}:
   new String[]{"Open","App info","Notifications","Share Play Store link","Uninstall…"};
  new AlertDialog.Builder(this).setTitle(a.name).setItems(labels,(d,which)->{
   Intent action;
   switch(which){
    case 0:start(a);return;
    case 1:action=new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,uri);break;
    case 2:action=new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,pkg);break;
    case 3:action=Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,"https://play.google.com/store/apps/details?id="+pkg),"Share link");break;
    default:action=new Intent(Intent.ACTION_UNINSTALL_PACKAGE,uri);
   }
   try{startActivity(action);}catch(RuntimeException e){
    try{startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,uri));}
    catch(RuntimeException ignored){Toast.makeText(this,"Action unavailable",0).show();}
   }
  }).show();
 }
 int revision;
 void reload(){
  final int token=++revision;
  new Thread(()->{
   ArrayList<Entry> list=new ArrayList<>();
   try{
    for(LauncherActivityInfo a:launch.getActivityList(null,android.os.Process.myUserHandle()))
     if(!a.getComponentName().getPackageName().equals(getPackageName()))list.add(new Entry(a,iconPx));
   }catch(RuntimeException ignored){return;}
   list.sort((a,b)->a.name.compareToIgnoreCase(b.name));
   runOnUiThread(()->{
    if(token!=revision||isDestroyed())return;
    boolean same=apps.size()==list.size();
    for(int i=0;same&&i<list.size();i++){
     Entry x=apps.get(i),y=list.get(i);
     same=x.image.equals(y.image)&&x.name.equals(y.name)&&x.installed==y.installed;
    }
    if(same)return;
    apps=list;favorites();if(refresh!=null)refresh.run();
    ArrayList<Entry> order=new ArrayList<>(list);
    arrange(order,orderMode());
    HashMap<String,Entry> index=new HashMap<>();
    for(Entry a:list)index.put(a.key,a);
    for(int i=0;i<16;i++){
     Entry a=index.get(prefs.getString("fav"+i,""));
     if(a!=null)AppIcons.get(a.image,a.app,iconPx,null);
    }
    int count=Math.min(order.size(),AppIcons.budget/(iconPx*iconPx*4)/2);
    for(int i=0;i<count;i++){
     Entry a=order.get(i);AppIcons.get(a.image,a.app,iconPx,null);
    }
   });
  }).start();
 }
 Runnable refresh;
 void favorites(){
  dock.removeAllViews();
  HashMap<String,Entry> index=new HashMap<>();
  for(Entry a:apps)index.put(a.key,a);
  HashSet<String> used=new HashSet<>();
  String[] hints={"dialer|telefono|phone","messag|whatsapp|sms","chrome|browser|firefox|internet","camera|fotocamera","gallery|galleria|photos|foto"};
  for(int i=0;i<DOCK_SIZE;i++)used.add(prefs.getString("pin"+i,""));
  for(int i=0;i<DOCK_SIZE;i++){
   final int k=i;Entry found=index.get(prefs.getString("pin"+i,""));
   if(i<hints.length&&found==null&&!(prefs.contains("pin"+i)&&prefs.getString("pin"+i,"").isEmpty())){
    for(Entry a:apps)if(!used.contains(a.key)&&(a.name+" "+a.key).toLowerCase(Locale.ROOT).matches(".*("+hints[i]+").*")){found=a;break;}
    if(found==null)for(Entry a:apps)if(!used.contains(a.key)){found=a;break;}
    if(found!=null){used.add(found.key);prefs.edit().putString("pin"+i,found.key).apply();}
   }
   final Entry app=found;Tile v=new Tile(true);v.bind(app,"");
   v.setOnClickListener(t->{if(app==null)open(k);else start(app);});
   v.setOnLongClickListener(t->{open(k);return true;});
   dock.addView(v,new LinearLayout.LayoutParams(0,-1,1));
  }
 }
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 public void onCreate(Bundle b){
  super.onCreate(b);if(b!=null&&b.getBoolean("realFlex",false))getIntent().putExtra("realFlex",true);
  // The drawer is part of Home. Leave the dedicated cover activities and tablets alone.
  if(HomeOrientation.portrait(getClass()==Home.class,compact(this),
     getResources().getConfiguration().smallestScreenWidthDp,
     getWindowManager().getDefaultDisplay().getDisplayId()==Display.DEFAULT_DISPLAY)){
   setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
  }
  root=new FrameLayout(this);wall=new Surface(this);flip=this instanceof Cover||compact(this);
  iconPx=Math.min(160,dp(flip?36:46));
  prefs=getSharedPreferences("orbita",0);launch=getSystemService(LauncherApps.class);
  LinearLayout column=new LinearLayout(this);column.setOrientation(1);if(this instanceof Cover&&!compact(this)){
   android.util.DisplayMetrics m=getResources().getDisplayMetrics();
   int size=Math.min(dp(344),Math.min(m.widthPixels,m.heightPixels)-dp(24));
   size=Math.max(dp(120),size);
   root.addView(column,new FrameLayout.LayoutParams(size,Math.max(dp(110),size-dp(prefs.getInt("coverInset",38))),Gravity.CENTER));
  }else root.addView(column);
  root.setBackgroundColor(0xff020908);
  column.addView(wall,new LinearLayout.LayoutParams(-1,0,1));
  dock=new LinearLayout(this);column.addView(dock,-1,dp(flip?54:72));favorites();
  root.setOnApplyWindowInsetsListener((v,i)->{
   int[] e=Surface.edges(i);
   root.setPadding(e[0]+dp(4),Math.max(dp(4),e[1]),e[2]+dp(4),Math.max(dp(flip?prefs.getInt("coverInset",38):7),e[3]));return i;
  });setContentView(root);
  wall.setContentDescription(Lang.text("Scorri verso l’alto per le app. Tieni premuto per le impostazioni."));
  wall.setOnClickListener(v->wall.panel.tap());
  wall.setOnTouchListener(new View.OnTouchListener(){
   float x,y;
   public boolean onTouch(View v,MotionEvent e){
    switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:x=e.getX();y=e.getY();break;
     case MotionEvent.ACTION_UP:
      if(y-e.getY()>dp(52))open();
      else if(Math.hypot(x-e.getX(),y-e.getY())<dp(20)){
       if(e.getEventTime()-e.getDownTime()>=ViewConfiguration.getLongPressTimeout())settings();
       else v.performClick();
      }
    }
    return true;
   }
  });
  if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
 }
 void settings(){close();startActivity(new Intent(this,Main.class).putExtra("config",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));}
 void close(){
  if(drawer!=null){
   getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(drawer.getWindowToken(),0);
   refresh=null;root.removeView(drawer);drawer=null;wall.live(hasWindowFocus());
  }
  Surface.bars(this);
 }
 class Glitch extends LinearLayout {
  final Paint streak=new Paint();
  long begin=-1;
  Glitch(){super(Home.this);}
  protected void dispatchDraw(Canvas c){
   if(begin<0)begin=SystemClock.uptimeMillis();
   long ms=SystemClock.uptimeMillis()-begin;
   if(ms>=190||!prefs.getBoolean("glitch",true)||!android.animation.ValueAnimator.areAnimatorsEnabled()){super.dispatchDraw(c);return;}
   int phase=(int)(ms/31);
   float strength=1-ms/190f;
   c.save();c.translate((phase%2==0?1:-1)*dp(12)*strength,0);super.dispatchDraw(c);c.restore();
   for(int i=0;i<9;i++){
    int y=(i*173+phase*97)%Math.max(1,getHeight());
    streak.setColor(i%3==0?0xffff9456:0xff56ffbd);streak.setAlpha((int)(strength*100));
    c.drawRect(i%2==0?0:getWidth()*.33f,y,i%2==0?getWidth()*.86f:getWidth(),y+dp(1+i%4),streak);
   }
   postInvalidateOnAnimation();
  }
 }
 TextView control(String s,int color){
  TextView v=new TextView(this);v.setTypeface(Typeface.MONOSPACE,1);v.setTextSize(flip?11:13);
  v.setTextColor(color);v.setText(s);v.setGravity(Gravity.CENTER);v.setBackgroundColor(0xff0a271e);return v;
 }
 static final int MINT=0xff87ffc2,AMBER=0xffffa368;
 void open(){open(-1);}
 void open(int target){
  if(drawer!=null||getSystemService(KeyguardManager.class).isKeyguardLocked())return;
  slot=target;wall.live(false);
  drawer=new Glitch();drawer.setOrientation(1);drawer.setPadding(dp(4),dp(3),dp(4),dp(3));drawer.setBackgroundColor(0xff04120f);
  LinearLayout bar=new LinearLayout(this);
  TextView cfg=control("CFG",MINT),sort=control("",AMBER),exit=control("×",MINT);
  exit.setTextSize(23);exit.setContentDescription("Close");cfg.setOnClickListener(v->settings());exit.setOnClickListener(v->close());
  EditText q=new EditText(this);q.setSingleLine();q.setTextSize(14);q.setTypeface(Typeface.MONOSPACE);q.setTextColor(MINT);q.setHintTextColor(0xff7daa99);
  bar.addView(cfg,dp(43),-1);bar.addView(q,new LinearLayout.LayoutParams(0,-1,1));bar.addView(sort,dp(flip?58:86),-1);bar.addView(exit,dp(42),-1);
  drawer.addView(bar,-1,dp(46));
  if(target>=0&&target<DOCK_SIZE&&!prefs.getString("pin"+target,"").isEmpty()){
   TextView clear=control("CLEAR SLOT "+(target+1),AMBER);
   clear.setOnClickListener(v->{prefs.edit().putString("pin"+target,"").apply();favorites();close();});
   drawer.addView(clear,-1,dp(44));
  }
  ListView list=new ListView(this);list.setDivider(null);list.setItemsCanFocus(true);list.setCacheColorHint(0);
  drawer.addView(list,new LinearLayout.LayoutParams(-1,0,1));root.addView(drawer);
  class Rows extends BaseAdapter {
   ArrayList<Entry> rest=new ArrayList<>();
   Entry[] pins=new Entry[16];
   boolean split;
   int columns=flip?4:Math.max(4,Math.min(9,root.getWidth()/dp(80)));
   void update(){
    String search=q.getText().toString().trim().toLowerCase(Locale.ROOT);
    split=slot<0&&search.isEmpty();
    q.setHint(slot<0?"Search apps":slot<DOCK_SIZE?"Dock "+(slot+1):"Slot "+(slot-DOCK_SIZE+1));
    HashMap<String,Entry> map=new HashMap<>();
    for(Entry a:apps)map.put(a.key,a);
    HashSet<String> chosen=new HashSet<>();
    for(int k=0;k<16;k++){
     String key=prefs.getString("fav"+k,"");
     pins[k]=map.get(key);if(pins[k]!=null)chosen.add(key);
    }
    rest.clear();
    for(Entry a:apps)if((!split||!chosen.contains(a.key))&&a.name.toLowerCase(Locale.ROOT).contains(search))rest.add(a);
    int mode=orderMode();
    arrange(rest,mode);
    sort.setText(AppOrder.labels[mode]);
    sort.setContentDescription(AppOrder.names[mode]+". Tap to switch to "+AppOrder.names[AppOrder.next(mode)]);
    sort.setTooltipText(AppOrder.names[mode]);
    notifyDataSetChanged();
   }
   void choose(int k){
    slot=k+DOCK_SIZE;q.setText("");update();list.setSelection(0);
   }
   void select(Entry a){
    if(slot<0){start(a);return;}
    boolean dockMode=slot<DOCK_SIZE;int idx=dockMode?slot:slot-DOCK_SIZE;
    String prefix=dockMode?"pin":"fav";
    String old=prefs.getString(prefix+idx,"");
    SharedPreferences.Editor ed=prefs.edit();
    for(int k=0;k<(dockMode?DOCK_SIZE:16);k++)if(a.key.equals(prefs.getString(prefix+k,"")))ed.putString(prefix+k,old);
    ed.putString(prefix+idx,a.key).apply();
    if(dockMode){favorites();close();return;}
    slot=-1;q.setText("");q.clearFocus();getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(q.getWindowToken(),0);update();list.setSelection(0);
   }
   void edit(int k,Entry a){
    new AlertDialog.Builder(Home.this).setTitle(a.name).setItems(new String[]{"Replace or swap","Remove from favorites"},(d,i)->{
     if(i==0)choose(k);else{prefs.edit().remove("fav"+k).apply();update();}
    }).show();
   }
   public int getCount(){return (split?6:1)+(rest.size()+columns-1)/columns;}
   public long getItemId(int i){return i;}
   public Object getItem(int i){return i;}
   public boolean isEnabled(int i){return true;}
   public boolean areAllItemsEnabled(){return true;}
   public int getViewTypeCount(){return 2;}
   public int getItemViewType(int i){return i==0||(split&&i==5)?0:1;}
   public View getView(int pos,View old,ViewGroup parent){
    if(getItemViewType(pos)==0){
     String s=split&&pos==0?"01  /  FAVORITES   ·   4 × 4":slot>=0?"CHOOSE APP   /   CANCEL":(split?"02  /  OTHER APPS":"RESULTS")+"   ·   "+rest.size();
     TextView label=control(s,pos==0?MINT:AMBER);label.setHeight(dp(34));
     if(slot>=0)label.setOnClickListener(v->{if(slot<DOCK_SIZE)close();else{slot=-1;q.setText("");update();list.setSelection(0);}});
     return label;
    }
    boolean fav=split&&pos<5;
    int n=fav?4:columns,base=(pos-(fav?1:split?6:1))*n;
    LinearLayout row=old instanceof LinearLayout?(LinearLayout)old:new LinearLayout(Home.this);
    if(row.getChildCount()!=n){
     row.removeAllViews();
     for(int j=0;j<n;j++)row.addView(new Tile(flip),new LinearLayout.LayoutParams(0,dp(flip?60:76),1));
    }
    row.setPadding(0,dp(3),0,dp(3));
    for(int j=0;j<n;j++){
     int k=base+j;Tile tile=(Tile)row.getChildAt(j);
     if(!fav&&k>=rest.size()){tile.bound=null;tile.icon=null;tile.setVisibility(View.INVISIBLE);continue;}
     Entry a=fav?pins[k]:rest.get(k);
     tile.setVisibility(View.VISIBLE);tile.bind(a,"+ "+(k+1));
     tile.setOnClickListener(v->{if(a==null)choose(k);else select(a);});
     tile.setOnLongClickListener(v->{if(a==null)choose(k);else if(fav)edit(k,a);else actions(a);return true;});
    }
    return row;
   }
  }
  Rows rows=new Rows();list.setAdapter(rows);refresh=rows::update;rows.update();
  sort.setOnClickListener(v->{prefs.edit().putInt("order58",AppOrder.next(orderMode())).apply();rows.update();list.setSelection(rows.split?5:0);});
  list.setFocusableInTouchMode(true);list.requestFocus();
  q.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){rows.update();list.setSelection(0);}
   public void afterTextChanged(android.text.Editable s){}
  });
 }
 void back(){if(drawer==null&&flip&&compact(this))return;if(drawer==null&&this instanceof Cover)finish();else if(drawer==null&&getIntent().getBooleanExtra("trial",false))finish();else close();}
 public void onBackPressed(){back();}
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);close();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f&&drawer==null){Surface.bars(this);wall.live(true);}}
 protected void onResume(){super.onResume();Fix.foreground(this,true);FlipAgent.resume(this);if(flip)FlexReturn.clear();dock.setVisibility(flip&&!prefs.getBoolean("coverDock",true)?View.GONE:View.VISIBLE);root.requestApplyInsets();reload();if(drawer==null){Surface.bars(this);wall.live(true);}}
 protected void onPause(){Fix.foreground(this,false);FlipAgent.pause(this);super.onPause();wall.live(false);}
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("realFlex",this instanceof Cover&&compact(this));}
 public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=TRIM_MEMORY_BACKGROUND||level==TRIM_MEMORY_RUNNING_CRITICAL)AppIcons.queue.trim(AppIcons.budget/4);}
 protected void onDestroy(){FlipAgent.screens.remove(this);super.onDestroy();}
 protected void onStop(){super.onStop();if(drawer!=null)close();wall.live(false);}
}
