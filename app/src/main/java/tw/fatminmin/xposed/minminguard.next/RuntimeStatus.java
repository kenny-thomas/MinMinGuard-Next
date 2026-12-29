package tw.fatminmin.xposed.minminguard.next;

/** App-process status; no compile-only Xposed types. Set by the actual self callback. */
public final class RuntimeStatus {
    public static volatile boolean selfHookObserved;
    public static volatile int reportedApi = -1;
    public static volatile String remotePolicyStatus = "waiting for framework binder";
    public static volatile String selfProbeStatus = "not attempted";
    public static boolean hookProbe() { return false; }
    private static String probe() {
        try {
            return Boolean.TRUE.equals(RuntimeStatus.class.getMethod("hookProbe").invoke(null))
                ? "callback executed" : selfProbeStatus;
        } catch (Throwable t) { return "probe unavailable"; }
    }
    private RuntimeStatus() {}

    public static String describe() {
        return "Self callback: " + (selfHookObserved ? "observed" : "not observed")
                + "\nCallback API: " + (reportedApi > 0 ? reportedApi : "unknown")
                + "\nAPI 100 remote policy: " + remotePolicyStatus
                + "\nSelf hook probe: " + probe();
    }
}
