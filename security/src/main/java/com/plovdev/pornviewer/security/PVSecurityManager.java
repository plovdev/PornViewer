package com.plovdev.pornviewer.security;

import com.plovdev.pornviewer.core.utils.StackWalkerHelper;
import com.plovdev.pornviewer.security.keys.KeysManager;
import com.plovdev.pornviewer.security.keys.KeysManagerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

public class PVSecurityManager {
    private static final Logger log = LoggerFactory.getLogger(PVSecurityManager.class);
    private static final KeysManager KEYS_MANAGER = new KeysManagerImpl();
    private static final AtomicBoolean isInited = new AtomicBoolean(false);

    private PVSecurityManager() {
        throw new UnsupportedOperationException();
    }

    public synchronized static void init(byte[] pin) {
        if (!isInited.get()) {
            KEYS_MANAGER.initKeysManager(pin);
            KEYS_MANAGER.initKeysIfNotExist();
            isInited.set(true);
        }
    }

    public static void updateAppPin(byte[] newPin) {
        checkInited();
        if (newPin != null && newPin.length == 0) {
            newPin = null; // prepare pin, if it is not null, but empty lenght
        }

        log.info("Updating app pin. New pin is empty? - {}", newPin == null);
        KEYS_MANAGER.updateAppPin(newPin);
    }

    public static byte[] getPassword() {
        checkInited();
        Class<?> caller = StackWalkerHelper.getCallerClass(PVSecurityManager.class.getPackageName());
        String moduleName = StackWalkerHelper.getNameOfCallerModule(caller);

        return KEYS_MANAGER.getKeyForModule(moduleName.toLowerCase());
    }

    private static void checkInited() {
        if (!isInited.get()) {
            throw new IllegalStateException("Security manager not initialized");
        }
    }
}