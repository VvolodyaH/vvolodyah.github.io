package it.orbita.terminal;
class ReleaseInfoTest {
 public static void main(String[] args){
  assert ReleaseInfo.newer(24,25,"6.8");
  assert !ReleaseInfo.newer(24,24,"6.7");
  assert !ReleaseInfo.newer(24,23,"6.6");
  assert !ReleaseInfo.newer(24,25,"https://invalid");
  assert ReleaseInfo.due(45,0,false);
  assert !ReleaseInfo.due(3600100,100,true);
  assert ReleaseInfo.due(3600100,100,false);
  assert ReleaseInfo.due(86400100,100,true);
  assert ReleaseInfo.due(45,50,true);
  System.out.println("ReleaseInfoTest OK");
 }
}
