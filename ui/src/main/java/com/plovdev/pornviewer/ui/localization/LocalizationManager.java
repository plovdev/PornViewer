package com.plovdev.pornviewer.ui.localization;

import com.plovdev.pornviewer.core.events.GlobalEventManager;

public class LocalizationManager {
    private static final LocalizedTextProvider TEXT_PROVIDER;

    static {
        TEXT_PROVIDER = new BundleTextProvider();
        GlobalEventManager.registerListener(TEXT_PROVIDER);
    }

    public static String getText(String key) {
        return TEXT_PROVIDER.getText(key);
    }
}