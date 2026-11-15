package tw.fatminmin.xposed.minminguard.next.blocker.custom_mod;

import java.util.ArrayList;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;

public final class Viafree
{
    private static final String PKG = "viafree.android";
    private static final String CLASS_NAME = "com.viafree.android.videoplayer.ad.models.Freewheel";
    private static final String METHOD = "f";

    private Viafree() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        if (!lpparam.getPackageName().contains(PKG))
        {
            return false;
        }

        try
        {
            Util.findAndHookMethod(CLASS_NAME, lpparam.getClassLoader(), METHOD,
                    (XposedInterface.Hooker) chain ->
                    {
                        Util.notifyRemoveAdView(null, packageName, 1);
                        return new ArrayList<>();
                    });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            return false;
        }

        return true;
    }
}
