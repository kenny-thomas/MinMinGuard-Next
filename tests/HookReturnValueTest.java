package tw.fatminmin.xposed.minminguard.next.blocker.returntypes;
public final class HookReturnValueTest {
    public static void v() {} public static boolean b(){return true;} public static int i(){return -1;}
    public static long l(){return -1;} public static float f(){return -1;} public static double d(){return -1;}
    public static short s(){return -1;} public static byte y(){return -1;} public static char c(){return 'x';}
    public static String str(){return "x";}
    public static void main(String[] args) throws Exception {
        check("v",new Object(),null); check("b",new Object(),false); check("i",null,0);
        check("l",new Object(),0L); check("f",new Object(),0f); check("d",new Object(),0d);
        check("s",null,(short)0); check("y",null,(byte)0); check("c",null,'\0'); check("str",new Object(),null);
        check("str","explicit","explicit"); check("i",42,42); check("b",true,true);
        System.out.println("13 return type cases passed");
    }
    private static void check(String name,Object requested,Object expected) throws Exception {
        Object actual=HookReturnValue.returnDefaultOrResult(HookReturnValueTest.class.getMethod(name),requested,true);
        if (!java.util.Objects.equals(actual,expected)) throw new AssertionError(name+": "+actual);
    }
}
