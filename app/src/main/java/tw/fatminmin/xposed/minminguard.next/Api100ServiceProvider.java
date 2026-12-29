package tw.fatminmin.xposed.minminguard.next;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;

/** Only the root/system framework daemon may provide its module-service binder. */
public final class Api100ServiceProvider extends ContentProvider {
    @Override public boolean onCreate() { return true; }
    @Override public Bundle call(String method, String arg, Bundle extras) {
        int caller = Binder.getCallingUid();
        if ((caller != Process.SYSTEM_UID && caller != 0) ||
                !"SendBinder".equals(method) || extras == null) return null;
        IBinder binder = extras.getBinder("binder");
        if (binder == null || !RemotePolicy.connect(getContext(), binder)) return null;
        return new Bundle();
    }
    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] args) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { return 0; }
}
