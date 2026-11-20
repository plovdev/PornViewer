package com.plovdev.pornviewer.services.files;

import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public record PVFileManager() {
    private static final Logger log = LoggerFactory.getLogger(PVFileManager.class);

    private static final Path PV_BASE_PATH = Path.of(System.getProperty("pv.home", "." + File.separator + "PornViewer 2"));
    private static final Path PV_PLUGINS_PATH = PV_BASE_PATH.resolve("plugins");
    private static final Path PV_DOWNLOADS = PV_BASE_PATH.resolve("downloads");
    private static final Path PV_SYSTEM = PV_BASE_PATH.resolve("system");
    private static final Path PV_DB_PATH = PV_SYSTEM.resolve("f9dea68a12f99af0c613e4fdb59756d8f28dd78a608459a775fde1c576bfcfde");
    private static final Path PV_DBSHM_PATH = PV_SYSTEM.resolve("f9dea68a12f99af0c613e4fdb59756d8f28dd78a608459a775fde1c576bfcfde-shm");
    private static final Path PV_DBWAL_PATH = PV_SYSTEM.resolve("f9dea68a12f99af0c613e4fdb59756d8f28dd78a608459a775fde1c576bfcfde-wal");
    private static final Path PV_APP_SETTINGS_PATH = PV_SYSTEM.resolve("e36bf92c23e608f82121b933635ff437db1f7c20a86de01d3f89208ae68ea540");

    @NotNull
    public static Path getPVBasePath() {
        return PV_BASE_PATH;
    }

    public static @NonNull Path getPvPluginPath(String systemPluginId) {
        return PV_PLUGINS_PATH.resolve(systemPluginId + ".pvva");
    }

    public static @NonNull Path getPvPluginsPath() {
        return PV_PLUGINS_PATH;
    }

    @NotNull
    public static Path getPvDownloadsPath() {
        return PV_DOWNLOADS;
    }

    @NotNull
    public static Path getPvSystemPath() {
        return PV_SYSTEM;
    }

    @NotNull
    public static Path getPvDbPath() {
        return PV_DB_PATH;
    }

    @NotNull
    public static Path getPvDbShmPath() {
        return PV_DBSHM_PATH;
    }

    @NotNull
    public static Path getPvDbWalPath() {
        return PV_DBWAL_PATH;
    }

    @NotNull
    public static Path getPvAppSettingsPath() {
        return PV_APP_SETTINGS_PATH;
    }

    @NotNull
    public static String getPVJDBCURL() {
        return "jdbc:sqlite:" + getPvDbPath();
    }

    public static @NonNull String guessMimeType(Path filename, String defaultType) {
        try {
            return Files.probeContentType(filename);
        } catch (IOException e) {
            log.error("Error probe file type: ", e);
            return defaultType;
        }
    }
}