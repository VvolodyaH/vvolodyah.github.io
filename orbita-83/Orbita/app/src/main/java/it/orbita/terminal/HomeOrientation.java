package it.orbita.terminal;
final class HomeOrientation {
 static boolean portrait(boolean mainHome,boolean cover,int smallestDp,boolean primary){
  return mainHome && primary && !cover && smallestDp<600;
 }
}
