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

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModuleInterface;
import de.robv.android.xposed.XC_MethodHook;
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

public class Main extends XposedModule
{
    private static final String MY_PACKAGE_NAME = Main.class.getPackage().getName();

    private static String MODULE_PATH;
    public static Set<String> patterns = new HashSet<>();
    public static Integer xposedVersionCode;
    private static SharedPreferences pref;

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

    public static SharedPreferences getModPrefs() { return pref; }

    private static void appSpecific(String packageName, LoadPackageParam lpparam)
    {
        _2chMate.handleLoadPackage(packageName, lpparam);
        OneWeather.handleLoadPackage(packageName, lpparam);
        NextMedia.handleLoadPackage(packageName, lpparam);
        Viafree.handleLoadPackage(packageName, lpparam);
    }

    public Main(XposedInterface base, XposedModuleInterface.ModuleLoadedParam param) {
        super(base, param);
        xposedVersionCode = XposedInterface.API;
        if (param.isSystemServer()) return;
        MODULE_PATH = getApplicationInfo().sourceDir;
        Util.notifyWorker = Executors.newSingleThreadExecutor();
        UnpackResources();
        log("MinMinGuard 3.1.4: API 100 module constructor; process=" + param.getProcessName());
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
    public void onPackageLoaded(XposedModuleInterface.PackageLoadedParam loaded) {
        final String packageName = loaded.getPackageName();
        log("MinMinGuard 3.1.4: onPackageLoaded " + packageName + ", firstPackage=" + loaded.isFirstPackage());
        if (!loaded.isFirstPackage() || "android".equals(packageName) || "system".equals(packageName)) return;
        if (MY_PACKAGE_NAME.equals(packageName)) {
            try {
                Class<?> status = loaded.getClassLoader().loadClass(RuntimeStatus.class.getName());
                status.getField("reportedApi").setInt(null, XposedInterface.API);
                status.getField("selfHookObserved").setBoolean(null, true);
                log("MinMinGuard 3.1.4: self callback recorded");
                try {
                    XposedHelpers.findAndHookMethod(status, "hookProbe", new XC_MethodHook() {
                        @Override protected void beforeHookedMethod(MethodHookParam param) {
                            param.setResult(true);
                        }
                    });
                    status.getField("selfProbeStatus").set(null, "registered; callback not observed");
                } catch (Throwable t) {
                    status.getField("selfProbeStatus").set(null, "registration failed");
                    log("MinMinGuard 3.1.4: self hook registration failed", t);
                }
            } catch (Throwable t) { log("MinMinGuard 3.1.4: self callback failed", t); }
            return;
        }
        try {
            pref = getRemotePreferences(PolicySnapshot.GROUP);
            if (pref == null || !pref.getBoolean(PolicySnapshot.READY, false)) {
                log("MinMinGuard 3.1.4: no published remote policy; skipping " + packageName);
                return;
            }
            boolean enabled = isEnabled(pref, packageName);
            log("MinMinGuard 3.1.4: remote policy readable; target " + packageName + " enabled=" + enabled);
            if (!enabled) return;
            Util.DEBUG = pref.getBoolean(Common.KEY_DEBUG_LOG, Util.DEBUG);
            // The 7244 release exposes a legacy LoadPackageParam with a
            // CopyOnWriteArraySet constructor. Reuse the unchanged ad SDK hooks.
            final LoadPackageParam lpparam = LoadPackageParam.class
                .getConstructor(java.util.concurrent.CopyOnWriteArraySet.class)
                .newInstance(new java.util.concurrent.CopyOnWriteArraySet<>());
            lpparam.packageName = packageName;
            lpparam.classLoader = loaded.getClassLoader();
            lpparam.appInfo = loaded.getApplicationInfo();
            lpparam.isFirstApplication = true;
            // The previous build waited for Application.attach before installing
            // the blockers. API 100 already supplies the target class loader;
            // install directly, independently of that additional lifecycle hook.
            final java.util.List<String> networks = ApiBlocking.install(packageName, lpparam);
            try { appSpecific(packageName, lpparam); }
            catch (Throwable t) { log("MinMinGuard 3.1.4: app-specific hooks failed", t); }
            try { NameBlocking.nameBasedBlocking(packageName, lpparam); }
            catch (Throwable t) { log("MinMinGuard 3.1.4: view hooks failed", t); }
            try { ActivityBlocking.blockInterstitialActivities(packageName, lpparam); }
            catch (Throwable t) { log("MinMinGuard 3.1.4: activity hooks failed", t); }
            try {
                if (pref.getBoolean(packageName + "_url", false)) UrlFiltering.removeWebViewAds(packageName, lpparam);
            } catch (Throwable t) { log("MinMinGuard 3.1.4: URL hooks failed", t); }
            log("MinMinGuard 3.1.4: hook registration attempted for " + packageName + "; SDK matches=" + networks.size());
            // Optional lifecycle hook is now only for statistics/diagnostics.
            try {
                XposedHelpers.findAndHookMethod(Application.class, "attach", Context.class, new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam param) {
                        log("MinMinGuard 3.1.4: Application.attach callback " + packageName);
                        try {
                            Application app = (Application) param.thisObject;
                            Util.setCurrentApplication(app);
                            for (String network : networks) Util.notifyAdNetwork(app, packageName, network);
                        } catch (Throwable t) { log("MinMinGuard 3.1.4: stats initialization failed", t); }
                    }
                });
                log("MinMinGuard 3.1.4: Application.attach hook registered " + packageName);
            } catch (Throwable t) { log("MinMinGuard 3.1.4: optional stats hook failed", t); }
        } catch (Throwable t) { log("MinMinGuard 3.1.4: target setup failed " + packageName, t); }
    }
}
