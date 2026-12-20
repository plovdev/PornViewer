package com.plovdev.pornviewer.security;

import com.plovdev.pornviewer.security.keys.utils.KeysUtils;

/**
 * Класс для проверки и верификации пин кода, не требует инициализации.
 */
public final class AppPinVerificator {
    private AppPinVerificator() {
        throw new UnsupportedOperationException();
    }

    public static boolean isAppPinInstalled() {
        return KeysUtils.isAppPinInstalled();
    }

    public static boolean verifyAppPin(byte[] appPin) {
        return KeysUtils.verifyAppPin(appPin);
    }
}