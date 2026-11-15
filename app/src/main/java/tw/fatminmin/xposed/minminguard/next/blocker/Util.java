package tw.fatminmin.xposed.minminguard.next.blocker;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.util.Log;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;

import io.github.libxposed.api.XposedInterface;
import tw.fatminmin.xposed.minminguard.next.BuildConfig;
import tw.fatminmin.xposed.minminguard.next.Common;
import tw.fatminmin.xposed.minminguard.next.Main;

public final class Util
{
    // change it to false for release build
    public static boolean DEBUG = BuildConfig.DEBUG;

    public static ExecutorService notifyWorker;

    public static final String TAG = "MinMinGuard";
    private static final String PACKAGE = "tw.fatminmin.xposed.minminguard.next";

    private static volatile Application sCurrentApplication;

    public static final class ClassNotFoundError extends Error
    {
        public ClassNotFoundError(Throwable cause)
        {
            super(cause);
        }
    }

    private Util() throws InstantiationException
    {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static Boolean xposedEnabled()
    {
        return Common.getXposedService() != null || Main.getInstance() != null;
    }

    public static String getAppVersion(Context context)
    {
        String version = null;
        PackageManager pm = context.getPackageManager();

        try
        {
            version = pm.getPackageInfo(PACKAGE, 0).versionName;
        }
        catch (PackageManager.NameNotFoundException ignored)
        {
        }

        return version;
    }

    public static void log(String packageName, String msg)
    {
        if (DEBUG)
        {
            Main module = Main.getInstance();
            if (module != null)
            {
                try
                {
                    module.log(Log.INFO, TAG, packageName + ": " + msg);
                    return;
                }
                catch (Throwable ignored)
                {
                }
            }
            Log.d(TAG, packageName + ": " + msg);
        }
    }

    public static void setCurrentApplication(Application app)
    {
        if (app != null)
        {
            sCurrentApplication = app;
        }
    }

    @SuppressLint("PrivateApi")
    public static Application getCurrentApplication()
    {
        if (sCurrentApplication != null)
        {
            return sCurrentApplication;
        }
        try
        {
            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Method currentAppMethod = atClass.getDeclaredMethod("currentApplication");
            currentAppMethod.setAccessible(true);
            Object app = currentAppMethod.invoke(null);
            if (app instanceof Application)
            {
                sCurrentApplication = (Application) app;
                return sCurrentApplication;
            }
        }
        catch (Throwable ignored)
        {
        }

        return null;
    }

    public static void saveLog(final File dest, final Context context, final Handler handler)
    {
        handler.post(new Runnable()
        {
            @Override
            public void run()
            {
            }
        });
    }

    public static void notifyAdNetwork(final Context context, final String pkgName, final String adNetwork)
    {
        if (context == null) return;
        new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                try
                {
                    ContentResolver resolver = context.getContentResolver();
                    Uri uri = Uri.parse("content://tw.fatminmin.xposed.minminguard.next/");
                    ContentValues values = new ContentValues();

                    values.put(Common.KEY_PKG_NAME, pkgName);
                    values.put(Common.KEY_NETWORK, adNetwork);
                    resolver.update(uri, values, null, null);
                }
                catch (Exception ignored)
                {
                }
            }
        }).start();
    }

    public static void notifyRemoveAdView(final Context context, final String pkgName, final int blockNum)
    {
        final Context mContext = (context != null) ? context : getCurrentApplication();
        if (mContext == null || notifyWorker == null) return;

        Runnable task = new Runnable()
        {
            @Override
            public void run()
            {
                try
                {
                    ContentResolver resolver = mContext.getContentResolver();
                    Uri uri = Uri.parse("content://tw.fatminmin.xposed.minminguard.next/");
                    ContentValues values = new ContentValues();

                    values.put(Common.KEY_PKG_NAME, pkgName);
                    values.put(Common.KEY_BLOCK_NUM, blockNum);
                    resolver.update(uri, values, null, null);
                }
                catch (Exception ignored)
                {
                }
            }
        };

        notifyWorker.submit(task);
    }

    public static Class<?> findClass(String className, ClassLoader classLoader)
    {
        try
        {
            return Class.forName(className.trim(), false, classLoader != null ? classLoader : ClassLoader.getSystemClassLoader());
        }
        catch (ClassNotFoundException e)
        {
            throw new ClassNotFoundError(e);
        }
    }

    public static XposedInterface.HookHandle hookMethod(Executable executable, XposedInterface.Hooker hooker)
    {
        Main module = Main.getInstance();
        if (module == null)
        {
            throw new IllegalStateException("XposedModule instance is not attached");
        }
        return module.hook(executable)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(hooker);
    }

    public static void hookAllMethods(String className, ClassLoader classLoader, String methodName, XposedInterface.Hooker hooker)
    {
        Class<?> clazz = findClass(className, classLoader);
        hookAllMethods(clazz, methodName, hooker);
    }

    public static void hookAllMethods(Class<?> clazz, String methodName, XposedInterface.Hooker hooker)
    {
        int count = 0;
        for (Method method : clazz.getDeclaredMethods())
        {
            if (method.getName().equals(methodName))
            {
                method.setAccessible(true);
                hookMethod(method, hooker);
                count++;
            }
        }
        if (count == 0)
        {
            Class<?> superClass = clazz.getSuperclass();
            while (superClass != null && superClass != Object.class && count == 0)
            {
                for (Method method : superClass.getDeclaredMethods())
                {
                    if (method.getName().equals(methodName))
                    {
                        method.setAccessible(true);
                        hookMethod(method, hooker);
                        count++;
                    }
                }
                superClass = superClass.getSuperclass();
            }
        }
        if (count == 0)
        {
            throw new NoSuchMethodError(clazz.getName() + "#" + methodName);
        }
    }

    public static void hookAllConstructors(Class<?> clazz, XposedInterface.Hooker hooker)
    {
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        if (constructors.length == 0)
        {
            throw new NoSuchMethodError(clazz.getName() + "#<init>");
        }
        for (Constructor<?> constructor : constructors)
        {
            constructor.setAccessible(true);
            hookMethod(constructor, hooker);
        }
    }

    public static Method findMethodExact(Class<?> clazz, String methodName, ClassLoader classLoader, Object... parameterTypes)
    {
        Class<?>[] paramClasses = new Class<?>[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++)
        {
            Object type = parameterTypes[i];
            if (type instanceof Class<?>)
            {
                paramClasses[i] = (Class<?>) type;
            }
            else if (type instanceof String)
            {
                paramClasses[i] = findClass((String) type, classLoader);
            }
            else
            {
                throw new IllegalArgumentException("Unsupported parameter type descriptor: " + type);
            }
        }

        Class<?> current = clazz;
        while (current != null)
        {
            try
            {
                Method m = current.getDeclaredMethod(methodName, paramClasses);
                m.setAccessible(true);
                return m;
            }
            catch (NoSuchMethodException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodError(clazz.getName() + "#" + methodName);
    }

    public static Method findMethodBestMatch(Class<?> clazz, String methodName, Class<?>... paramTypes)
    {
        Class<?> current = clazz;
        while (current != null)
        {
            for (Method m : current.getDeclaredMethods())
            {
                if (m.getName().equals(methodName) && m.getParameterCount() == paramTypes.length)
                {
                    m.setAccessible(true);
                    return m;
                }
            }
            current = current.getSuperclass();
        }
        throw new NoSuchMethodError(clazz.getName() + "#" + methodName);
    }

    public static XposedInterface.HookHandle findAndHookMethod(String className, ClassLoader classLoader, String methodName, Object... parameterTypesAndHooker)
    {
        if (parameterTypesAndHooker.length == 0 || !(parameterTypesAndHooker[parameterTypesAndHooker.length - 1] instanceof XposedInterface.Hooker))
        {
            throw new IllegalArgumentException("Last argument must be XposedInterface.Hooker");
        }
        XposedInterface.Hooker hooker = (XposedInterface.Hooker) parameterTypesAndHooker[parameterTypesAndHooker.length - 1];
        Object[] paramTypes = new Object[parameterTypesAndHooker.length - 1];
        System.arraycopy(parameterTypesAndHooker, 0, paramTypes, 0, paramTypes.length);

        Class<?> clazz = findClass(className, classLoader);
        Method method = findMethodExact(clazz, methodName, classLoader, paramTypes);
        return hookMethod(method, hooker);
    }

    public static Object callMethod(Object obj, String methodName, Object... args) throws Exception
    {
        if (obj == null) return null;
        Class<?> current = obj.getClass();
        while (current != null)
        {
            for (Method m : current.getDeclaredMethods())
            {
                if (m.getName().equals(methodName) && m.getParameterCount() == args.length)
                {
                    m.setAccessible(true);
                    return m.invoke(obj, args);
                }
            }
            current = current.getSuperclass();
        }
        throw new NoSuchMethodException(obj.getClass().getName() + "#" + methodName);
    }

    public static Object getObjectField(Object obj, String fieldName) throws Exception
    {
        if (obj == null) return null;
        Class<?> current = obj.getClass();
        while (current != null)
        {
            try
            {
                Field f = current.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(obj);
            }
            catch (NoSuchFieldException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(obj.getClass().getName() + "#" + fieldName);
    }

    /**
     * Safely resolves the return value for a short-circuited method hook so primitive or typed
     * return signatures never fail with ClassCastException or NullPointerException in libxposed API 102.
     */
    public static Object returnDefaultOrResult(Executable executable, Object explicitResult, boolean hasExplicitResult)
    {
        if (!(executable instanceof Method))
        {
            return null;
        }
        Class<?> returnType = ((Method) executable).getReturnType();
        if (returnType == void.class || returnType == Void.class)
        {
            return null;
        }
        if (hasExplicitResult)
        {
            if (explicitResult == null)
            {
                if (!returnType.isPrimitive()) return null;
            }
            else if (returnType.isInstance(explicitResult) || isBoxedMatch(returnType, explicitResult.getClass()))
            {
                return explicitResult;
            }
        }
        if (returnType == boolean.class || returnType == Boolean.class) return false;
        if (returnType == int.class || returnType == Integer.class) return 0;
        if (returnType == long.class || returnType == Long.class) return 0L;
        if (returnType == float.class || returnType == Float.class) return 0f;
        if (returnType == double.class || returnType == Double.class) return 0.0d;
        if (returnType == short.class || returnType == Short.class) return (short) 0;
        if (returnType == byte.class || returnType == Byte.class) return (byte) 0;
        if (returnType == char.class || returnType == Character.class) return '\0';
        return null;
    }

    private static boolean isBoxedMatch(Class<?> primitiveType, Class<?> boxedType)
    {
        return (primitiveType == boolean.class && boxedType == Boolean.class)
                || (primitiveType == int.class && boxedType == Integer.class)
                || (primitiveType == long.class && boxedType == Long.class)
                || (primitiveType == float.class && boxedType == Float.class)
                || (primitiveType == double.class && boxedType == Double.class)
                || (primitiveType == short.class && boxedType == Short.class)
                || (primitiveType == byte.class && boxedType == Byte.class)
                || (primitiveType == char.class && boxedType == Character.class);
    }
}
