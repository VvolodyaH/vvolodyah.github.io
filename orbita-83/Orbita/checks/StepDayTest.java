package it.orbita.terminal;
import java.time.*;
class StepDayTest {
 static final ZoneId ROME=ZoneId.of("Europe/Rome");
 static long start(String local){
  return StepDay.start(LocalDateTime.parse(local).atZone(ROME).toInstant().toEpochMilli(),ROME);
 }
 public static void main(String[] args){
  StepDay d=new StepDay();
  long midnight=start("2026-12-18T00:00:00");
  assert midnight==Instant.parse("2026-12-17T23:00:00Z").toEpochMilli();
  assert d.advance(midnight);
  d.add(6500,1);assert d.total==0;
  d.add(6512,1);d.add(6512,1);assert d.total==12;
  assert !d.advance(start("2026-12-18T23:59:59"));
  d.add(5,2);assert d.total==17;
  assert d.advance(start("2026-12-19T00:00:00"))&&d.total==0;
  d.add(800,2);d.add(814,2);assert d.total==14;
  assert d.advance(start("2026-12-23T09:30:00"))&&d.total==0;
  d.add(1500,2);assert d.total==0;
  assert start("2026-03-30T12:00")-start("2026-03-29T12:00")==23*3600000L;
  assert start("2026-10-26T12:00")-start("2026-10-25T12:00")==25*3600000L;
  assert d.advance(start("2026-12-24T00:00"),true)&&d.total==0;
  d.add(1501,2);assert d.total==1;
  System.out.println("StepDayTest OK");
 }
}
