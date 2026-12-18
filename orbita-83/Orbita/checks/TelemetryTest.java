package it.orbita.terminal;
import static it.orbita.terminal.Telemetry.*;
class TelemetryTest {
 public static void main(String[] args){
  int[][] cases={{2412,1},{2437,6},{2472,13},{2484,14},{5180,36},{5500,100},{5745,149},{5935,2},{5955,1},{6115,33},{7115,233},{58320,1},{-1,-1},{2400,-1}};
  for(int[] pair:cases)assert channel(pair[0])==pair[1];
  assert shift(-20,12)==0;
  assert shift(44,1)==0;
  assert shift(44,2.5f)==22;
  assert shift(44,4)==44;
  assert shift(44,5)==0;
  assert !fresh(4300,0);
  assert fresh(10000,5000);
  assert !fresh(10000,4999);
  assert fresh(10000,11000);
  System.out.println("TelemetryTest OK");
 }
}
