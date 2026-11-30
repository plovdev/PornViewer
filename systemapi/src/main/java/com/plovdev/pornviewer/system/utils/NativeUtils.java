package com.plovdev.pornviewer.system.utils;

import com.plovdev.pornviewer.system.exceptions.NativeInitializingException;
import org.jspecify.annotations.NonNull;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

public final class NativeUtils {
    public static final Linker LINKER = Linker.nativeLinker();
    public static final SymbolLookup DEFAULT_LOOKUP = LINKER.defaultLookup();
    public static final Arena ARENA = Arena.ofShared();

    private NativeUtils() {
        throw new UnsupportedOperationException();
    }

    public static VarHandle createVarHandle(@NonNull StructLayout layout, String name) {
        return layout.varHandle(MemoryLayout.PathElement.groupElement(name));
    }

    public static @NonNull MethodHandle findFunction(String name, @NonNull SymbolLookup lookup, FunctionDescriptor fd) {
        return lookup.find(name).map(s -> LINKER.downcallHandle(s, fd)).orElseThrow();
    }

    public static @NonNull MethodHandle findFunction(String name, FunctionDescriptor fd) {
        return findFunction(name, DEFAULT_LOOKUP, fd);
    }

    public static @NonNull MethodHandle findJavaFunction(MethodHandles.Lookup lookup, String name, Class<?> cls, MethodType type) {
        try {
            return lookup.findStatic(cls, name, type);
        } catch (Exception e) {
            throw new NativeInitializingException("No found function", e);
        }
    }
}