package com.plovdev.pornviewer.security.keys;

import com.plovdev.pornviewer.core.exceptions.PornViewerException;
import com.plovdev.pornviewer.security.CryptoEngine;
import com.plovdev.pornviewer.security.CryptoUtils;
import com.plovdev.pornviewer.security.dto.DEK;
import com.plovdev.pornviewer.security.dto.PVSecretKeySpec;
import com.plovdev.pornviewer.security.exceptions.PornViewerSecurityException;
import com.plovdev.pornviewer.security.keys.utils.KeysUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.plovdev.pornviewer.security.keys.utils.KeysUtils.*;

/**
 * Реализация KeysManager. Обязательно требует инициализации для показа состояния приложения.
 */
public class KeysManagerImpl implements KeysManager {
    private static final Logger log = LoggerFactory.getLogger(KeysManagerImpl.class);

    private final AtomicBoolean isInited = new AtomicBoolean(false);
    private Set<String> registeredModules;
    private final AtomicReference<PVSecretKeySpec> BASE_KEY_REF = new AtomicReference<>(null);

    @Override
    public void initKeysManager(byte[] pin) {
        if (!isInited.get()) {
            try {
                log.info("Collecting registered security modules...");
                try (InputStream stream = KeysManager.class.getResourceAsStream(REGISTERED_MODULES_PATH)) {
                    String[] modules = new String(Objects.requireNonNull(stream).readAllBytes(), StandardCharsets.UTF_8).split(",");
                    registeredModules = Arrays.stream(modules).map(moduleId -> moduleId.trim().toLowerCase()).collect(Collectors.toSet());
                    log.debug("Collected modules: {}", registeredModules);
                }
                if (pin != null) {
                    BASE_KEY_REF.set(CryptoUtils.secretKeyFromPin(pin, KeysUtils.getCommonDEKSalt()));
                }
                isInited.set(true);
            } catch (IOException e) {
                throw new PornViewerException("Can't collect registred security modules", e);
            } catch (Exception e) {
                throw new PornViewerException("Can't init keys manager", e);
            }
        }
    }

    /**
     * Инициализирует ключи для каждого модуля, если они не созданы.
     */
    @Override
    public void initKeysIfNotExist() {
        checkInit();
        log.debug("Start initialize keys");
        for (String moduleId : registeredModules) {
            log.debug("Process key for module: {}", moduleId);
            String moduleIdKey = MODULE_KEY_PREFIX + moduleId;
            byte[] exist = KEYCHAIN.getRawPassword(moduleIdKey);
            if (exist == null) {
                PVSecretKeySpec pinSpec = BASE_KEY_REF.get();
                boolean encrypted = pinSpec != null;
                KEYCHAIN.setPassword(moduleIdKey, DEK.serialize(DEK.generate(encrypted, moduleId, pinSpec)));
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
                PVSecretKeySpec pinSpec = BASE_KEY_REF.get();
                if (pinSpec == null) {
                    throw new PornViewerSecurityException("AppPin is empty, but DEK is encrypted!");
                }
                return CryptoEngine.decryptData(pinSpec, dek.nonce(), moduleId, dek.data());
            } else {
                return dek.data();
            }
        } catch (Exception e) {
            log.error("Unable to process key for module {}", moduleId);
            throw new PornViewerSecurityException(e);
        }
    }

    @Override
    public synchronized void updateAppPin(byte[] newPin) {
        checkInit();
        try {
            PVSecretKeySpec oldPinSpec = BASE_KEY_REF.get();
            PVSecretKeySpec pinSpec = newPin == null ? null : CryptoUtils.secretKeyFromPin(newPin, getCommonDEKSalt());
            KeysUtils.updateAppPin(registeredModules, oldPinSpec, pinSpec);
            if (oldPinSpec != null) {
                oldPinSpec.destroy();
            }
            BASE_KEY_REF.set(pinSpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalArgumentException("Invalid pin spec: ", e);
        }
    }

    private void checkInit() {
        if (!isInited.get()) {
            throw new IllegalStateException("Key manager not initialized");
        }
    }
}