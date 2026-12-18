package it.orbita.terminal;
import static it.orbita.terminal.PositionPolicy.*;
class PositionTest {
 public static void main(String[] args) {
  long t=1000000000L;
  assert delay(t,0,0)==0;
  assert delay(t+57*60000,t,t)==180000;
  assert delay(t+3600000,t,t)==0;
  assert delay(t+30000,0,t)==270000;
  assert delay(t+300000,t-1,t)==0;
  assert delay(t-1,t,t)==0;
  assert usable(120000,100,42,12);
  assert !usable(120001,1,42,12);
  assert !usable(-1,15,42,12);
  assert !usable(1,0,42,12);
  assert !usable(1,10001,42,12);
  assert !usable(1,5,91,12);
  assert !usable(1,5,42,-181);
  assert !usable(1,5,Double.NaN,12);
  assert better(10,1000,150,500);
  assert better(50,0,5,110000);
  assert !better(400,0,5,3000);
  assert source("gps").equals("GPS") && source("network").equals("NET") && source("fused").equals("FUSED");
  // A coarse network fix must not overwrite the town, even on first launch.
  assert !accurate("NET",900);
  assert !accept("NET",900,0,500,28000);
  assert !accept("NET",900,0,500,0);
  assert !accept("FUSED",900,0,100,28000);
  assert !accept("GPS",201,0,100,0);
  // A plausible network result remains provisional while waiting for GPS.
  assert accept("NET",80,0,1000,150);
  assert !early("NET",15,0,5000);
  assert !early("NET",15,0,29999);
  assert accept("GPS",12,0,21000,28000);
  assert early("GPS",12,0,21000);
  assert score("GPS",12,0)<score("NET",80,20000);
  assert score("GPS",40,2000)<score("NET",10,0);
  assert !accept("NET",20,0,1000,28000);
  assert !accept("FUSED",100,0,500,28000);
  assert accept("FUSED",30,0,10000,28000);
  assert !early("FUSED",30,0,2000);
  assert early("FUSED",30,0,5000);
  assert !accept("GPS",8,50000,-49500,0);
  assert !accept("FUSED",10,3000,-3000,0);
  assert !accept("NET",101,0,500,0);
  assert accept("NET",100,0,500,2000);
  System.out.println("PositionTest OK");
 }
}
