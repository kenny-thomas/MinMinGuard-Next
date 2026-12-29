package tw.fatminmin.xposed.minminguard.next;

/** App-process status; no compile-only Xposed types. Set by the actual self callback. */
public final class RuntimeStatus {
    public static volatile boolean selfHookObserved;
    public static volatile int reportedApi = -1;
    public static volatile boolean sharedPreferencesModeAllowed;
    private RuntimeStatus() {}

    public static String describe() {
        return "Self callback: " + (selfHookObserved ? "observed" : "not observed")
                + "\nCallback API: " + (reportedApi > 0 ? reportedApi : "unknown")
                + "\nLSPosed shared-policy access: " + (sharedPreferencesModeAllowed ? "allowed" : "private fallback");
    }
}
