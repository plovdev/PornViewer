package com.plovdev.pornviewer.system.launcher;

import java.nio.charset.StandardCharsets;

public final class LauncherApi {
    public record SplashStatus(int value, String message) {
        public int messageLength() {
            return message == null ? 0 : message.getBytes(StandardCharsets.UTF_8).length;
        }
    }

    public static native void updateSplash(SplashStatus status);

    public static native void closeSplash();

    public static native byte[] requestAppPin();
}