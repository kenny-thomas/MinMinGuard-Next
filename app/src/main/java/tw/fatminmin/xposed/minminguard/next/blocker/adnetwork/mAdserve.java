package tw.fatminmin.xposed.minminguard.next.blocker.adnetwork;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Blocker;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;

public class mAdserve extends Blocker
{
    private static final String BANNER = "com.adsdk.sdk.banner.InAppWebView";
    private static final String BANNER_PREFIX = "com.adsdk.sdk.banner";

    @Override
    public boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        try
        {
            Class<?> adView = Util.findClass(BANNER, lpparam.getClassLoader());
            Util.hookAllConstructors(adView, chain ->
            {
                Util.log(packageName, "Detect mAdserve InAppWebView constructor in " + packageName);
                return null;
            });
            Util.log(packageName, packageName + " uses mAdserve");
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
