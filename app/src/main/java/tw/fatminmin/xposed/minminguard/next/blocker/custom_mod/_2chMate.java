package tw.fatminmin.xposed.minminguard.next.blocker.custom_mod;

import android.view.View;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;

public final class _2chMate
{
    private _2chMate() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        if (!"jp.co.airfront.android.a2chMate".equals(packageName))
        {
            return false;
        }

        try
        {
            final Class<?> viewGroupClass = Util.findClass("android.view.ViewGroup", lpparam.getClassLoader());
            Util.hookAllMethods(viewGroupClass, "addView", chain ->
            {
                if (!chain.getArgs().isEmpty() && chain.getArg(0) instanceof View)
                {
                    final View view = (View) chain.getArg(0);
                    if ("jp.syoboi.a2chMate.view.MyAdView".equals(view.getClass().getName()))
                    {
                        Util.log(packageName, "Detect 2chmate MyAdView in " + packageName);
                        return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
                    }
                }
                return chain.proceed();
            });
            Util.log(packageName, packageName + " is 2chmate");
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            return false;
        }

        return true;
    }
}
