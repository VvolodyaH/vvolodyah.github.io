package it.orbita.terminal;
import android.app.*;
import android.os.Bundle;
public class StepNotice extends Activity {
 public void onCreate(Bundle b){
  super.onCreate(b);
  new AlertDialog.Builder(this).setTitle(Lang.text("Orbita 83 · Passi"))
   .setMessage(Lang.text("Orbita legge da Health Connect solo il totale dei passi da mezzanotte per mostrarlo nel SYSLOG. Il totale rimane in memoria sul dispositivo e non viene inviato in rete. La modalità sensore salva localmente i valori di riferimento e il totale giornaliero. Puoi disattivare la funzione in CFG e revocare il permesso in Health Connect."))
   .setPositiveButton(Lang.text("Chiudi"),(d,i)->finish()).setOnCancelListener(d->finish()).show();
 }
}
