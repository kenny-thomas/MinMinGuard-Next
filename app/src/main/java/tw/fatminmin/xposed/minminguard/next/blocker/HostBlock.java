package tw.fatminmin.xposed.minminguard.next.blocker;

import android.util.Log;

import java.net.InetAddress;
import java.net.UnknownHostException;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam;
import tw.fatminmin.xposed.minminguard.next.Main;

@Deprecated
public final class HostBlock
{
    private static final String UNABLE_TO_RESOLVE_HOST = "Unable to resolve host";

    public static void block(PackageReadyParam lpparam)
    {
        ClassLoader cl = lpparam.getClassLoader();
        Class<?> inetAddrClz = Util.findClass("java.net.InetAddress", cl);
        Class<?> inetSockAddrClz = Util.findClass("java.net.InetSocketAddress", cl);
        Class<?> socketClz = Util.findClass("java.net.Socket", cl);
        Class<?> ioBridgeClz = Util.findClass("libcore.io.IoBridge", cl);

        Util.hookAllConstructors(socketClz, chain ->
        {
            if (!chain.getArgs().isEmpty() && chain.getArg(0) != null)
            {
                Object obj = chain.getArg(0);
                String host = "";
                if (obj instanceof String)
                {
                    host = (String) obj;
                }
                else if (obj instanceof InetAddress)
                {
                    host = ((InetAddress) obj).getHostName();
                }
                if (Main.patterns.contains(host))
                {
                    return null;
                }
            }
            return chain.proceed();
        });

        XposedInterface.Hooker inetAddrHookSingleResult = chain ->
        {
            String host = !chain.getArgs().isEmpty() && chain.getArg(0) instanceof String
                    ? (String) chain.getArg(0) : "";
            if (Main.patterns.contains(host))
            {
                Log.d("inet_before_host", host);
                throw new UnknownHostException(UNABLE_TO_RESOLVE_HOST);
            }
            return chain.proceed();
        };

        Util.hookAllMethods(inetAddrClz, "getByName", inetAddrHookSingleResult);
        Util.hookAllMethods(inetAddrClz, "getByAddress", inetAddrHookSingleResult);
        Util.hookAllMethods(inetAddrClz, "getAllByName", inetAddrHookSingleResult);

        Util.hookAllMethods(inetSockAddrClz, "createUnresolved", inetAddrHookSingleResult);
        Util.hookAllConstructors(inetSockAddrClz, chain ->
        {
            if (!chain.getArgs().isEmpty() && chain.getArg(0) instanceof String)
            {
                String host = (String) chain.getArg(0);
                if (Main.patterns.contains(host))
                {
                    Log.d("inet_before_host", host);
                    throw new UnknownHostException(UNABLE_TO_RESOLVE_HOST);
                }
            }
            return chain.proceed();
        });

        XposedInterface.Hooker ioBridgeHook = chain ->
        {
            if (chain.getArgs().size() > 1 && chain.getArg(1) instanceof InetAddress)
            {
                InetAddress addr = (InetAddress) chain.getArg(1);
                String host = addr.getHostName();
                String ip = addr.getHostAddress();
                Log.d("fatminmin_iobridge", host + ":" + ip);

                if (Main.patterns.contains(host) || Main.patterns.contains(ip))
                {
                    throw new UnknownHostException(UNABLE_TO_RESOLVE_HOST);
                }
            }
            return chain.proceed();
        };

        Util.hookAllMethods(ioBridgeClz, "connect", ioBridgeHook);
        Util.hookAllMethods(ioBridgeClz, "connectErrno", ioBridgeHook);
    }
}
