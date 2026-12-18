package com.plovdev.pornviewer.security.keys;

import com.plovdev.pornviewer.core.exceptions.PornViewerException;
import com.plovdev.pornviewer.security.CryptoEngine;
import com.plovdev.pornviewer.security.CryptoUtils;
import com.plovdev.pornviewer.security.dto.DEK;
import com.plovdev.pornviewer.security.exceptions.PornViewerSecurityException;
import org.jspecify.annotations.NonNull;
import org.plovdev.keyer.Keychain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Реализация KeysManager. Обязательно требует инициализации для показа состояния приложения.
 */
public class KeysManagerImpl implements KeysManager {
    private static final Logger log = LoggerFactory.getLogger(KeysManagerImpl.class);
    private static final Keychain KEYCHAIN = Keychain.getKeychain("com.plovdev.pornviewer.PornViewer");

    private static final String REGISTERED_MODULES_PATH = "/registered-modules.list";
    private static final String DEK_COMMON_SALT = "dek.common-salt";
    private static final String MODULE_KEY_PREFIX = "dek.";

    private final AtomicBoolean isInited = new AtomicBoolean(false);
    private List<String> registeredModules;
    private SecretKeySpec BASE_KEY;

    @Override
    public synchronized void initKeysManager(byte[] pin) {
        if (!isInited.get()) {
            try {
                log.info("Collecting registered security modules...");
                try (InputStream stream = KeysManager.class.getResourceAsStream(REGISTERED_MODULES_PATH)) {
                    String[] modules = new String(Objects.requireNonNull(stream).readAllBytes(), StandardCharsets.UTF_8).split(",");
                    registeredModules = Arrays.stream(modules).map(moduleId -> moduleId.trim().toLowerCase()).toList();
                    log.debug("Collected modules: {}", registeredModules);
                }
                if (pin != null) {
                    BASE_KEY = CryptoUtils.createSecretKeySpecFromPassword(pin, getCommonDEKSalt());
                }
                isInited.set(true);
            } catch (IOException e) {
                throw new PornViewerException("Can't collect registred security modules", e);
            } catch (Exception e) {
                throw new PornViewerException("Can't init keys manager", e);
            }
        }
    }

    private byte @NonNull [] getCommonDEKSalt() {
        byte[] existSalt = KEYCHAIN.getRawPassword(DEK_COMMON_SALT);
        if (existSalt == null) {
            byte[] salt = new byte[16];
            CryptoUtils.fillRandomBytes(salt);
            KEYCHAIN.setPassword(DEK_COMMON_SALT, salt);
            return salt;
        } else {
            if (existSalt.length != 16) {
                Arrays.fill(existSalt, (byte) 0);
                throw new PornViewerSecurityException(new IllegalArgumentException("Exist common DEK salt length != 16"));
            }
            return existSalt;
        }
    }

    /**
     * Инициализирует ключи для каждого модуля, если они не созданы.
     */
    @Override
    public synchronized void initKeysIfNotExist() {
        checkInit();
        log.debug("Start initialize keys");
        for (String moduleId : registeredModules) {
            log.debug("Process key for module: {}", moduleId);
            String moduleIdKey = MODULE_KEY_PREFIX + moduleId;
            byte[] exist = KEYCHAIN.getRawPassword(moduleIdKey);
            if (exist == null) {
                boolean encrypted = BASE_KEY != null;
                KEYCHAIN.setPassword(moduleIdKey, DEK.serialize(DEK.generate(encrypted, moduleId, BASE_KEY)));
            } else {
                Arrays.fill(exist, (byte) 0);
            }
        }
    }

    /**
     * Получает ключ для конкретного модуля.
     *
     * @param moduleId идентификатор модуля.
     * @return ключ конкретного модуля.
     */
    @Override
    public byte[] getKeyForModule(String moduleId) {
        checkInit();
        if (moduleId == null || moduleId.isBlank()) {
            throw new IllegalArgumentException("Module id is empty.");
        }
        moduleId = moduleId.trim().toLowerCase();

        if (!registeredModules.contains(moduleId)) {
            throw new PornViewerSecurityException("Access denied. List of registered modules don't contains specified module id");
        }
        String moduleIdKey = MODULE_KEY_PREFIX + moduleId;
        byte[] password = KEYCHAIN.getRawPassword(moduleIdKey);

        if (password == null) {
            throw new NoSuchElementException("Password for module " + moduleId + " not found in Keychain!");
        }

        try (DEK dek = DEK.deserialize(password)) {
            if (dek.encrypted()) {
                if (BASE_KEY == null) {
                    throw new PornViewerSecurityException("AppPin is empty, but DEK is encrypted!");
                }
                return CryptoEngine.decryptData(BASE_KEY, dek.nonce(), moduleId.getBytes(StandardCharsets.US_ASCII), dek.data());
            } else {
                return dek.data();
            }
        }
    }

    private void checkInit() {
        if (!isInited.get()) {
            throw new IllegalStateException("Key manager not initialized");
        }
    }
}