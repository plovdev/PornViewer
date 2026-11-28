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
            String libName = getLibName(baseName);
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
        return Files.createTempFile(Path.of(unpackPath), "audiosnd_", name);
    }

    private static void configurateLib(@NonNull Path path) {
        File file = path.toFile();
        file.deleteOnExit();
        log.debug("Can executable: {}", file.setExecutable(true, true));
    }

    private static void extractLib(Path tempLibPath, String libName) {
        try (InputStream libStream = Objects.requireNonNull(NativeLibraryUnpacker.class.getResourceAsStream("/native-libs/" + libName))) {
            Files.copy(libStream, tempLibPath, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Native lib unpacked to {}", tempLibPath);
        } catch (Exception e) {
            throw new RuntimeException("Cann't unpack native library: ", e);
        }
    }

    private static @NonNull String getLibName(String baseLib) {
        String osName = System.getProperty("os.name").trim().toLowerCase();
        log.debug("OS name: {}", osName);
        if (osName.contains("win")) {
            return baseLib + ".dll";
        } else if (osName.contains("mac")) {
            return "lib" + baseLib + ".dylib";
        } else {
            return baseLib + ".so";
        }
    }
}