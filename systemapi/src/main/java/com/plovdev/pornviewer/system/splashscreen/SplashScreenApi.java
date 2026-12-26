package com.plovdev.pornviewer.system.splashscreen;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static com.plovdev.pornviewer.system.utils.NativeUtils.*;
import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

public final class SplashScreenApi {
    private static final Logger log = LoggerFactory.getLogger(SplashScreenApi.class);

    private static final SymbolLookup SPLASH_LOOKUP = SymbolLookup.libraryLookup(Path.of(ProcessHandle.current().info().command().orElseThrow()), ARENA);
    private static final MethodHandle UPDATE_SPLASH = findFunction("updateSplash", SPLASH_LOOKUP, FunctionDescriptor.ofVoid(ADDRESS));
    private static final MethodHandle CLOSE_SPLASH = findFunction("closeSplash", SPLASH_LOOKUP, FunctionDescriptor.ofVoid());

    private static final StructLayout SPLASH_STATUS = MemoryLayout.structLayout(
            JAVA_INT.withName("value"), JAVA_INT.withName("msgSize"), ADDRESS.withName("message")
    );
    private static final VarHandle VALUE = createVarHandle(SPLASH_STATUS, "value");
    private static final VarHandle MSG_SIZE = createVarHandle(SPLASH_STATUS, "msgSize");
    private static final VarHandle MESSAGE = createVarHandle(SPLASH_STATUS, "message");

    private static final Arena SPLASH_ARENA = Arena.ofAuto();

    private SplashScreenApi() {
        throw new UnsupportedOperationException();
    }

    public static void unpdateSplash(SplashStatus status) {
        try {
            MemorySegment splashStatusPtr = SPLASH_ARENA.allocate(SPLASH_STATUS.byteSize());
            VALUE.set(splashStatusPtr, 0L, status.value());
            MSG_SIZE.set(splashStatusPtr, 0L, status.message().getBytes(StandardCharsets.UTF_8).length);
            MESSAGE.set(splashStatusPtr, 0L, SPLASH_ARENA.allocateFrom(status.message()));

            UPDATE_SPLASH.invokeExact(splashStatusPtr);
        } catch (Throwable t) {
            log.error("Unable to update splash: ", t);
        }
    }

    public static void closeSplash() {
        try {
            CLOSE_SPLASH.invokeExact();
        } catch (Throwable t) {
            log.error("Unable to close splash: ", t);
        }
    }
}