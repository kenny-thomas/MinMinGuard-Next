package tw.fatminmin.xposed.minminguard.next.blocker.returntypes;

import java.lang.reflect.Member;
import java.lang.reflect.Method;

public final class HookReturnValue {
    private HookReturnValue() {}
    public static Object returnDefaultOrResult(Member executable, Object explicitResult, boolean hasExplicitResult)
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
