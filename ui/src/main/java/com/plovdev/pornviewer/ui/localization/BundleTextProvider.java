package com.plovdev.pornviewer.ui.localization;

import com.plovdev.pornviewer.settings.SettingsManager;
import com.plovdev.pornviewer.ui.events.SettingsChangedEvent;
import org.jspecify.annotations.NonNull;
import org.plovdev.eda.reflect.Subscribe;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;

public class BundleTextProvider implements LocalizedTextProvider {
    private static final String BUNDLE_KEY = "com.plovdev.pornviewer.languages.lang";

    private static final SettingsManager SETTINGS_MANAGER = SettingsManager.getInstance();
    private final AtomicReference<ResourceBundle> resourceBundle = new AtomicReference<>();

    public BundleTextProvider() {
        resourceBundle.set(ResourceBundle.getBundle(BUNDLE_KEY, SETTINGS_MANAGER.getAppSettings().getLocale()));
    }

    @Override
    public String getText(String key) {
        return resourceBundle.get().getString(key);
    }

    @Subscribe(channel = SettingsChangedEvent.CHANNEL)
    void setLanguage(@NonNull SettingsChangedEvent event) {
        if (event.getType() == SettingsChangedEvent.SettingsType.LANGUAGE) {
            resourceBundle.set(ResourceBundle.getBundle(BUNDLE_KEY, Locale.of(event.getValue())));
        }
    }
}