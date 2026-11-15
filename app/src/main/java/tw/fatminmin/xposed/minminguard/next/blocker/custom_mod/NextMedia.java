package tw.fatminmin.xposed.minminguard.next.blocker.custom_mod;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.ApiBlocking;

/**
 * Created by fatminmin on 2016/2/7.
 */
public final class NextMedia
{
    private static final String AD_UTILS = "com.nextmediatw.data.AdUtils";

    private NextMedia() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static void handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        ApiBlocking.blockAdFunctionWithResult(packageName, AD_UTILS, "skipAd", true, lpparam);
    }
}
