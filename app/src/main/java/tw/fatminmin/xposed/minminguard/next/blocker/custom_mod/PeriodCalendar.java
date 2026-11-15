package tw.fatminmin.xposed.minminguard.next.blocker.custom_mod;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;

/**
 * Created by fatminmin on 2015/10/30.
 */
final class PeriodCalendar
{
    private PeriodCalendar() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        return false;
    }
}
