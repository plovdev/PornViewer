package com.plovdev.pornviewer.system;

import com.plovdev.pornviewer.system.utils.NativeLibraryUnpacker;

import java.nio.file.Path;

public final class SystemApi {
    private static final String PORNVIEWER_LIB = "pornviewer";

    private SystemApi() {
        throw new UnsupportedOperationException();
    }

    public static void init() {
        Path pvPath = NativeLibraryUnpacker.unpackLib(PORNVIEWER_LIB);
        System.load(pvPath.toString());
    }
}