package it.orbita.terminal;
import java.util.Locale;
class LanguageTest {
 public static void main(String[] args){
  assert Lang.usesItalian(Locale.ITALY,Locale.US);
  assert Lang.usesItalian(Locale.forLanguageTag("it-CH"));
  assert !Lang.usesItalian(Locale.GERMAN,Locale.ITALIAN);
  assert !Lang.usesItalian(Locale.FRENCH,Locale.ITALY);
  assert !Lang.usesItalian(Locale.JAPAN);
  assert !Lang.usesItalian();
  for(boolean it:new boolean[]{true,false,true}){
   Lang.italian=it;
   assert Lang.text("Attiva posizione").equals(it?"Attiva posizione":"Enable location");
   assert Lang.text("ROVESCI").equals(it?"ROVESCI":"SHOWERS");
   assert Lang.text("NAV / TERRA").equals(it?"NAV / TERRA":"NAV / EARTH");
   assert Lang.text("FAVORITES").equals("FAVORITES");
   assert Wire.buttons()[1].equals(it?"Mercati e titoli preferiti":"Markets and watchlist");
   assert Wire.fmt(12.5,2).equals(it?"12,50":"12.50");
   String location="NET ±900 m · precisione insufficiente\nUltima posizione mantenuta · riprovo fra 5 min";
   assert Lang.status(location).equals(it?location:"NET ±900 m · low accuracy\nLast location retained · retry in 5 min");
   assert Lang.status("09:10:01  Home rilevata · richiesta su 1").equals(it?"09:10:01  Home rilevata · richiesta su 1":"09:10:01  Home detected · requested on 1");
  }
  System.out.println("LanguageTest OK");
 }
}
