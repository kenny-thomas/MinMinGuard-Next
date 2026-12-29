package tw.fatminmin.xposed.minminguard.next.blocker.adnetwork;

import tw.fatminmin.xposed.minminguard.next.blocker.returntypes.HookReturnValue;
import android.view.View;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.XposedHelpers.ClassNotFoundError;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Blocker;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;

import java.lang.reflect.Method;

public class Onelouder extends Blocker
{

    private static final String BANNER = "com.onelouder.adlib.AdView";
    private static final String BANNER_PREFIX = "com.onelouder.adlib";

    //TODO Use APIBlocking
    public boolean handleLoadPackage(final String packageName, LoadPackageParam lpparam)
    {
        try
        {
            Class<?> adView = XposedHelpers.findClass("com.onelouder.adlib.AdView", lpparam.classLoader);
            XposedBridge.hookAllMethods(adView, "setVisibility", new XC_MethodHook()
            {

                @Override
                protected void beforeHookedMethod(MethodHookParam param)
                {
                    Util.log(packageName, "Detect onelouder AdView setVisibility in " + packageName);

                    param.args[0] = View.GONE;
                }
            });

            final Method method = XposedHelpers.findMethodBestMatch(adView, "setVisibility", Integer.class);

            XposedBridge.hookAllMethods(adView, "addProxiedAdView", new XC_MethodHook()
            {

                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable
                {
                    Util.log(packageName, "Detect onelouder addProxiedAdView in " + packageName);

                    method.invoke(param.thisObject, View.GONE);
                    param.setResult(HookReturnValue.returnDefaultOrResult(param.method, null, false));
                }
            });

            XposedBridge.hookAllMethods(adView, "resume", new XC_MethodHook()
            {

                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable
                {
                    Util.log(packageName, "Detect onelouder AdView resume in " + packageName);

                    method.invoke(param.thisObject, View.GONE);
                    param.setResult(HookReturnValue.returnDefaultOrResult(param.method, null, false));
                }
            });

            Class<?> interad = XposedHelpers.findClass("com.onelouder.adlib.AdInterstitial", lpparam.classLoader);
            XposedBridge.hookAllMethods(interad, "displayInterstitial", new XC_MethodHook()
            {

                @Override
                protected void beforeHookedMethod(MethodHookParam param)
                {
                    Util.log(packageName, "Detect onelouder AdInterstitial displayInterstitial in " + packageName);
                    param.setResult(HookReturnValue.returnDefaultOrResult(param.method, null, false));
                }
            });

            Util.log(packageName, packageName + " uses onelouder");
        }
        catch (ClassNotFoundError e)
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
