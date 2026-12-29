package tw.fatminmin.xposed.minminguard.next;

import android.content.Context;
import android.content.SharedPreferences;
import android.app.Application;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.zip.ZipFile;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;
import tw.fatminmin.xposed.minminguard.next.blocker.ActivityBlocking;
import tw.fatminmin.xposed.minminguard.next.blocker.ApiBlocking;
import tw.fatminmin.xposed.minminguard.next.blocker.Blocker;
import tw.fatminmin.xposed.minminguard.next.blocker.NameBlocking;
import tw.fatminmin.xposed.minminguard.next.blocker.UrlFiltering;
import tw.fatminmin.xposed.minminguard.next.blocker.Util;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Ad2iction;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.AdMarvel;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Adbert;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Adcolony;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Adfurikun;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Adtech;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Amazon;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Amobee;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Aotter;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.AppBrain;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Applovin;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Appnext;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.AppodealMRAID;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Avocarrot;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Bonzai;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Chartboost;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Clickforce;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Domob;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Facebook;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Flurry;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Freewheel;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.GoogleAdmob;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.GoogleGms;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.GoogleGmsDoubleClick;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Hodo;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Inmobi;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Intowow;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Ironsource;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.KuAd;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Madvertise;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.MasAd;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.MdotM;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Millennial;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.MoPub;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.MobFox;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Mobclix;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Nend;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Og;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Pangle;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.TencentGDT;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Mintegral;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Tapjoy;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Onelouder;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.OpenX;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.SmartAdserver;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.SourcekitMRAID;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Startapp;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.TWMads;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Tapfortap;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.UnityAds;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Vpadn;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Vpon;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Vungle;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Waystorm;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Yandex;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.mAdserve;
import tw.fatminmin.xposed.minminguard.next.blocker.custom_mod.NextMedia;
import tw.fatminmin.xposed.minminguard.next.blocker.custom_mod.OneWeather;
import tw.fatminmin.xposed.minminguard.next.blocker.custom_mod.Viafree;
import tw.fatminmin.xposed.minminguard.next.blocker.custom_mod._2chMate;

public class Main implements IXposedHookZygoteInit, IXposedHookLoadPackage
{
    private static final String MY_PACKAGE_NAME = Main.class.getPackage().getName();

    private static String MODULE_PATH;
    public static Set<String> patterns = new HashSet<>();
    public static Integer xposedVersionCode;
    private static XSharedPreferences pref;

    public static Blocker[] blockers = {
            /* Popular adnetwork */
            new Ad2iction(), new Adbert(), new Adcolony(), new Adfurikun(), new AdMarvel(), new AppodealMRAID(), new GoogleAdmob(), new GoogleGms(), new Adtech(), new Amazon(), new Amobee(),
            new Aotter(), new AppBrain(), new Applovin(), new Appnext(), new Avocarrot(), new Bonzai(), new Chartboost(), new Clickforce(), new Domob(), new Facebook(),
            new Freewheel(), new Flurry(), new GoogleGmsDoubleClick(), new Hodo(), new Inmobi(), new Intowow(), new Ironsource(), new KuAd(), new mAdserve(), new Madvertise(),
            new MasAd(), new MdotM(), new Millennial(), new Mobclix(), new MobFox(), new MoPub(), new Nend(), new Og(), new Onelouder(), new OpenX(), new SmartAdserver(), new SourcekitMRAID(),
            new Startapp(), new Tapfortap(), new TWMads(), new UnityAds(), new Vpadn(), new Vpon(), new Vungle(), new Waystorm(), new Yandex(),
            /* Modern SDKs */
            new Pangle(), new Mintegral(), new Tapjoy(), new TencentGDT(),
            /* Custom Mod*/
    };

    private static boolean isEnabled(SharedPreferences prefs, String pkgName)
    {
        if (prefs == null) return false;
        try {
            return FilterPolicy.allows(prefs.getString(Common.KEY_MODE, Common.VALUE_MODE_BLACKLIST),
                    prefs.getBoolean(pkgName, false), prefs.getBoolean(Common.getWhiteListKey(pkgName), false));
        } catch (RuntimeException unavailable) { return false; }
    }

    public static XSharedPreferences getModPrefs() { return pref; }

