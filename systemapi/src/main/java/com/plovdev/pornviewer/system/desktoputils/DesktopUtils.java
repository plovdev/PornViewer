package com.plovdev.pornviewer.system.desktoputils;

import com.plovdev.pornviewer.system.exceptions.NativeResultException;
import com.plovdev.pornviewer.system.exceptions.NativeSystemException;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.invoke.MethodHandle;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static com.plovdev.pornviewer.system.utils.NativeUtils.findFunction;
import static java.lang.foreign.ValueLayout.*;

public final class DesktopUtils {
    private static final MethodHandle OPEN_URI = findFunction("openURI", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_LONG));

    private DesktopUtils() {
        throw new UnsupportedOperationException();
    }

    public static void openURI(URI uri) {
        Objects.requireNonNull(uri);
        int result;
        try (Arena arena = Arena.ofConfined()) {
            byte[] uriBytes = uri.toString().getBytes(StandardCharsets.UTF_8);
            result = (int) OPEN_URI.invokeExact(arena.allocateFrom(JAVA_BYTE, uriBytes), (long) uriBytes.length);
        } catch (Throwable t) {
            throw new NativeSystemException("Unable to invoke openURI", t);
        }

        if (result == 0) return;
        if (result == -1) {
            throw new IllegalArgumentException("Illegal native arguments in openURI");
        } else {
            throw new NativeResultException("Bad native result in openURI", result);
        }
    }
}