package tw.fatminmin.xposed.minminguard.next;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import io.github.libxposed.api.XposedModuleInterface.SystemServerStartingParam;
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
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Mintegral;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.MoPub;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.MobFox;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Mobclix;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Nend;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Og;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Onelouder;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.OpenX;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Pangle;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.SmartAdserver;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.SourcekitMRAID;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Startapp;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.TWMads;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Tapfortap;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.Tapjoy;
import tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.TencentGDT;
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
    public static final String MY_PACKAGE_NAME = "tw.fatminmin.xposed.minminguard.next";
    private static final String QUERY_ALL_PACKAGES = "android.permission.QUERY_ALL_PACKAGES";

    private static volatile Main sInstance;
    private static String MODULE_PATH;
    public static Set<String> patterns = new HashSet<>();
    public static Integer xposedVersionCode;
    private static SharedPreferences pref;
    private static boolean sSystemServerHooked = false;

    public static Blocker[] blockers = {
            /* Popular adnetwork */
            new Ad2iction(), new Adbert(), new Adcolony(), new Adfurikun(), new AdMarvel(), new AppodealMRAID(), new GoogleAdmob(), new GoogleGms(), new Adtech(), new Amazon(), new Amobee(),
            new Aotter(), new AppBrain(), new Applovin(), new Appnext(), new Avocarrot(), new Bonzai(), new Chartboost(), new Clickforce(), new Domob(), new Facebook(),
            new Freewheel(), new Flurry(), new GoogleGmsDoubleClick(), new Hodo(), new Inmobi(), new Intowow(), new Ironsource(), new KuAd(), new mAdserve(), new Madvertise(),
            new MasAd(), new MdotM(), new Millennial(), new Mobclix(), new MobFox(), new MoPub(), new Nend(), new Og(), new Onelouder(), new OpenX(), new SmartAdserver(), new SourcekitMRAID(),
            new Startapp(), new Tapfortap(), new TWMads(), new UnityAds(), new Vpadn(), new Vpon(), new Vungle(), new Waystorm(), new Yandex(),
            /* Modern SDKs */
            new Pangle(), new Mintegral(), new Tapjoy(), new TencentGDT(),
    };

    public Main()
    {
        super();
    }

    @Nullable
    public static Main getInstance()
    {
        return sInstance;
    }

    @Nullable
    public static SharedPreferences getModPrefs()
    {
        if (pref != null)
        {
            return pref;
        }
        Main instance = sInstance;
        if (instance != null)
        {
            try
            {
                if ((instance.getFrameworkProperties() & XposedInterface.PROP_CAP_REMOTE) != 0)
                {
                    pref = instance.getRemotePreferences(Common.MOD_PREFS);
                }
            }
            catch (Throwable t)
            {
                Util.log(MY_PACKAGE_NAME, "getRemotePreferences failed: " + t);
            }
        }
        return pref;
    }

    public static boolean isEnabled(@Nullable SharedPreferences prefs, String pkgName)
    {
        if (prefs == null)
        {
            /* Default to enabled when embedded or before remote preferences are initialized */
            return true;
        }
        String mode = prefs.getString(Common.KEY_MODE, Common.VALUE_MODE_BLACKLIST);

        if (Common.VALUE_MODE_AUTO.equals(mode))
        {
            return true;
        }
        else if (Common.VALUE_MODE_BLACKLIST.equals(mode))
        {
            return prefs.getBoolean(pkgName, false);
        }
        else
        {
            return !prefs.getBoolean(Common.getWhiteListKey(pkgName), false);
        }
    }

    private static void appSpecific(String packageName, PackageReadyParam lpparam)
    {
        _2chMate.handleLoadPackage(packageName, lpparam);
        OneWeather.handleLoadPackage(packageName, lpparam);
        NextMedia.handleLoadPackage(packageName, lpparam);
        Viafree.handleLoadPackage(packageName, lpparam);
    }

    @Override
    public void onModuleLoaded(@NonNull ModuleLoadedParam param)
    {
        sInstance = this;
        try
        {
            xposedVersionCode = getApiVersion();
        }
        catch (Throwable e)
        {
            xposedVersionCode = XposedInterface.API_102;
        }

        try
        {
            MODULE_PATH = getModuleApplicationInfo().sourceDir;
        }
        catch (Throwable e)
        {
            MODULE_PATH = null;
        }

        if (Util.notifyWorker == null)
        {
            Util.notifyWorker = Executors.newSingleThreadExecutor();
        }

        if (!param.isSystemServer())
        {
            unpackResources();
        }

        getModPrefs();
    }

    @Override
    public void onSystemServerStarting(@NonNull SystemServerStartingParam param)
    {
        if (Build.VERSION.SDK_INT > 29 && !sSystemServerHooked)
        {
            sSystemServerHooked = true;
            ClassLoader sysCl = param.getClassLoader();
            hookRestorePermissionState(sysCl, "com.android.server.pm.permission.PermissionManagerServiceImpl");
            hookRestorePermissionState(sysCl, "com.android.server.pm.permission.PermissionManagerService");
        }
    }

    private void unpackResources()
    {
        if (MODULE_PATH == null || !patterns.isEmpty())
        {
            return;
        }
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
        if (MODULE_PATH == null) return;
        try (ZipFile zip = new ZipFile(new File(MODULE_PATH)))
        {
            ZipEntry entry = zip.getEntry("assets/" + assetPath);
            if (entry == null) return;
            try (InputStream in = zip.getInputStream(entry))
            {
                if (in != null)
                {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) != -1)
                    {
                        bos.write(buf, 0, n);
                    }

                    String decoded = new String(bos.toByteArray(), StandardCharsets.UTF_8);
                    String[] sUrls = decoded.split("\n");
                    Collections.addAll(patterns, sUrls);
                    Util.log(MY_PACKAGE_NAME, "Loaded " + sUrls.length + " patterns from " + assetPath);
                }
            }
        }
        catch (Exception e)
        {
            Util.log(MY_PACKAGE_NAME, "Failed to read " + assetPath + ": " + e);
        }
    }

    @Override
    public void onPackageReady(@NonNull final PackageReadyParam lpparam)
    {
        final String packageName = lpparam.getPackageName();

        if (MY_PACKAGE_NAME.equals(packageName))
        {
            return;
        }

        if ("android".equals(packageName))
        {
            if (Build.VERSION.SDK_INT > 29 && !sSystemServerHooked)
            {
                sSystemServerHooked = true;
                hookRestorePermissionState(lpparam.getClassLoader(), "com.android.server.pm.permission.PermissionManagerServiceImpl");
                hookRestorePermissionState(lpparam.getClassLoader(), "com.android.server.pm.permission.PermissionManagerService");
            }
            return;
        }

        if (!lpparam.isFirstPackage())
        {
            return;
        }

        try
        {
            Util.findAndHookMethod("android.app.Application", lpparam.getClassLoader(), "onCreate", (XposedInterface.Hooker) chain ->
            {
                Object result = chain.proceed();
                Object thisObj = chain.getThisObject();
                if (thisObj instanceof Application)
                {
                    Util.setCurrentApplication((Application) thisObj);
                }

                Context context = thisObj instanceof Context ? (Context) thisObj : Util.getCurrentApplication();
                if (context == null)
                {
                    Util.log(packageName, "failed to get context");
                    return result;
                }

                SharedPreferences currentPref = getModPrefs();
                if (isEnabled(currentPref, packageName))
                {
                    Util.log(packageName, "is enabled for MinMinGuard");

                    // Api based blocking
                    ApiBlocking.handle(packageName, lpparam, context);
                    appSpecific(packageName, lpparam);

                    // Name based blocking
                    NameBlocking.nameBasedBlocking(packageName, lpparam);

                    // Full-screen interstitial / rewarded activity killer
                    ActivityBlocking.blockInterstitialActivities(packageName, lpparam);

                    // URL filtering
                    if (currentPref != null && currentPref.getBoolean(packageName + "_url", false))
                    {
                        UrlFiltering.removeWebViewAds(packageName, lpparam);
                    }
                }
                return result;
            });
        }
        catch (Throwable t)
        {
            Util.log(packageName, "Failed to hook Application.onCreate: " + t);
        }
    }

    /**
     * Hooks every overload of {@code restorePermissionState} on the given PermissionManager
     * implementation class and injects QUERY_ALL_PACKAGES into the package's requested permissions.
     */
    @SuppressWarnings("unchecked")
    private static void hookRestorePermissionState(final ClassLoader classLoader, final String className)
    {
        try
        {
            Class<?> clazz = Util.findClass(className, classLoader);
            Util.hookAllMethods(clazz, "restorePermissionState", chain ->
            {
                try
                {
                    if (!chain.getArgs().isEmpty())
                    {
                        Object pkg = chain.getArg(0);
                        if (pkg != null)
                        {
                            String pkgName = null;
                            try
                            {
                                pkgName = (String) Util.callMethod(pkg, "getPackageName");
                            }
                            catch (Throwable ignored)
                            {
                            }
                            if (pkgName == null)
                            {
                                try
                                {
                                    pkgName = (String) Util.getObjectField(pkg, "packageName");
                                }
                                catch (Throwable ignored)
                                {
                                }
                            }

                            SharedPreferences currentPref = getModPrefs();
                            if (pkgName != null && isEnabled(currentPref, pkgName))
                            {
                                Object permissionsObj = null;
                                try
                                {
                                    permissionsObj = Util.getObjectField(pkg, "requestedPermissions");
                                }
                                catch (Throwable ignored)
                                {
                                }
                                if (permissionsObj == null)
                                {
                                    try
                                    {
                                        permissionsObj = Util.callMethod(pkg, "getRequestedPermissions");
                                    }
                                    catch (Throwable ignored)
                                    {
                                    }
                                }

                                if (permissionsObj instanceof Collection)
                                {
                                    Collection<?> permissions = (Collection<?>) permissionsObj;
                                    if (!permissions.contains(QUERY_ALL_PACKAGES))
                                    {
                                        try
                                        {
                                            ((Collection<String>) permissions).add(QUERY_ALL_PACKAGES);
                                            Util.log(MY_PACKAGE_NAME, "Added " + QUERY_ALL_PACKAGES + " to " + pkgName);
                                        }
                                        catch (UnsupportedOperationException | ClassCastException e)
                                        {
                                            Util.log(MY_PACKAGE_NAME, "Could not add QUERY_ALL_PACKAGES to " + pkgName + ": " + e);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                catch (Throwable t)
                {
                    Util.log(MY_PACKAGE_NAME, "restorePermissionState hook error: " + t);
                }
                return chain.proceed();
            });
        }
        catch (Throwable e)
        {
            Util.log(MY_PACKAGE_NAME, className + " -> " + e);
        }
    }
}
