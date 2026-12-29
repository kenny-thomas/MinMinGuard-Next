package tw.fatminmin.xposed.minminguard.next;

import java.util.*;

public final class PolicySnapshotTest {
    public static void main(String[] args) {
        Map<String, Object> local = new HashMap<>();
        local.put("mode", "blacklist");
        local.put("pkg", true);
        local.put("old", new Object());
        local.put("prefixes", new HashSet<>(Arrays.asList("prefix")));
        local.put("invalidSet", new HashSet<>(Arrays.asList(1)));
        local.put(PolicySnapshot.READY, false);
        Map<String, Object> published = PolicySnapshot.publish(local);
        if (!Boolean.TRUE.equals(published.get(PolicySnapshot.READY))) throw new AssertionError("not marked ready");
        if (!Boolean.TRUE.equals(published.get("pkg")) || !"blacklist".equals(published.get("mode"))) throw new AssertionError("lost policy");
        if (published.containsKey("old") || published.containsKey("invalidSet")) throw new AssertionError("invalid types copied");
        if (!published.get("prefixes").equals(local.get("prefixes")) || published.get("prefixes") == local.get("prefixes")) throw new AssertionError("set copy");
        Map<String, Object> old = new HashMap<>(published); old.put("orphan", false);
        if (!PolicySnapshot.deletions(old, published).equals(Collections.singleton("orphan"))) throw new AssertionError("stale policy");
        if (!PolicySnapshot.deletions(published, published).isEmpty()) throw new AssertionError("unexpected deletion");
        if (!Boolean.TRUE.equals(PolicySnapshot.publish(Collections.emptyMap()).get(PolicySnapshot.READY))) throw new AssertionError("empty snapshot not marked");
        if (!"ModSettings-api100-v1".equals(PolicySnapshot.GROUP)) throw new AssertionError("wrong group");
        System.out.println("8 API 100 policy snapshot cases passed");
    }
}
