package com.plovdev.pornviewer.security;

import com.plovdev.pornviewer.security.dto.PVSecretKeySpec;
import com.plovdev.pornviewer.security.exceptions.PornViewerSecurityException;
import com.plovdev.pornviewer.services.NumberUtils;
import org.jspecify.annotations.NonNull;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.atomic.AtomicBoolean;

public class CryptoEngine implements AutoCloseable {
    private final AtomicBoolean isInited = new AtomicBoolean(false);

    private final int mode;
    private final PVSecretKeySpec keySpec;

    public CryptoEngine(int mode, byte[] password, byte[] salt) {
        try {
            this.mode = mode;
            keySpec = CryptoUtils.secretKeyFromRawPassword(password, salt);
            isInited.set(true);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public CryptoEngine(int mode, PVSecretKeySpec spec) {
        try {
            this.mode = mode;
            keySpec = spec;
            isInited.set(true);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public int getMode() {
        return mode;
    }

    public byte[] processChunk(long counter, byte[] baseNonce, byte[] block) {
        checkInited();
        try {
            IvParameterSpec parameterSpec = CryptoUtils.createParameterSpecFromBaseNonce(counter, baseNonce);
            Cipher cipher = Cipher.getInstance(CryptoUtils.CIPHER_ALGORITHM);
            cipher.init(mode, keySpec, parameterSpec);
            cipher.updateAAD(NumberUtils.longToBytes(counter));

            return cipher.doFinal(block);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public byte[] processData(byte[] data, byte[] nonce, byte[] id) {
        checkInited();
        try {
            return prepareCipher(mode, keySpec, nonce, id).doFinal(data);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public byte[] processData(byte[] data, int pos, int len, byte[] nonce, byte[] id) {
        checkInited();
        try {
            return prepareCipher(mode, keySpec, nonce, id).doFinal(data, pos, len);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public static byte[] decryptData(PVSecretKeySpec spec, byte[] nonce, String id, byte[] data) {
        return processData(Cipher.DECRYPT_MODE, spec, nonce, id, data);
    }

    public static byte[] encryptData(PVSecretKeySpec spec, byte[] nonce, String id, byte[] data) {
        return processData(Cipher.ENCRYPT_MODE, spec, nonce, id, data);
    }

    private static byte[] processData(int mode, PVSecretKeySpec spec, byte[] nonce, String id, byte[] data) {
        try {
            return prepareCipher(mode, spec, nonce, id.getBytes(StandardCharsets.US_ASCII)).doFinal(data);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    private static @NonNull Cipher prepareCipher(int mode, PVSecretKeySpec spec, byte[] nonce, byte[] id) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException {
        if (spec == null) {
            throw new IllegalArgumentException("PVSecretKeySpec is null, unable to process data");
        }

        IvParameterSpec parameterSpec = CryptoUtils.createParameterSpecFromNonce(nonce);
        Cipher cipher = Cipher.getInstance(CryptoUtils.CIPHER_ALGORITHM);
        cipher.init(mode, spec, parameterSpec);
        cipher.updateAAD(id);

        return cipher;
    }

    private void checkInited() {
        if (!isInited.get()) {
            throw new IllegalStateException("CryptoEngine is not opened");
        }
    }

    @Override
    public void close() {
        if (isInited.compareAndSet(true, false)) {
            keySpec.destroy();
        }
    }
}