    private static void appSpecific(String packageName, LoadPackageParam lpparam)
    {
        _2chMate.handleLoadPackage(packageName, lpparam);
        OneWeather.handleLoadPackage(packageName, lpparam);
        NextMedia.handleLoadPackage(packageName, lpparam);
        Viafree.handleLoadPackage(packageName, lpparam);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void initZygote(StartupParam startupParam) throws Throwable
    {
        try
        {
            xposedVersionCode = XposedBridge.getXposedVersion();
        }
        catch (Throwable e)
        {
            xposedVersionCode = 93;
        }
        XposedBridge.log("MinMinGuard 3.1.3: initZygote, legacy API " + xposedVersionCode);

        MODULE_PATH = startupParam.modulePath;

        /* Load the host / url-filtering pattern lists from our own APK.
           The original code used XModuleResources which only works on legacy
           Xposed (< API 90); on LSPosed / Vector the pattern lists were never
           loaded, silently disabling URL filtering. Reading the assets straight
           from the module APK works on every framework. */
        UnpackResources();

        Util.notifyWorker = Executors.newSingleThreadExecutor();

        // Read the current preference file in each target process, not in zygote.
    }

    private void UnpackResources()
    {
        try
        {
            addPatternsFromAsset("host/output_file");
            addPatternsFromAsset("host/mmg_pattern");
        }
        catch (Exception e)
        {
            Util.log(MY_PACKAGE_NAME, "Failed to load pattern lists: " + e);
        }
    }

    private void addPatternsFromAsset(String assetPath)
    {
        try (ZipFile zip = new ZipFile(new File(MODULE_PATH)))
        {
            InputStream in = zip.getInputStream(zip.getEntry("assets/" + assetPath));
            if (in != null)
            {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) != -1)
                {
                    bos.write(buf, 0, n);
                }
                in.close();

                String decoded = new String(bos.toByteArray(), "UTF-8");
                String[] sUrls = decoded.split("\n");
                Collections.addAll(patterns, sUrls);
                Util.log(MY_PACKAGE_NAME, "Loaded " + sUrls.length + " patterns from " + assetPath);
            }
        }
        catch (Exception e)
        {
            Util.log(MY_PACKAGE_NAME, "Failed to read " + assetPath + ": " + e);
        }
    }

    @Override
    public void handleLoadPackage(final LoadPackageParam lpparam)
    {
        final String packageName = lpparam.packageName;
        XposedBridge.log("MinMinGuard 3.1.3: handleLoadPackage " + packageName
                + ", firstApplication=" + lpparam.isFirstApplication);
        if (MY_PACKAGE_NAME.equals(packageName)) {
            try {
                Class<?> status = XposedHelpers.findClass(RuntimeStatus.class.getName(), lpparam.classLoader);
                XposedHelpers.setStaticIntField(status, "reportedApi", xposedVersionCode != null ? xposedVersionCode : -1);
                XposedHelpers.setStaticBooleanField(status, "selfHookObserved", true);
                XposedBridge.log("MinMinGuard 3.1.3: manager self callback recorded");
            } catch (Throwable t) {
                XposedBridge.log("MinMinGuard 3.1.3: self callback failed: " + t);
            }
            return;
        }
        // Never modify package permissions or install hooks in system_server.
        if ("android".equals(packageName) || "system".equals(packageName) || !lpparam.isFirstApplication) return;
        try {
            XposedHelpers.findAndHookMethod(Application.class, "attach", Context.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        pref = new XSharedPreferences(MY_PACKAGE_NAME, Common.MOD_PREFS);
                        pref.reload();
                        if (!pref.getFile().canRead()) {
                            XposedBridge.log("MinMinGuard: prefs unavailable for " + packageName + "; skipping hooks");
                            return;
                        }
                        boolean enabled = isEnabled(pref, packageName);
                        XposedBridge.log("MinMinGuard 3.1.3: policy readable; target " + packageName + " enabled=" + enabled);
                        if (!enabled) return;
                        Util.DEBUG = pref.getBoolean(Common.KEY_DEBUG_LOG, Util.DEBUG);
                        Util.setCurrentApplication((Application) param.thisObject);
                        ApiBlocking.handle(packageName, lpparam, param);
                        appSpecific(packageName, lpparam);
                        NameBlocking.nameBasedBlocking(packageName, lpparam);
                        ActivityBlocking.blockInterstitialActivities(packageName, lpparam);
                        if (pref.getBoolean(packageName + "_url", false)) UrlFiltering.removeWebViewAds(packageName, lpparam);
                        XposedBridge.log("MinMinGuard 3.1.3: completed hook setup for " + packageName);
                    } catch (Throwable t) {
                        XposedBridge.log("MinMinGuard: " + packageName + ": " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("MinMinGuard: cannot hook Application.attach for " + packageName + ": " + t);
        }
    }
}
