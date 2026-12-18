package it.orbita.terminal;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;

public final class OrbitaApp extends Application {
 private boolean updateLanguage(){
  boolean old=Lang.italian;
  Lang.italian=Lang.usesItalian(Resources.getSystem().getConfiguration().getLocales().get(0));
  return old!=Lang.italian;
 }
 public void onCreate(){super.onCreate();updateLanguage();}
 public void onConfigurationChanged(Configuration config){
  super.onConfigurationChanged(config);
  if(updateLanguage())FlexWidget.sync(this);
 }
}
