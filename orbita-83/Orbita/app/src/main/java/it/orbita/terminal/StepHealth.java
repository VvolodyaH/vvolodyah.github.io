package it.orbita.terminal;
import android.content.Context;
import android.health.connect.*;
import android.health.connect.datatypes.StepsRecord;
import android.os.OutcomeReceiver;
import java.time.Instant;
import java.util.function.Consumer;

// Loaded only on Android 14+.
final class StepHealth {
 static boolean available(Context c){return c.getSystemService(HealthConnectManager.class)!=null;}
 static void read(Context c,long start,long now,Consumer<Long> done){
  TimeInstantRangeFilter range=new TimeInstantRangeFilter.Builder()
    .setStartTime(Instant.ofEpochMilli(start)).setEndTime(Instant.ofEpochMilli(now)).build();
  AggregateRecordsRequest<Long> request=new AggregateRecordsRequest.Builder<Long>(range)
    .addAggregationType(StepsRecord.STEPS_COUNT_TOTAL).build();
  c.getSystemService(HealthConnectManager.class).aggregate(request,c.getMainExecutor(),
   new OutcomeReceiver<AggregateRecordsResponse<Long>,HealthConnectException>(){
    public void onResult(AggregateRecordsResponse<Long> result){done.accept(result.get(StepsRecord.STEPS_COUNT_TOTAL));}
    public void onError(HealthConnectException error){done.accept(-1L);}
   });
 }
}
