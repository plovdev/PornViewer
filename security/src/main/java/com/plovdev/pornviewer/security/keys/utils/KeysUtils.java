package com.plovdev.pornviewer.security.keys.utils;

import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.security.CryptoUtils;
import com.plovdev.pornviewer.security.dto.DEK;
import com.plovdev.pornviewer.security.dto.PVSecretKeySpec;
import com.plovdev.pornviewer.security.exceptions.PornViewerSecurityException;
import org.jspecify.annotations.NonNull;
import org.plovdev.keyer.Keychain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static com.plovdev.pornviewer.security.CryptoEngine.decryptData;
import static com.plovdev.pornviewer.security.CryptoEngine.encryptData;

public final class KeysUtils {
    public static final Keychain KEYCHAIN = Keychain.getKeychain("com.plovdev.pornviewer.PornViewer");

    public static final String REGISTERED_MODULES_PATH = "/registered-modules.list";
    public static final String INTERNAL_DEK_ID = "pornviewer-internal";
    public static final String INTERNAL_DEK = "dek." + INTERNAL_DEK_ID;
    public static final String DEK_COMMON_SALT = "dek.common-salt";
    public static final String MODULE_KEY_PREFIX = "dek.";
    private static final Logger log = LoggerFactory.getLogger(KeysUtils.class);

    public static byte @NonNull [] getCommonDEKSalt() {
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

    public static boolean isAppPinInstalled() {
        try (DEK dek = DEK.deserialize(internalDek(null))) {
            return dek.encrypted();
        } catch (NullPointerException e) {
            return false;
        }
    }

    public static synchronized boolean verifyAppPin(byte[] pin) {
        try (DEK dek = DEK.deserialize(internalDek(pin))) {
            if (!dek.encrypted()) {
                return true;
            } else {
                if (pin == null || pin.length == 0) {
                    throw new PornViewerSecurityException(new NullPointerException("Received app is null"));
                }

                try {
                    PVSecretKeySpec spec = CryptoUtils.secretKeyFromPin(pin, getCommonDEKSalt());
                    try {
                        decryptData(spec, dek.nonce(), INTERNAL_DEK_ID, dek.data());
                        return true;
                    } finally {
                        spec.destroy();
                    }
                } catch (NullPointerException npe) {
                    KEYCHAIN.deleteService();
                    log.warn("Internal DEK not found, maybe app has been damaged. Dropping service. The application will create new keys");
                    throw npe;
                } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
                    throw new PornViewerSecurityException("Unable to create Secret Key to decrypt intenal DEK");
                } catch (Exception e) {
                    log.error("Pin verification error: ", e);
                    return false;
                }
            }
        }
    }

    private static byte @NonNull [] internalDek(byte[] pin) {
        byte[] internalDek = KEYCHAIN.getRawPassword(INTERNAL_DEK);
        if (internalDek == null || internalDek.length < 33) {
            if (pin != null) {
                Arrays.fill(pin, (byte) 0);
            }
            throw new NullPointerException("Internal DEK is empty"); // In first start, application start without pin, and init internal dek
        }

        return internalDek;
    }

    public static void updateAppPin(Set<String> colelctedKeys, PVSecretKeySpec oldPinSpec, PVSecretKeySpec newPinSpec) {
        if (colelctedKeys == null || colelctedKeys.isEmpty()) {
            throw new NullPointerException("Registered keys is empty");
        }

        CountDownLatch updaterLatch = new CountDownLatch(colelctedKeys.size());
        for (String keyId : colelctedKeys) {
            Globals.executeVirtual(() -> {
                try {
                    updateDEK(keyId, oldPinSpec, newPinSpec);
                } finally {
                    updaterLatch.countDown();
                }
            });
        }

        try {
            boolean isUpdated = updaterLatch.await(10, TimeUnit.SECONDS);
            if (!isUpdated) {
                throw new InterruptedException("DEKs not updated. Timeout.");
            } else {
                log.info("All DEKs were updated");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private static void updateDEK(String name, PVSecretKeySpec oldPin, PVSecretKeySpec newPin) {
        String alias = MODULE_KEY_PREFIX + name;
        try (DEK dek = DEK.deserialize(KEYCHAIN.getRawPassword(alias))) {
            if (!dek.encrypted() && newPin == null) {
                return;
            }

            log.info("Updating DEK {}", name);
            byte[] dekData = dek.data();
            try {
                if (dek.encrypted() && newPin == null) {
                    byte[] rawDek = decryptData(oldPin, dek.nonce(), name, dekData);
                    KEYCHAIN.setPassword(alias, DEK.wrapRaw(rawDek));
                    return;
                }

                if (dek.encrypted()) {
                    byte[] rawDek = decryptData(oldPin, dek.nonce(), name, dekData);
                    try {
                        saveEncrypted(newPin, name, alias, rawDek);
                    } finally {
                        Arrays.fill(rawDek, (byte) 0);
                    }
                } else {
                    saveEncrypted(newPin, name, alias, dekData);
                }
            } catch (Exception e) {
                log.error("Error to update pin for DEK {}", name);
            } finally {
                Arrays.fill(dekData, (byte) 0);
            }
        }
    }

    private static void saveEncrypted(PVSecretKeySpec spec, String name, String alias, byte[] rawDek) {
        byte[] nonce = new byte[12];
        CryptoUtils.fillRandomBytes(nonce);

        try {
            byte[] encDek = encryptData(spec, nonce, name, rawDek);
            KEYCHAIN.setPassword(alias, DEK.serialize(new DEK(true, nonce, encDek)));
        } catch (Exception e) {
            log.error("Unable to save encrypted DEK {}: ", name, e);
            throw new PornViewerSecurityException(e);
        }
    }
}