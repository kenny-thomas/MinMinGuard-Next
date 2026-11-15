package tw.fatminmin.xposed.minminguard.next.blocker;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.Common;
import tw.fatminmin.xposed.minminguard.next.Main;

/**
 * Kills full-screen interstitial / rewarded / app-open ad activities the moment
 * they are created, so the user never sees them.
 */
public final class ActivityBlocking
{
    private static final List<String> KNOWN_ACTIVITY_PREFIXES = new ArrayList<>(Arrays.asList(
            /* AdMob / Google Mobile Ads - interstitial, rewarded, app open */
            "com.google.android.gms.ads.AdActivity",
            /* Pangle / ByteDance */
            "com.bytedance.sdk.openadsdk.activity.TTInterstitialActivity",
            "com.bytedance.sdk.openadsdk.activity.TTFullScreenVideoActivity",
            "com.bytedance.sdk.openadsdk.activity.TTRewardVideoActivity",
            "com.bytedance.sdk.openadsdk.activity.TTAppOpenAdActivity",
            /* Mintegral */
            "com.mintegral.msdk.activity.MTGInterstitialActivity",
            "com.mintegral.msdk.activity.MTGRewardActivity",
            /* Tapjoy */
            "com.tapjoy.TJAdUnitActivity",
            "com.tapjoy.TJContentActivity",
            /* Tencent GDT - full screen video / rewarded */
            "com.qq.e.ads.ADActivity",
            "com.qq.e.ads.rewardvideo.RewardVideoADActivity",
            /* Unity Ads */
            "com.unity3d.services.ads.adunit.AdUnitActivity"
    ));

    private ActivityBlocking() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static void blockInterstitialActivities(final String packageName,
                                                   final PackageReadyParam lpparam)
    {
        try
        {
            Util.findAndHookMethod("android.app.Activity", lpparam.getClassLoader(), "onCreate",
                    Bundle.class, (XposedInterface.Hooker) chain ->
                    {
                        Object thisObj = chain.getThisObject();
                        if (thisObj instanceof Activity)
                        {
                            Activity activity = (Activity) thisObj;
                            String clazz = activity.getClass().getName();

                            if (matches(clazz))
                            {
                                Util.log(packageName, "Finishing ad activity: " + clazz);
                                Util.notifyRemoveAdView(null, packageName, 1);
                                activity.finish();
                            }
                        }
                        return chain.proceed();
                    });
        }
        catch (Throwable e)
        {
            Util.log(packageName, "ActivityBlocking: " + e);
        }
    }

    private static boolean matches(String clazz)
    {
        for (String prefix : KNOWN_ACTIVITY_PREFIXES)
        {
            if (clazz.startsWith(prefix))
            {
                return true;
            }
        }

        /* User-defined prefixes from Settings -> Custom ad class prefixes. */
        try
        {
            SharedPreferences pref = Main.getModPrefs();
            if (pref != null)
            {
                String user = pref.getString(Common.KEY_USER_BLOCK_PREFIXES, "");
                if (user != null)
                {
                    for (String line : user.split("\n"))
                    {
                        String prefix = line.trim();
                        if (!prefix.isEmpty() && clazz.startsWith(prefix))
                        {
                            return true;
                        }
                    }
                }
            }
        }
        catch (Throwable ignored)
        {
        }

        return false;
    }
}
