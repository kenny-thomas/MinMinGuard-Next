package tw.fatminmin.xposed.minminguard.next.blocker;

import android.content.Context;
import android.view.View;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.Main;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;

/**
 * Created by fatminmin on 2015/10/27.
 */
public final class ApiBlocking
{

    public static void handle(final String packageName, final PackageReadyParam lpparam, final Context context)
    {
        for (Blocker blocker : Main.blockers)
        {
            try
            {
                String name = blocker.getClass().getSimpleName();
                boolean result = blocker.handleLoadPackage(packageName, lpparam);

                if (result)
                {
                    Util.notifyAdNetwork(context, packageName, name);
                }
            }
            catch (Exception | LinkageError e)
            {
                Util.log(packageName, e.toString());
            }
        }
    }

    /*
        Used for blocking banner function and removing banner
     */
    public static boolean removeBanner(final String packageName, final String bannerClass, final String bannerFunc, final PackageReadyParam lpparam)
    {
        return removeBannerInternal(packageName, bannerClass, bannerFunc, null, false, lpparam);
    }

    public static boolean removeBannerWithResult(final String packageName, final String bannerClass, final String bannerFunc, final Object result, final PackageReadyParam lpparam)
    {
        return removeBannerInternal(packageName, bannerClass, bannerFunc, result, true, lpparam);
    }

    private static boolean removeBannerInternal(final String packageName, final String bannerClass, final String bannerFunc, final Object result, final boolean hasResult, final PackageReadyParam lpparam)
    {
        try
        {
            Util.hookAllMethods(bannerClass, lpparam.getClassLoader(), bannerFunc, chain ->
            {
                String debugMsg = String.format("removeBannerWithResult: Detect %s %s in %s", bannerClass, bannerFunc, packageName);
                Util.log(packageName, debugMsg);

                Object thisObj = chain.getThisObject();
                if (thisObj instanceof View)
                {
                    ViewBlocking.removeAdView(packageName, (View) thisObj);
                }

                return Util.returnDefaultOrResult(chain.getExecutable(), result, hasResult);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("removeBannerWithResult: Method %s not found in %s.", bannerFunc, bannerClass));
            }
            return false;
        }
        return true;
    }

    /*
        Used for blocking ad functions
     */
    public static boolean blockAdFunction(final String packageName, final String adClass, final String adFunc, final PackageReadyParam lpparam)
    {
        try
        {
            Util.hookAllMethods(adClass, lpparam.getClassLoader(), adFunc, chain ->
            {
                String debugMsg = String.format("blockAdFunction: Detect %s %s in %s", adClass, adFunc, packageName);
                Util.log(packageName, debugMsg);
                Util.notifyRemoveAdView(null, packageName, 1);

                return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("blockAdFunction: Method %s not found in %s.", adFunc, adClass));
            }
            return false;
        }

        return true;
    }

    public static boolean blockAdFunctionExact(final String packageName, final String adClass, final String adFunc, final Object parameter, final PackageReadyParam lpparam)
    {
        try
        {
            Util.findAndHookMethod(adClass, lpparam.getClassLoader(), adFunc, parameter, (XposedInterface.Hooker) chain ->
            {
                String debugMsg = String.format("Detect %s %s(%s) in %s", adClass, adFunc, parameter.toString(), packageName);
                Util.log(packageName, debugMsg);
                Util.notifyRemoveAdView(null, packageName, 1);

                return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("blockAdFunction: Method %s(%s) not found in %s.", adFunc, parameter.toString(), adClass));
            }
            return false;
        }

        return true;
    }

