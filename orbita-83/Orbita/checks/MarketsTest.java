package it.orbita.terminal;
import java.util.*;
import static it.orbita.terminal.Markets.*;
class MarketsTest {
 public static void main(String[] args)throws Exception{
  assert MINUTES==15;
  assert isin(normalize(" ie00 b4l5 y983 "));
  assert isin("US0378331005")&&!isin("US0378331006");
  assert !symbol("IE00B4L5Y983")&&symbol("SWDA.MI")&&symbol("^GSPC");
  assert checked("aapl,swda.mi AAPL").equals("AAPL,SWDA.MI");
  for(String invalid:new String[]{"A,B,C,D,E,F,G,H,I,J,K","IE00B4L5Y983","A&x=3"}){
   try{checked(invalid);throw new AssertionError(invalid);}catch(IllegalArgumentException expected){}
  }
  assert Arrays.asList(options("AAPL,SWDA.MI","AAPL")).indexOf("SWDA.MI")==1;
  assert results("{\"quotes\":[]}").isEmpty();
  assert results("{\"quotes\":[{\"symbol\":\"ABC.MI\",\"quoteType\":\"ETF\"},{\"symbol\":\"ABC.L\",\"quoteType\":\"ETF\"}]}").size()==2;
  System.out.println("MarketsTest OK");
 }
}
