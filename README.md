<p align="center">
  <img src="images/ic_launcher.png" alt="MinMinGuard Next" />
</p>

# MinMinGuard Next

> **MinMinGuard Next** is the actively maintained successor of the original
> [MinMinGuard](http://forum.xda-developers.com/xposed/modules/xposed-minminguard-v1-7-0-cancelled-t2597332)
> Xposed module. It is a **separate project**: rebuilt with a modern Material 3 UI, a fresh
> package id (`tw.fatminmin.xposed.minminguard.next`), and support for today's Xposed
> runtimes (LSPosed / Vector).

- [Introduction](#introduction)
- [Compatibility](#compatibility)
- [Installation](#installation)
- [Discussion and Supports](#discussion-and-supports)
- [Developing and Contributing](#developing-and-contributing)
- [Building](#building)
- [Legal and Licensing](#legal-and-licensing)

## Introduction

MinMinGuard Next is an ad-remover made with the Xposed Framework for Android. It can completely remove both the ads inside apps and the empty space caused by those ads. Conventional ads-removing apps are only able to block the ad content, but the space taken by the ad will still remain unused (black). MinMinGuard Next successfully removes that black space, which extends the app window and makes your user-experience better!

<p align="center">
  <img src="images/compare.png" alt="Comparison" width="600" />
</p>

How it works:

- **API-based blocking** – intercepts the ad SDK calls (`loadAd`, `displayAd`, `showInterstitial`, ...) of 50+ ad networks and returns empty results / removes the banner views.
- **Name-based blocking** – watches `ViewGroup.addView()` / `LayoutInflater.inflate()` for known ad view classes and collapses them.
- **URL filtering** – optional per-app WebView filtering using the bundled host/pattern lists.
- **Per-app control** – Auto / Blacklist / Whitelist modes with per-app toggles and blocking statistics.

## Compatibility

- **Android 8.0 – 17 (API 26 – 37)**, built against Android 17 (`compileSdk 37.0`, `targetSdk 36`, `minSdk 26`).
- **Framework**: modern `libxposed` API 102 compatible runtimes:
  - **LSPosed** (`libxposed` API 102)
  - **Vector** (the actively maintained LSPosed successor by JingMatrix, `libxposed` API 102)
- **Root managers**: Magisk, **KernelSU** and **APatch**.

### KernelSU / APatch notes

MinMinGuard Next itself needs no special support code to run on KernelSU or APatch – it is a regular
LSPosed module. KernelSU/APatch do not include a Zygisk environment, so install a Zygisk provider
first and then an LSPosed-compatible framework:

1. Install a Zygisk provider module: **ZygiskNext** or **NeoZygisk** (open-source alternative).
2. Install **LSPosed** or **Vector** (the framework runs on top of the Zygisk provider).
3. Install the MinMinGuard Next APK and enable it in the framework's manager app, with only the apps you want to filter in scope. Do not select the Android system framework.
4. Reboot and enable MinMinGuard Next for the apps you want.

The main screen shows the detected framework (LSPosed / Vector / EdXposed, API version) and root
manager (Magisk / KernelSU / APatch) in the status bar.

## Installation

1. Download the latest APK from the [Releases](https://github.com/rushiranpise/MinMinGuard/releases) page.
2. Install it as a normal app.
3. Enable the module in your Xposed framework's manager (LSPosed / Vector / Xposed Installer) and
   select only the test app in the module scope, then restart the app.
4. Open MinMinGuard Next and pick a mode:
   - **Auto**: block ads in every app.
   - **Blacklist**: only block in apps you toggle on.
   - **Whitelist**: block everywhere except apps you toggle on.

## Discussion and Supports

If you have any idea or need some support, you are welcome to open an issue on the
[GitHub repository](https://github.com/rushiranpise/MinMinGuard). For the original (discontinued)
MinMinGuard project, see the
[Xda Developers forum](http://forum.xda-developers.com/xposed/modules/xposed-minminguard-v1-7-0-cancelled-t2597332).

## Developing and Contributing

### Adding a new ad network into support

You may find some apps' ads are not blocked by MinMinGuard Next. This usually happens because the app
uses an ad SDK that is not yet supported (e.g. a local ad provider, or a new SDK). Adding support
for a new network is a small, self-contained task:

1.  **Find the ad SDK inside a real app.** Install an app that still shows ads and pull its APK
    (`adb pull` or an APK extractor). Open the classes with a decompiler (jadx / APKTool) and look
    for the SDK's package root (e.g. `com.something.sdk.ads`). Identify the **banner view class**
    (e.g. `...AdView`) and the **loading/showing methods** (`loadAd`, `showInterstitial`, ...).
2.  **Create a blocker class** in
    `app/src/main/java/tw/fatminmin/xposed/minminguard/next/blocker/adnetwork/`, extending `Blocker`.
3.  **Register it** in the `blockers` array in `Main.java`.
4.  **Build, install, enable, and test** in LSPosed (see below).

#### The `Blocker` contract

```java
public abstract class Blocker {
    abstract public boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam);
    abstract public String getBanner();
    abstract public String getBannerPrefix();
    public String getName() { return getClass().getSimpleName(); }
}
```

- `handleLoadPackage` – **API-based blocking**. Hook the SDK's ad-loading methods and neuter them.
- `getBanner` / `getBannerPrefix` – **name-based blocking**. Return the banner view class name and
  its package prefix so the `ViewGroup.addView()` / `LayoutInflater.inflate()` hooks can collapse
  the ad's empty space. Return `null`/`null` to skip name-based blocking.

#### The `ApiBlocking` helpers

All helpers return `true` when the target class/method was actually hooked:

| Helper | What it does |
|---|---|
| `removeBanner(pkg, cls, func, lp)` | Hooks a banner method and makes it a no-op so the view collapses |
| `removeBannerWithResult(pkg, cls, func, result, lp)` | Same, but the method returns `result` |
| `blockAdFunction(pkg, cls, func, lp)` | Blocks a method by short-circuiting it |
| `blockAdFunctionExact(pkg, cls, func, param..., lp)` | Blocks only the overload matching the given parameters |
| `blockAdFunctionWithResult(pkg, cls, func, result, lp)` | Blocks and returns `result` instead of executing |
| `blockAdFunctionWithResultExact(pkg, cls, func, params..., result, lp)` | Same, with exact-parameter matching |

`Util.log(pkg, msg)` writes to the Xposed log – use it to debug whether a hook fired.

#### Example: the current `Flurry` blocker

```java
public class Flurry extends Blocker {
  public static final String BANNER = "com.flurry.android.FlurryAds";
  public static final String BANNER_PREFIX = "com.flurry.android";
  public static final String NATIVE_AD = "com.flurry.android.ads.FlurryAdNative";

  @Override public String getBannerPrefix() { return BANNER_PREFIX; }
  @Override public String getBanner() { return BANNER; }

  public boolean handleLoadPackage(final String packageName, PackageReadyParam lpparam) {
    boolean result = false;
    result |= ApiBlocking.removeBanner(packageName, BANNER, "displayAd", lpparam);
    result |= ApiBlocking.blockAdFunction(packageName, BANNER, "fetchAd", lpparam);
    result |= ApiBlocking.blockAdFunction(packageName, NATIVE_AD, "fetchAd", lpparam);
    return result;
  }
}
```

#### Activating your blocker

Add it to the `blockers` array in `Main.java` – this is the ONLY registration point:

```java
public static Blocker[] blockers = {
        new Ad2iction(), new Adbert(), new Adcolony(), new Adfurikun(), new AdMarvel(), new AppodealMRAID(), new GoogleAdmob(), new GoogleGms(), new Adtech(), new Amazon(), new Amobee(),
        new Aotter(), new AppBrain(), new Applovin(), new Appnext(), new Avocarrot(), new Bonzai(), new Chartboost(), new Clickforce(), new Domob(), new Facebook(),
        new Freewheel(), new Flurry(), new GoogleGmsDoubleClick(), new Hodo(), new Inmobi(), new Intowow(), new Ironsource(), new KuAd(), new mAdserve(), new Madvertise(),
        new MasAd(), new MdotM(), new Millennial(), new Mobclix(), new MobFox(), new MoPub(), new Nend(), new Og(), new Onelouder(), new OpenX(), new SmartAdserver(), new SourcekitMRAID(),
        new Startapp(), new Tapfortap(), new TWMads(), new UnityAds(), new Vpadn(), new Vpon(), new Vungle(), new Waystorm(), new Yandex(),
        // new MyNewNetwork()  <-- add yours here
};
```

#### Testing

1. Build and install the debug APK.
2. In LSPosed, enable the module and add the test app to its scope (or use **Auto** mode).
3. Reboot, open the test app, and check `LSPosed log` for your `Util.log` messages.
4. If the ad is gone **and** the empty space collapses, your blocker works. If only the ad content
   is gone but the space remains, your `getBanner()`/`getBannerPrefix()` need fixing (name-based
   blocking is what removes the empty banner space).

## Building

Requirements: JDK 17, Android SDK with platform **android-37.0** (Android 17).

```bash
./gradlew assembleDebug          # debug APK
./gradlew assembleRelease        # release APK (unsigned, sign with uber-apk-signer)
```

The module uses the modern [libxposed API](https://github.com/libxposed/api) (`io.github.libxposed:api:102.0.0`, `compileOnly`) and [libxposed Service](https://github.com/libxposed/service) (`io.github.libxposed:service:102.0.0`, `implementation`) from Maven Central, with module metadata declared in `app/src/main/resources/META-INF/xposed/` (`java_init.list`, `module.prop`, `scope.list`).

## Legal and Licensing

MinMinGuard Next is licensed under the [GPL-3.0 license](LICENSE). It is a continuation of the
original MinMinGuard project by fatminmin, which was also GPL-3.0.

## Device trial notes

This compatibility branch requires modern libxposed API 102. It uses private remote preferences, declines to filter when policy is unavailable, installs hooks before application startup, and does not alter system-server package visibility. Blocking statistics are best effort on Android 11+ when the target cannot see the manager content provider; ad blocking does not depend on those reports. Begin with one nonessential app in LSPosed scope and verify enable/disable after force-stopping it. Do not scope system_server. No Android 15 device validation is implied by a successful build.
