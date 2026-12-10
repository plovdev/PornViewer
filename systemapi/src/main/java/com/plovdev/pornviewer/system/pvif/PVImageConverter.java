package com.plovdev.pornviewer.system.pvif;

import com.plovdev.pornviewer.system.exceptions.NativeSystemException;
import com.plovdev.pornviewer.system.utils.NativeLibraryUnpacker;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.nio.file.Path;

import static com.plovdev.pornviewer.system.utils.NativeUtils.*;
import static java.lang.foreign.ValueLayout.*;

public final class PVImageConverter {
    private static final Path PVIF_LIB = NativeLibraryUnpacker.unpackLib("pvif");
    private static final SymbolLookup PVIF_LOOKUP = SymbolLookup.libraryLookup(PVIF_LIB, ARENA);

    private static final MethodHandle DECODE_IMAGE = findFunction("pv_decode_image", PVIF_LOOKUP, FunctionDescriptor.of(ADDRESS, ADDRESS, JAVA_LONG, JAVA_INT, JAVA_INT, ADDRESS, ADDRESS, ADDRESS));
    private static final MethodHandle LAST_ERROR = findFunction("pv_get_last_error", PVIF_LOOKUP, FunctionDescriptor.of(ADDRESS));
    private static final MethodHandle FREE_BUFFER = findFunction("pv_free_buffer", PVIF_LOOKUP, FunctionDescriptor.ofVoid(ADDRESS));

    private PVImageConverter() {
        throw new UnsupportedOperationException();
    }

    @Contract("_, _, _ -> new")
    public static @NonNull PVImage ofBytes(byte[] bytes, int w, int h) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("Source bytes is empty");
        }

        try (Arena arena = Arena.ofConfined()) {
            long rawSize = bytes.length;

            MemorySegment outW = arena.allocate(JAVA_INT);
            MemorySegment outH = arena.allocate(JAVA_INT);
            MemorySegment outSizePtr = arena.allocate(JAVA_LONG);

            MemorySegment outBuffer = (MemorySegment) DECODE_IMAGE.invokeExact(arena.allocateFrom(JAVA_BYTE, bytes), rawSize, w, h, outW, outH, outSizePtr);
            if (outBuffer.equals(MemorySegment.NULL)) {
                MemorySegment lastErrorPtr = (MemorySegment) LAST_ERROR.invokeExact();
                String msg = lastErrorPtr.reinterpret(strlen(lastErrorPtr) + 1).getString(0);
                throw new NativeSystemException(msg);
            }

            w = outW.get(JAVA_INT, 0L);
            h = outH.get(JAVA_INT, 0L);
            long outSize = outSizePtr.get(JAVA_LONG, 0L);

            outBuffer = outBuffer.reinterpret(outSize, arena, PVImageConverter::freeBuffer);
            return new PVImage(outBuffer.toArray(JAVA_BYTE), w, h);
        } catch (Throwable e) {
            throw new NativeSystemException("Unable to decode image", e);
        }
    }

    private static void freeBuffer(MemorySegment segment) {
        try {
            FREE_BUFFER.invokeExact(segment);
        } catch (Throwable e) {
            throw new NativeSystemException("Unable to free image buffer", e);
        }
    }
}