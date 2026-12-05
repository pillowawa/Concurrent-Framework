package io.github.pillowawa.concurrent;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.InaccessibleObjectException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * As the Name of this class means, this utility provides operations about CAS (Compare-And-Swap).
 * @author pillow_awa
 */
public final class CASUtility {
    private CASUtility() {}

    private static final ClassValue<ConcurrentHashMap<String, VarHandle>> cache = new ClassValue<>() {
        @Override
        protected ConcurrentHashMap<String, VarHandle> computeValue(Class<?> type) {
            return new ConcurrentHashMap<>();
        }
    };

    private static VarHandle get(Class<?> ref, Class<?> arg, String s, boolean isStatic) {
        ConcurrentHashMap<String, VarHandle> cacheMap = cache.get(ref);
        return cacheMap.computeIfAbsent(isStatic ? "Static$" + s : "NonStatic$" + s, k -> {
            try {
                MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(ref, MethodHandles.lookup());
                return isStatic ? lookup.findStaticVarHandle(ref, s, arg) : lookup.findVarHandle(ref, s, arg);
            } catch (NoSuchFieldException e) {
                throw new RuntimeException("Field " + s + " doesn't exist in " + ref, e);
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Cannot get the access of " + ref, e);
            } catch (InaccessibleObjectException e) {
                throw new RuntimeException("Class " + ref + " is protected by JPMS", e);
            }
        });
    }

    /**
     * A Method that provides reliable CAS operations, can only modify nonstatic fields.
     * @param instance a nonnull instance which will be modified
     * @param reference the class of the instances
     * @param argClass the class of arguments
     * @param fieldName the field which needs to be modified
     * @param expected the value you expected
     * @param newValue the new value of the field
     * @return a boolean value which symbolizes success or failure
     * @param <T> The Type of Instances
     * @param <A> The Type of Arguments
     */
    public static <T, A> boolean casEdit(T instance, Class<T> reference, Class<A> argClass, String fieldName, A expected, A newValue) {
        Objects.requireNonNull(instance, "Instance");
        Objects.requireNonNull(argClass, "ArgClass");
        Objects.requireNonNull(reference, "Class Reference");
        Objects.requireNonNull(fieldName, "Field");
        VarHandle handle = get(reference, argClass, fieldName, false);
        return handle.compareAndSet(instance, expected, newValue);
    }

    /**
     * A Method that provides reliable CAS operations, can only modify static fields.
     * @param reference the class of the instances
     * @param argClass the class of arguments
     * @param fieldName the field which needs to be modified
     * @param expected the value you expected
     * @param newValue the new value of the field
     * @return a boolean value which symbolizes success or failure
     * @param <T> The Type of Instances
     * @param <A> The Type of Arguments
     */
    public static <T, A> boolean casEdit(Class<T> reference, Class<A> argClass, String fieldName, A expected, A newValue) {
        Objects.requireNonNull(argClass, "ArgClass");
        Objects.requireNonNull(reference, "Class Reference");
        Objects.requireNonNull(fieldName, "Field");
        VarHandle handle = get(reference, argClass, fieldName, true);
        return handle.compareAndSet(null, expected, newValue);
    }
}
