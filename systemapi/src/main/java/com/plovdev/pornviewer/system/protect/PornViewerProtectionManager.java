package com.plovdev.pornviewer.system.protect;

import java.util.concurrent.atomic.AtomicBoolean;

public final class PornViewerProtectionManager {
    private PornViewerProtectionManager() {
        throw new UnsupportedOperationException();
    }

    private static final AtomicBoolean IS_PROTECTION_SETUPED = new AtomicBoolean(false);

    public static void setupProtection() {
        if (IS_PROTECTION_SETUPED.compareAndSet(false, true)) {
            String osName = System.getProperty("os.name").strip().toLowerCase();
            if (osName.contains("mac") || osName.equals("darwin")) {
                MacOSProtector.enableProtection();
            } else if (osName.contains("win")) {
                WindowsProtector.enableProtection();
            }
        }
    }
}