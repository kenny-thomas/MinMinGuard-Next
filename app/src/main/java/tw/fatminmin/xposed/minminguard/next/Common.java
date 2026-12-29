package tw.fatminmin.xposed.minminguard.next;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import io.github.libxposed.service.XposedService;
import tw.fatminmin.xposed.minminguard.next.ui.fragments.MainFragment;

/**
 * Created by fatminmin on 2015/10/1.
 */
public class Common
{
    public final static String PACKAGE_NAME = BuildConfig.APPLICATION_ID;

    public final static String MOD_PREFS = "ModSettings";
    public final static String UI_PREFS = "UI_PREF";

    // UI Pref
    public final static String KEY_FIRST_TIME = "first_time_2_0_alpha_7";
    public final static String KEY_SHOW_SYSTEM_APPS = "show_system_apps";
    public final static String KEY_SHOW_LAUNCHER_ICON = "show_launcher_icon";
    public final static String KEY_ENABLE_CRASH_REPORT = "enable_crash_report";
    public final static String KEY_THEME = "theme";
    public final static String VALUE_THEME_SYSTEM = "system";
    public final static String VALUE_THEME_LIGHT = "light";
    public final static String VALUE_THEME_DARK = "dark";
    public final static String KEY_SORT = "sort";
    public final static String VALUE_SORT_NAME = "name";
    public final static String VALUE_SORT_PACKAGE = "package";
    public final static String VALUE_SORT_BLOCKED = "blocked";

    // Xposed Mod Pref
    public final static String KEY_MODE = "mode";
    public final static String KEY_DEBUG_LOG = "debug_log";
    public final static String VALUE_MODE_AUTO = "auto";
    public final static String VALUE_MODE_BLACKLIST = "blacklist";
    public final static String VALUE_MODE_WHITELIST = "whitelist";

    // User-defined ad-view class prefixes (newline separated, added in Settings)
    public final static String KEY_USER_BLOCK_PREFIXES = "user_block_prefixes";

    // Fragment Name
    public final static String FRG_MAIN = "main_fragment";

    // MinMinProvider
    public final static String KEY_PKG_NAME = "PKG_NAME";
    public final static String KEY_NETWORK = "AD_NETWORKS";
    public final static String KEY_BLOCK_NUM = "BLOCK_NUM";

    private static volatile XposedService sXposedService;
    private static final List<Runnable> sServiceListeners = new CopyOnWriteArrayList<>();

    private Common() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    @Nullable
    public static XposedService getXposedService()
    {
        return sXposedService;
    }

    public static void setXposedService(@Nullable XposedService service, @Nullable Context context)
    {
        sXposedService = service;
        if (service != null && context != null)
        {
            syncLocalToRemotePrefs(context, service);
        }
        Handler mainHandler = new Handler(Looper.getMainLooper());
        for (Runnable listener : sServiceListeners)
        {
            mainHandler.post(listener);
        }
    }

    public static void addServiceListener(Runnable listener)
    {
        if (listener != null && !sServiceListeners.contains(listener))
        {
            sServiceListeners.add(listener);
        }
    }

    public static void removeServiceListener(Runnable listener)
    {
        sServiceListeners.remove(listener);
    }

    @Nullable
    public static SharedPreferences getRemoteModPrefs()
    {
        XposedService service = sXposedService;
        if (service == null)
        {
            return null;
        }
        try
        {
            if ((service.getFrameworkProperties() & XposedService.PROP_CAP_REMOTE) != 0)
            {
                return service.getRemotePreferences(MOD_PREFS);
            }
        }
        catch (Throwable ignored)
        {
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static void syncLocalToRemotePrefs(Context context, XposedService service)
    {
        try
        {
            if ((service.getFrameworkProperties() & XposedService.PROP_CAP_REMOTE) == 0)
            {
                return;
            }
            Context devCtx = ContextCompat.createDeviceProtectedStorageContext(context);
            if (devCtx == null) devCtx = context;
            SharedPreferences local = devCtx.getSharedPreferences(MOD_PREFS, getPrefMode());
            SharedPreferences remote = service.getRemotePreferences(MOD_PREFS);
            if (remote == null) return;

            Map<String, ?> localMap = local.getAll();
            if (localMap != null && !localMap.isEmpty())
            {
                SharedPreferences.Editor editor = remote.edit();
                for (Map.Entry<String, ?> entry : localMap.entrySet())
                {
                    String k = entry.getKey();
                    Object v = entry.getValue();
                    if (v instanceof Boolean) editor.putBoolean(k, (Boolean) v);
                    else if (v instanceof String) editor.putString(k, (String) v);
                    else if (v instanceof Integer) editor.putInt(k, (Integer) v);
                    else if (v instanceof Long) editor.putLong(k, (Long) v);
                    else if (v instanceof Float) editor.putFloat(k, (Float) v);
                    else if (v instanceof Set) editor.putStringSet(k, (Set<String>) v);
                }
                editor.apply();
            }
        }
        catch (Throwable ignored)
        {
        }
    }

    /**
     * Returns a SharedPreferences instance that reads from RemotePreferences when connected to
     * LSPosed / Vector (falling back to local device-protected storage) and writes to BOTH
     * local and RemotePreferences so hooked processes receive changes immediately via libxposed API 102.
     */
    public static SharedPreferences getModPrefs(Context context)
    {
        Context devCtx = ContextCompat.createDeviceProtectedStorageContext(context);
        if (devCtx == null) devCtx = context;
        final SharedPreferences local = devCtx.getSharedPreferences(MOD_PREFS, getPrefMode());
        return new SyncedSharedPreferences(local);
    }

    public static String getModeString(MainFragment.FragmentMode mode)
    {
        switch (mode)
        {
            case AUTO:
                return Common.VALUE_MODE_AUTO;
            case BLACKLIST:
                return Common.VALUE_MODE_BLACKLIST;
            case WHITELIST:
                return Common.VALUE_MODE_WHITELIST;
            default:
                break;
        }
        return Common.VALUE_MODE_BLACKLIST;
    }

    public static String getWhiteListKey(String pkgName)
    {
        return pkgName + "_whitelist";
    }

    public static Integer getPrefMode()
    {
        return Context.MODE_PRIVATE;
    }

    public static boolean isDarkTheme(String theme)
    {
        if (VALUE_THEME_LIGHT.equals(theme))
        {
            return false;
        }
        if (VALUE_THEME_DARK.equals(theme))
        {
            return true;
        }
        return (Resources.getSystem().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static final class SyncedSharedPreferences implements SharedPreferences
    {
        private final SharedPreferences mLocal;

        SyncedSharedPreferences(SharedPreferences local)
        {
            mLocal = local;
        }

        private SharedPreferences primary()
        {
            SharedPreferences remote = getRemoteModPrefs();
            return remote != null ? remote : mLocal;
        }

        @Override
        public Map<String, ?> getAll()
        {
            return primary().getAll();
        }

        @Nullable
        @Override
        public String getString(String key, @Nullable String defValue)
        {
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null && remote.contains(key))
            {
                return remote.getString(key, defValue);
            }
            return mLocal.getString(key, defValue);
        }

        @Nullable
        @Override
        public Set<String> getStringSet(String key, @Nullable Set<String> defValues)
        {
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null && remote.contains(key))
            {
                return remote.getStringSet(key, defValues);
            }
            return mLocal.getStringSet(key, defValues);
        }

        @Override
        public int getInt(String key, int defValue)
        {
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null && remote.contains(key))
            {
                return remote.getInt(key, defValue);
            }
            return mLocal.getInt(key, defValue);
        }

        @Override
        public long getLong(String key, long defValue)
        {
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null && remote.contains(key))
            {
                return remote.getLong(key, defValue);
            }
            return mLocal.getLong(key, defValue);
        }

        @Override
        public float getFloat(String key, float defValue)
        {
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null && remote.contains(key))
            {
                return remote.getFloat(key, defValue);
            }
            return mLocal.getFloat(key, defValue);
        }

