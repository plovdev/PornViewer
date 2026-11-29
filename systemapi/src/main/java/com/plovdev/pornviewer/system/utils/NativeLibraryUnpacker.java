package com.plovdev.pornviewer.system.utils;

import com.plovdev.pornviewer.system.exceptions.LibraryUnpackingException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public final class NativeLibraryUnpacker {
    private static final Logger log = LoggerFactory.getLogger(NativeLibraryUnpacker.class);

    private NativeLibraryUnpacker() {
        throw new UnsupportedOperationException();
    }

    public static @NonNull Path unpackLib(String baseName) {
        try {
            String libName = System.mapLibraryName(baseName);
            log.debug("Unpacking native lib: {}", libName);

            Path tempLibPath = createTempLib(libName);
            configurateLib(tempLibPath);
            extractLib(tempLibPath, libName);

            return tempLibPath;
        } catch (IOException e) {
            throw new LibraryUnpackingException("Unable to unpack native library: " + baseName);
        }
    }

    private static Path createTempLib(String name) throws IOException {
        String unpackPath = System.getProperty("java.io.tmpdir") + File.separator;
        return Files.createTempFile(Path.of(unpackPath), null, name);
    }

    private static void configurateLib(@NonNull Path path) {
        File file = path.toFile();
        file.deleteOnExit();
        log.trace("Can executable: {}", file.setExecutable(true, true));
    }

    private static void extractLib(Path tempLibPath, String libName) {
        try (InputStream libStream = Objects.requireNonNull(NativeLibraryUnpacker.class.getResourceAsStream("/native-libs/" + libName))) {
            Files.copy(libStream, tempLibPath, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Native lib unpacked to {}", tempLibPath);
        } catch (Exception e) {
            throw new RuntimeException("Cann't unpack native library: ", e);
        }
    }
}