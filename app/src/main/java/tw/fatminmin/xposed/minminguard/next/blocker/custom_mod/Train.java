package tw.fatminmin.xposed.minminguard.next.blocker.custom_mod;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;

final class Train
{
    private static final String PKG = "idv.nightgospel.TWRailScheduleLookUp";

    private Train() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static void handleLoadPackage(PackageReadyParam lpparam)
    {
        if (!PKG.equals(lpparam.getPackageName()))
        {
            return;
        }

        try
        {
            Util.findAndHookMethod("com.waystorm.ads.WSAdBanner", lpparam.getClassLoader(),
                    "setWSAdListener", "com.waystorm.ads.WSAdListener",
                    (XposedInterface.Hooker) chain ->
                    {
                        Util.log(PKG, "Prevent WSAdBanner setWSAdListener " + PKG);
                        return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
                    });
        }
        catch (Throwable ignored)
        {
        }
    }
}
