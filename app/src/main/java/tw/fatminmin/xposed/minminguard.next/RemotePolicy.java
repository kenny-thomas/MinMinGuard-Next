package tw.fatminmin.xposed.minminguard.next;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import androidx.core.content.ContextCompat;
import io.github.libxposed.service.IXposedService;

/** The private local policy is authoritative. Send a complete snapshot through
 * the API-100 service, only after the framework delivers its scoped binder. */
public final class RemotePolicy {
    private static final String TAG = "MinMinGuard";
    private static final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor();
    private static SharedPreferences local;
    private static volatile IXposedService service;
    private static ScheduledFuture<?> pending;
    private static final SharedPreferences.OnSharedPreferenceChangeListener listener = (p, key) -> schedule();
    private RemotePolicy() {}

    public static synchronized SharedPreferences local(Context context) {
        if (local == null) {
            Context storage = ContextCompat.createDeviceProtectedStorageContext(context);
            if (storage == null) storage = context;
            local = storage.getSharedPreferences(Common.MOD_PREFS, Context.MODE_PRIVATE);
            local.registerOnSharedPreferenceChangeListener(listener);
        }
        return local;
    }

    static boolean connect(Context context, IBinder binder) {
        try {
            if (!"io.github.libxposed.service.IXposedService".equals(binder.getInterfaceDescriptor())) return false;
            IXposedService candidate = IXposedService.Stub.asInterface(binder);
            local(context);
            binder.linkToDeath(() -> {
                synchronized (RemotePolicy.class) {
                    if (service == candidate) {
                        service = null;
                        RuntimeStatus.remotePolicyStatus = "service disconnected";
                    }
                }
            }, 0);
            synchronized (RemotePolicy.class) {
                service = candidate;
                RuntimeStatus.remotePolicyStatus = "binder received; syncing";
                schedule();
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "API 100 binder rejected", t);
            return false;
        }
    }

    public static synchronized void schedule() {
        if (service == null || local == null) return;
        RuntimeStatus.remotePolicyStatus = "sync pending";
        if (pending != null) pending.cancel(false);
        pending = worker.schedule(RemotePolicy::sync, 150, TimeUnit.MILLISECONDS);
    }

    @SuppressWarnings("deprecation")
    private static void sync() {
        IXposedService s = service;
        SharedPreferences prefs = local;
        if (s == null || prefs == null) return;
        try {
            int api = s.getAPIVersion();
            if (api != 100) throw new IllegalStateException("unexpected service API " + api);
            RuntimeStatus.reportedApi = api;
            HashMap<String, Object> next = PolicySnapshot.publish(prefs.getAll());
            Bundle existing = s.requestRemotePreferences(PolicySnapshot.GROUP);
            if (existing == null) throw new IllegalStateException("no remote policy bundle");
            Object map = existing.getSerializable("map");
            if (!(map instanceof Map)) throw new IllegalStateException("no remote policy map");
            @SuppressWarnings("unchecked") Map<String, ?> old = (Map<String, ?>) map;
            if (!next.equals(old)) {
                Bundle delta = new Bundle();
                delta.putSerializable("put", next);
                delta.putSerializable("delete", PolicySnapshot.deletions(old, next));
                s.updateRemotePreferences(PolicySnapshot.GROUP, delta);
            }
            Bundle readback = s.requestRemotePreferences(PolicySnapshot.GROUP);
            if (readback == null || !next.equals(readback.getSerializable("map")))
                throw new IllegalStateException("policy readback mismatch");
            if (service == s) RuntimeStatus.remotePolicyStatus = "published and verified";
            Log.i(TAG, "MinMinGuard 3.1.4: remote policy published and verified (API " + api + ")");
        } catch (Throwable t) {
            if (service == s) RuntimeStatus.remotePolicyStatus = "sync failed: " + t.getClass().getSimpleName();
            Log.e(TAG, "MinMinGuard 3.1.4: remote policy sync failed", t);
        }
    }
}
