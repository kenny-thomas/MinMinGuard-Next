package tw.fatminmin.xposed.minminguard.next.blocker.adnetwork;

import android.view.View;

import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.blocker.Blocker;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;
import tw.fatminmin.xposed.minminguard.next.blocker.ViewBlocking;

public class Og extends Blocker
{
    private static final String BANNER = "com.og.wa.AdWebView";
    private static final String BANNER_PREFIX = "com.og.wa";

    @Override
    public boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam)
    {
        try
        {
            final Class<?> adView = Util.findClass(BANNER, lpparam.getClassLoader());
            final Class<?> webView = Util.findClass("android.webkit.WebView", lpparam.getClassLoader());
            Util.hookAllMethods(webView, "loadUrl", chain ->
            {
                Object thisObj = chain.getThisObject();
                if (adView.isInstance(thisObj))
                {
                    Util.log(packageName, "Detect og AdWebView loadUrl in " + packageName);
                    if (thisObj instanceof View)
                    {
                        ViewBlocking.removeAdView(packageName, (View) thisObj);
                    }
                    return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
                }
                return chain.proceed();
            });
            Util.log(packageName, packageName + " uses Og AdWebView");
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
