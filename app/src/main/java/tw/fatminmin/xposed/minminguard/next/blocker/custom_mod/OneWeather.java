package tw.fatminmin.xposed.minminguard.next.blocker.custom_mod;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;

public final class OneWeather
{
    private OneWeather() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        try
        {
            Class<?> adView = Util.findClass("com.handmark.expressweather.billing.BillingUtils", lpparam.getClassLoader());
            Util.hookAllMethods(adView, "isPurchased", chain -> Boolean.TRUE);
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            return false;
        }
        return true;
    }
}
