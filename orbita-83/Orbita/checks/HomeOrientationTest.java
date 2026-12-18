package it.orbita.terminal;
import static it.orbita.terminal.HomeOrientation.portrait;
class HomeOrientationTest {
 public static void main(String[] args){
  assert portrait(true,false,360,true);
  assert portrait(true,false,599,true);
  assert !portrait(true,false,600,true);
  assert !portrait(true,false,900,true);
  assert !portrait(true,true,360,true);
  assert !portrait(false,false,360,true);
  assert !portrait(true,false,360,false);
  System.out.println("HomeOrientationTest OK");
 }
}
