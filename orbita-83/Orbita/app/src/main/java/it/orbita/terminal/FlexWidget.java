package it.orbita.terminal;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public final class FlexWidget extends AppWidgetProvider{
 public void onReceive(Context c,Intent intent){
  if(Intent.ACTION_LOCALE_CHANGED.equals(intent.getAction())){sync(c);return;}
  super.onReceive(c,intent);
 }
 public void onUpdate(Context c,AppWidgetManager manager,int[] ids){
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.cover_panel);
  v.setTextViewText(R.id.cover_open,Lang.text("> APRI TERMINALE  ▸"));
  v.setContentDescription(R.id.cover_map,Lang.text("Terra"));
  v.setViewVisibility(R.id.date_it,Lang.italian?0:8);
  v.setViewVisibility(R.id.date_neutral,Lang.italian?8:0);
  Intent i=new Intent(c,Cover.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  v.setOnClickPendingIntent(R.id.flex,PendingIntent.getActivity(c,51,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  int pad=Math.round(c.getResources().getDisplayMetrics().density*c.getSharedPreferences("orbita",0).getInt("coverInset",38));
  v.setViewPadding(R.id.flex,16,14,16,pad);
  manager.updateAppWidget(ids,v);
 }
 static void sync(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  int[] ids=m.getAppWidgetIds(new ComponentName(c,FlexWidget.class));
  if(ids.length>0)new FlexWidget().onUpdate(c,m,ids);
 }
}
