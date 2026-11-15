# Modern libxposed API rules: preserve XposedModule entry classes and rewrite META-INF/xposed/java_init.list
-dontwarn io.github.libxposed.annotation.**
-adaptresourcefilecontents META-INF/xposed/java_init.list
-keep,allowoptimization,allowobfuscation public class * extends io.github.libxposed.api.XposedModule {
    public <init>();
}

-keep class tw.fatminmin.xposed.minminguard.next.Main { *; }
-keep class tw.fatminmin.xposed.minminguard.next.blocker.Util { *; }
-keep class tw.fatminmin.xposed.minminguard.next.Common { *; }
-keep class tw.fatminmin.xposed.minminguard.next.FrameworkInfo { *; }
-keep class tw.fatminmin.xposed.minminguard.next.blocker.Blocker { *; }
-keep class tw.fatminmin.xposed.minminguard.next.blocker.adnetwork.** { *; }
-keep class tw.fatminmin.xposed.minminguard.next.blocker.custom_mod.** { *; }
