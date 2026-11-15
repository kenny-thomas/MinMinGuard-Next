package tw.fatminmin.xposed.minminguard.next.blocker;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;

/**
 * Created by fatminmin on 2015/10/27.
 */
public abstract class Blocker
{
    /**
     * @param packageName target package name
     * @param lpparam package ready parameters from libxposed API
     * @return True if current handling app uses this ad network. False otherwise.
     */
    abstract public boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam);

    abstract public String getBanner();

    abstract public String getBannerPrefix();

    public String getName()
    {
        return getClass().getSimpleName();
    }
}
