package tw.fatminmin.xposed.minminguard.next;

/** Pure policy decision; unknown modes must not enable hooks. */
final class FilterPolicy {
    private FilterPolicy() {}
    static boolean allows(String mode, boolean selected, boolean exempt) {
        if ("auto".equals(mode)) return true;
        if ("blacklist".equals(mode)) return selected;
        if ("whitelist".equals(mode)) return !exempt;
        return false;
    }
}