    public static boolean blockAdFunctionExact(final String packageName, final String adClass, final String adFunc, final Object parameter1, final Object parameter2, final PackageReadyParam lpparam)
    {
        try
        {
            Util.findAndHookMethod(adClass, lpparam.getClassLoader(), adFunc, parameter1, parameter2, (XposedInterface.Hooker) chain ->
            {
                String debugMsg = String.format("Detect %s %s(%s, %s) in %s", adClass, adFunc, parameter1.toString(), parameter2.toString(), packageName);
                Util.log(packageName, debugMsg);
                Util.notifyRemoveAdView(null, packageName, 1);

                return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("blockAdFunction: Method %s(%s, %s) not found in %s.", adFunc, parameter1.toString(), parameter2.toString(), adClass));
            }
            return false;
        }

        return true;
    }

    public static boolean blockAdFunctionExact(final String packageName, final String adClass, final String adFunc, final Object parameter1, final Object parameter2, final Object parameter3, final PackageReadyParam lpparam)
    {
        try
        {
            Util.findAndHookMethod(adClass, lpparam.getClassLoader(), adFunc, parameter1, parameter2, parameter3, (XposedInterface.Hooker) chain ->
            {
                String debugMsg = String.format("Detect %s %s(%s, %s, %s) in %s", adClass, adFunc, parameter1.toString(), parameter2.toString(), parameter3.toString(), packageName);
                Util.log(packageName, debugMsg);
                Util.notifyRemoveAdView(null, packageName, 1);

                return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("blockAdFunction: Method %s(%s, %s, %s) not found in %s.", adFunc, parameter1.toString(), parameter2.toString(), parameter3.toString(), adClass));
            }
            return false;
        }

        return true;
    }

    public static boolean blockAdFunctionWithResult(final String packageName, final String adClass, final String adFunc, final Object result, final PackageReadyParam lpparam)
    {
        try
        {
            Util.hookAllMethods(adClass, lpparam.getClassLoader(), adFunc, chain ->
            {
                String debugMsg = String.format("blockAdFunctionWithResult: Detect %s %s in %s", adClass, adFunc, packageName);
                Util.log(packageName, debugMsg);
                Util.notifyRemoveAdView(null, packageName, 1);

                return Util.returnDefaultOrResult(chain.getExecutable(), result, true);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("blockAdFunctionWithResult: Method %s not found in %s.", adFunc, adClass));
            }
            return false;
        }

        return true;
    }

    public static boolean blockAdFunctionWithResultExact(final String packageName, final String adClass, final String adFunc, final Object parameter, final Object result, final PackageReadyParam lpparam)
    {
        try
        {
            Util.findAndHookMethod(adClass, lpparam.getClassLoader(), adFunc, parameter, (XposedInterface.Hooker) chain ->
            {
                String debugMsg = String.format("Detect %s %s(%s) in %s", adClass, adFunc, parameter.toString(), packageName);
                Util.log(packageName, debugMsg);
                Util.notifyRemoveAdView(null, packageName, 1);

                return Util.returnDefaultOrResult(chain.getExecutable(), result, true);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("blockAdFunctionWithResult: Method %s(%s) not found in %s.", adFunc, parameter.toString(), adClass));
            }
            return false;
        }

        return true;
    }

    public static boolean blockAdFunctionWithResultExact(final String packageName, final String adClass, final String adFunc, final Object parameter1, final Object parameter2, final Object result, final PackageReadyParam lpparam)
    {
        try
        {
            Util.findAndHookMethod(adClass, lpparam.getClassLoader(), adFunc, parameter1, parameter2, (XposedInterface.Hooker) chain ->
            {
                String debugMsg = String.format("Detect %s %s(%s, %s) in %s", adClass, adFunc, parameter1.toString(), parameter2.toString(), packageName);
                Util.log(packageName, debugMsg);
                Util.notifyRemoveAdView(null, packageName, 1);

                return Util.returnDefaultOrResult(chain.getExecutable(), result, true);
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            if (e instanceof NoSuchMethodError)
            {
                Util.log(packageName, String.format("blockAdFunctionWithResultExact: Method %s(%s, %s) not found in %s.", adFunc, parameter1.toString(), parameter2.toString(), adClass));
            }
            return false;
        }

        return true;
    }
}
