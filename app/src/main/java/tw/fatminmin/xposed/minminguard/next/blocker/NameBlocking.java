package tw.fatminmin.xposed.minminguard.next.blocker;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.Common;
import tw.fatminmin.xposed.minminguard.next.Main;

/**
 * Created by fatminmin on 2015/10/27.
 */
public final class NameBlocking
{

    private static boolean matchBannerName(String clazzName, String banner, String bannerPrefix)
    {
        if (banner != null && banner.equals(clazzName))
        {
            return true;
        }

        return bannerPrefix != null && clazzName.startsWith(bannerPrefix);
    }

    /* User-defined view class prefixes (Settings -> Custom ad class prefixes). */
    private static List<String> userPrefixes = null;

    private static List<String> getUserPrefixes()
    {
        if (userPrefixes != null)
        {
            return userPrefixes;
        }
        userPrefixes = new ArrayList<>();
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
                        if (!prefix.isEmpty())
                        {
                            userPrefixes.add(prefix);
                        }
                    }
                }
            }
        }
        catch (Throwable ignored)
        {
        }
        return userPrefixes;
    }

    private static Boolean isAdView(Context context, String pkgName, String clazzName)
    {
        // android widgets
        if (clazzName.startsWith("android"))
            return false;

        // corner case
        if (clazzName.startsWith("com.google.ads"))
            return true;

        // user-defined prefixes
        for (String prefix : getUserPrefixes())
        {
            if (clazzName.startsWith(prefix))
            {
                Util.notifyAdNetwork(context, pkgName, "Custom");
                return true;
            }
        }

        for (Blocker blocker : Main.blockers)
        {
            String name = blocker.getClass().getSimpleName();
            String banner = blocker.getBanner();
            String bannerPrefix = blocker.getBannerPrefix();

            if (matchBannerName(clazzName, banner, bannerPrefix))
            {
                Util.notifyAdNetwork(context, pkgName, name);
                return true;
            }
        }
        return false;
    }

    private static Boolean isAdView(Context context, String pkgName, View view)
    {
        Class<?> clazz = view.getClass();
        int level = 1;

        for (int i = 0; i < level && clazz != null; i++)
        {
            String clazzName = clazz.getName();

            if (isAdView(context, pkgName, clazzName))
                return true;

            clazz = clazz.getSuperclass();
        }

        return false;
    }

    private static void clearAdViewInLayout(final String packageName, final View view)
    {
        if (view == null) return;

        if (isAdView(view.getContext(), packageName, view))
        {
            ViewBlocking.removeAdView(packageName, view);
            Util.log(packageName, "clearAdViewInLayout: " + view.getClass().getName());
        }

        if (view instanceof ViewGroup)
        {
            ViewGroup vg = (ViewGroup) view;

            for (int i = 0; i < vg.getChildCount(); i++)
            {
                clearAdViewInLayout(packageName, vg.getChildAt(i));
            }
        }
    }

    public static void nameBasedBlocking(final String pkgName, final PackageReadyParam lpparam)
    {
        ClassLoader cl = lpparam.getClassLoader();

        Util.hookAllMethods("android.view.ViewGroup", cl, "addView", chain ->
        {
            View view = !chain.getArgs().isEmpty() && chain.getArg(0) instanceof View
                    ? (View) chain.getArg(0) : null;

            if (view != null && isAdView(view.getContext(), pkgName, view))
            {
                Util.log(pkgName, "NameBasedBlocking before addView: " + view.getClass().getName());
                ViewBlocking.removeAdView(pkgName, view);
            }

            Object result = chain.proceed();

            if (view != null && isAdView(view.getContext(), pkgName, view))
            {
                Util.log(pkgName, "NameBasedBlocking after addView: " + view.getClass().getName());
                ViewBlocking.removeAdView(pkgName, view);
            }

            return result;
        });

        Util.hookAllMethods("android.app.Activity", cl, "setContentView", chain ->
        {
            Object result = chain.proceed();
            Object thisObj = chain.getThisObject();
            if (thisObj instanceof Activity)
            {
                Activity ac = (Activity) thisObj;
                if (ac.getWindow() != null && ac.getWindow().getDecorView() != null)
                {
                    ViewGroup root = ac.getWindow().getDecorView().findViewById(android.R.id.content);
                    if (root != null)
                    {
                        clearAdViewInLayout(pkgName, root);
                    }
                }
            }
            return result;
        });

        Util.hookAllMethods("android.view.LayoutInflater", cl, "inflate", chain ->
        {
            Object result = chain.proceed();
            if (result instanceof View)
            {
                clearAdViewInLayout(pkgName, (View) result);
            }
            return result;
        });
    }
}
