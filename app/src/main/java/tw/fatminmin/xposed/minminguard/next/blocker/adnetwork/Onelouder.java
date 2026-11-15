package tw.fatminmin.xposed.minminguard.next.blocker.adnetwork;

import android.view.View;

import java.lang.reflect.Method;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Blocker;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;

public class Onelouder extends Blocker
{
    private static final String BANNER = "com.onelouder.adlib.AdView";
    private static final String BANNER_PREFIX = "com.onelouder.adlib";

    @Override
    public boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        try
        {
            Class<?> adView = Util.findClass(BANNER, lpparam.getClassLoader());
            Util.hookAllMethods(adView, "setVisibility", chain ->
            {
                Util.log(packageName, "Detect onelouder AdView setVisibility in " + packageName);
                Object[] newArgs = chain.getArgs().toArray();
                if (newArgs.length > 0)
                {
                    newArgs[0] = View.GONE;
                }
                return chain.proceed(newArgs);
            });

            final Method method = Util.findMethodBestMatch(adView, "setVisibility", Integer.class);

            Util.hookAllMethods(adView, "addProxiedAdView", chain ->
            {
                Util.log(packageName, "Detect onelouder addProxiedAdView in " + packageName);
                method.invoke(chain.getThisObject(), View.GONE);
                return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
            });

            Util.hookAllMethods(adView, "resume", chain ->
            {
                Util.log(packageName, "Detect onelouder AdView resume in " + packageName);
                method.invoke(chain.getThisObject(), View.GONE);
                return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
            });

            Class<?> interad = Util.findClass("com.onelouder.adlib.AdInterstitial", lpparam.getClassLoader());
            Util.hookAllMethods(interad, "displayInterstitial", chain ->
            {
                Util.log(packageName, "Detect onelouder AdInterstitial displayInterstitial in " + packageName);
                return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
            });

            Util.log(packageName, packageName + " uses onelouder");
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            return false;
        }
        return true;
    }

    @Override
    public String getBannerPrefix()
    {
        return BANNER_PREFIX;
    }

    @Override
    public String getBanner()
    {
        return BANNER;
    }
}