        @Override
        public boolean getBoolean(String key, boolean defValue)
        {
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null && remote.contains(key))
            {
                return remote.getBoolean(key, defValue);
            }
            return mLocal.getBoolean(key, defValue);
        }

        @Override
        public boolean contains(String key)
        {
            SharedPreferences remote = getRemoteModPrefs();
            return (remote != null && remote.contains(key)) || mLocal.contains(key);
        }

        @Override
        public Editor edit()
        {
            SharedPreferences remote = getRemoteModPrefs();
            return new SyncedEditor(mLocal.edit(), remote != null ? remote.edit() : null);
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener)
        {
            mLocal.registerOnSharedPreferenceChangeListener(listener);
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null)
            {
                remote.registerOnSharedPreferenceChangeListener(listener);
            }
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener)
        {
            mLocal.unregisterOnSharedPreferenceChangeListener(listener);
            SharedPreferences remote = getRemoteModPrefs();
            if (remote != null)
            {
                remote.unregisterOnSharedPreferenceChangeListener(listener);
            }
        }
    }

    private static final class SyncedEditor implements SharedPreferences.Editor
    {
        private final SharedPreferences.Editor mLocalEditor;
        @Nullable
        private final SharedPreferences.Editor mRemoteEditor;

        SyncedEditor(SharedPreferences.Editor localEditor, @Nullable SharedPreferences.Editor remoteEditor)
        {
            mLocalEditor = localEditor;
            mRemoteEditor = remoteEditor;
        }

        @Override
        public SharedPreferences.Editor putString(String key, @Nullable String value)
        {
            mLocalEditor.putString(key, value);
            if (mRemoteEditor != null) mRemoteEditor.putString(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putStringSet(String key, @Nullable Set<String> values)
        {
            mLocalEditor.putStringSet(key, values);
            if (mRemoteEditor != null) mRemoteEditor.putStringSet(key, values);
            return this;
        }

        @Override
        public SharedPreferences.Editor putInt(String key, int value)
        {
            mLocalEditor.putInt(key, value);
            if (mRemoteEditor != null) mRemoteEditor.putInt(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putLong(String key, long value)
        {
            mLocalEditor.putLong(key, value);
            if (mRemoteEditor != null) mRemoteEditor.putLong(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putFloat(String key, float value)
        {
            mLocalEditor.putFloat(key, value);
            if (mRemoteEditor != null) mRemoteEditor.putFloat(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor putBoolean(String key, boolean value)
        {
            mLocalEditor.putBoolean(key, value);
            if (mRemoteEditor != null) mRemoteEditor.putBoolean(key, value);
            return this;
        }

        @Override
        public SharedPreferences.Editor remove(String key)
        {
            mLocalEditor.remove(key);
            if (mRemoteEditor != null) mRemoteEditor.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor clear()
        {
            mLocalEditor.clear();
            if (mRemoteEditor != null) mRemoteEditor.clear();
            return this;
        }

        @Override
        public boolean commit()
        {
            boolean ok = mLocalEditor.commit();
            if (mRemoteEditor != null)
            {
                try
                {
                    mRemoteEditor.apply();
                }
                catch (Throwable ignored)
                {
                }
            }
            return ok;
        }

        @Override
        public void apply()
        {
            mLocalEditor.apply();
            if (mRemoteEditor != null)
            {
                try
                {
                    mRemoteEditor.apply();
                }
                catch (Throwable ignored)
                {
                }
            }
        }
    }
}
