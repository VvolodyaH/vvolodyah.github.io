package it.orbita.terminal;
import java.util.*;
import static it.orbita.terminal.AppOrder.*;

class AppOrderTest {
 public static void main(String[] args){
  assert next(ABC)==DATE && next(DATE)==USE && next(USE)==ABC;
  assert increment(0)==1 && increment(Long.MAX_VALUE)==Long.MAX_VALUE;
  Map<String,Long> counts=new HashMap<>();
  counts.put("C",4L);counts.put("B",4L);counts.put("E",8L);
  List<String> base=Arrays.asList("A","B","C","D","E");
  for(int mode=0;mode<3;mode++){
   List<String> rows=new ArrayList<>(base);
   sort(rows,mode,s->s.charAt(0),s->counts.getOrDefault(s,0L));
   assert String.join("",rows).equals(new String[]{"ABCDE","EDCBA","EBCAD"}[mode]);
  }
  counts.put("C",increment(counts.get("C")));
  List<String> filtered=new ArrayList<>(Arrays.asList("A","B","C"));
  sort(filtered,USE,s->0L,s->counts.getOrDefault(s,0L));
  assert String.join("",filtered).equals("CBA");
  assert String.join("",base).equals("ABCDE");
  System.out.println("AppOrderTest OK");
 }
}
