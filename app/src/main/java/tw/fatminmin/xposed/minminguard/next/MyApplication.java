package tw.fatminmin.xposed.minminguard.next;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.io.PrintWriter;
import java.io.StringWriter;

import io.github.libxposed.service.XposedService;
import io.github.libxposed.service.XposedServiceHelper;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;

/**
 * Created by fatminmin on 2015/10/3.
 */
public class MyApplication extends Application
{
    @Override
    public void onCreate()
    {
        super.onCreate();

        final Context appContext = getApplicationContext();
        try
        {
            XposedServiceHelper.registerListener(new XposedServiceHelper.OnServiceListener()
            {
                @Override
                public void onServiceBind(@NonNull XposedService service)
                {
                    Common.setXposedService(service, appContext);
                }

                @Override
                public void onServiceDied(@NonNull XposedService service)
                {
                    if (Common.getXposedService() == service)
                    {
                        Common.setXposedService(null, appContext);
                    }
                }
            });
        }
        catch (Throwable t)
        {
            Log.w(Util.TAG, "Failed to register XposedServiceHelper listener", t);
        }

        /* Use device-protected storage when Direct Boot is active before user unlock. */
        Context storageCtx = ContextCompat.createDeviceProtectedStorageContext(this);
        if (storageCtx == null) storageCtx = this;

        SharedPreferences uiPref;
        try
        {
            uiPref = getSharedPreferences(Common.UI_PREFS, Common.getPrefMode());
        }
        catch (IllegalStateException e)
        {
            uiPref = storageCtx.getSharedPreferences(Common.UI_PREFS, Common.getPrefMode());
        }

        if (uiPref.getBoolean(Common.KEY_ENABLE_CRASH_REPORT, false))
        {
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler()
            {
                private final Thread.UncaughtExceptionHandler mDefault =
                        Thread.getDefaultUncaughtExceptionHandler();

                @Override
                public void uncaughtException(@NonNull Thread thread, @NonNull Throwable throwable)
                {
                    try
                    {
                        StringWriter sw = new StringWriter();
                        throwable.printStackTrace(new PrintWriter(sw));
                        Log.e(Util.TAG, "MinMinGuard Next crash in " + thread.getName()
                                + ":\n" + sw);
                    }
                    catch (Throwable ignored)
                    {
                    }
                    if (mDefault != null)
                    {
                        mDefault.uncaughtException(thread, throwable);
                    }
                }
            });
        }
    }
}
