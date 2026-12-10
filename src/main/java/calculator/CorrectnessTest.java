package calculator;
public class CorrectnessTest {
 public static void main(String[] args) {
  String[][] cases={{"1","3+4*2","11"},{"1","(3+4)*2","14"},{"1","8-3-2","3"},{"1","2.5+1.5","4"},{"2","3 4 2 * +","11"},{"3","+ 3 * 4 2","11"},{"1","7","7"},{"1","(2+3","error"},{"2","2 +","error"},{"1","4/0","error"},{"1","2++3","error"},{"1","x+2","error"}};
  for(boolean linked:new boolean[]{false,true}) for(String[] c:cases){String actual;try{actual=Double.toString(Main.run(c[0],c[1],linked,false));}catch(RuntimeException ex){actual="error";} boolean ok=c[2].equals("error")?actual.equals("error"):actual.equals(Double.toString(Double.parseDouble(c[2])));System.out.println((linked?"Linked":"Array")+" | "+c[1]+" | "+c[2]+" | "+actual+" | "+(ok?"PASS":"FAIL"));if(!ok)throw new AssertionError(c[1]);}
 }
}
