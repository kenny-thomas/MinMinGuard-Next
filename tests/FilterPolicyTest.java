package tw.fatminmin.xposed.minminguard.next;

public final class FilterPolicyTest {
    public static void main(String[] args) {
        int count = 0;
        for (boolean selected : new boolean[] {false, true}) {
            for (boolean exempt : new boolean[] {false, true}) {
                check(FilterPolicy.allows("auto", selected, exempt), true);
                check(FilterPolicy.allows("blacklist", selected, exempt), selected);
                check(FilterPolicy.allows("whitelist", selected, exempt), !exempt);
                check(FilterPolicy.allows("unknown", selected, exempt), false);
                check(FilterPolicy.allows(null, selected, exempt), false);
                count += 5;
            }
        }
        System.out.println(count + " policy cases passed");
    }
    private static void check(boolean actual, boolean expected) {
        if (actual != expected) throw new AssertionError("expected " + expected + " got " + actual);
    }
}
