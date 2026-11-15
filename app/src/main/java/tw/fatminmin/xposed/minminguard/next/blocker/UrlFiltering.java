package tw.fatminmin.xposed.minminguard.next.blocker;

import android.view.View;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.Main;
import tw.fatminmin.xposed.minminguard.next.blocker.Util.ClassNotFoundError;

public final class UrlFiltering
{
    private static boolean adExist = false;

    public static boolean removeWebViewAds(final String packageName, PackageReadyParam lpparam)
    {
        try
        {
            Class<?> adView = Util.findClass("android.webkit.WebView", lpparam.getClassLoader());

            Util.hookAllMethods(adView, "loadUrl", chain ->
            {
                String url = !chain.getArgs().isEmpty() ? (String) chain.getArg(0) : "";
                adExist = urlFiltering(url, "", chain, packageName);
                if (adExist)
                {
                    return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
                }
                return chain.proceed();
            });

            Util.hookAllMethods(adView, "loadData", chain ->
            {
                String data = !chain.getArgs().isEmpty() ? (String) chain.getArg(0) : "";
                adExist = urlFiltering("", data, chain, packageName);
                if (adExist)
                {
                    return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
                }
                return chain.proceed();
            });

            Util.hookAllMethods(adView, "loadDataWithBaseURL", chain ->
            {
                String url = chain.getArgs().size() > 0 ? (String) chain.getArg(0) : "";
                String data = chain.getArgs().size() > 1 ? (String) chain.getArg(1) : "";
                adExist = urlFiltering(url, data, chain, packageName);
                if (adExist)
                {
                    return Util.returnDefaultOrResult(chain.getExecutable(), null, false);
                }
                return chain.proceed();
            });
        }
        catch (ClassNotFoundError | NoSuchMethodError e)
        {
            Util.log(packageName, packageName + " can not clear webview ads");
            return false;
        }
        return adExist;
    }

    private static boolean urlFiltering(String url, String data, XposedInterface.Chain chain, String packageName)
    {
        Util.log(packageName, "Url filtering");

        if (url == null)
            url = "";
        if (data == null)
            data = "";

        try
        {
            url = URLDecoder.decode(url, "UTF-8");
        }
        catch (UnsupportedEncodingException | IllegalArgumentException e)
        {
            // ignore malformed percent encoding
        }

        Util.log(packageName, packageName + " url:\n" + url);

        for (String adUrl : Main.patterns)
        {
            if (!adUrl.isEmpty() && url.contains(adUrl))
            {
                Util.log(packageName, "Detect " + packageName + " load url from " + adUrl);
                if (chain.getThisObject() instanceof View)
                {
                    ViewBlocking.removeAdView(packageName, (View) chain.getThisObject());
                }
                return true;
            }
        }

        Util.log(packageName, packageName + " data:\n" + data);

        try
        {
            data = URLDecoder.decode(data, "UTF-8");
        }
        catch (Exception ignored)
        {
        }

        for (String adUrl : Main.patterns)
        {
            if (!adUrl.isEmpty() && data.contains(adUrl))
            {
                Util.log(packageName, "Detect " + packageName + " load data from " + adUrl);
                if (chain.getThisObject() instanceof View)
                {
                    ViewBlocking.removeAdView(packageName, (View) chain.getThisObject());
                }
                return true;
            }
        }

        return false;
    }
}
