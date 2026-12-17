package com.plovdev.pornviewer.security;

import com.plovdev.pornviewer.security.exceptions.PornViewerSecurityException;
import com.plovdev.pornviewer.services.NumberUtils;
import org.jspecify.annotations.NonNull;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class CryptoEngine {
    private final int mode;
    private final SecretKeySpec keySpec;

    public CryptoEngine(int mode, byte[] password, byte[] salt) {
        try {
            this.mode = mode;
            keySpec = CryptoUtils.createSecretKeySpecFromPassword(password, salt);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public CryptoEngine(int mode, SecretKeySpec spec) {
        try {
            this.mode = mode;
            keySpec = spec;
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public int getMode() {
        return mode;
    }

    public byte[] processChunk(long counter, byte[] baseNonce, byte[] block) {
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
        try {
            return prepareCipher(mode, keySpec, nonce, id).doFinal(data);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public byte[] processData(byte[] data, int pos, int len, byte[] nonce, byte[] id) {
        try {
            return prepareCipher(mode, keySpec, nonce, id).doFinal(data, pos, len);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }

    public static byte[] decryptData(byte[] password, byte[] salt, byte[] nonce, byte[] id, byte[] data) {
        return processData(Cipher.DECRYPT_MODE, password, salt, nonce, id, data);
    }

    public static byte[] encryptData(byte[] password, byte[] salt, byte[] nonce, byte[] id, byte[] data) {
        return processData(Cipher.ENCRYPT_MODE, password, salt, nonce, id, data);
    }

    private static byte[] processData(int mode, byte[] password, byte[] salt, byte[] nonce, byte[] id, byte[] data) {
        try {
            SecretKeySpec spec = CryptoUtils.createSecretKeySpecFromPassword(password, salt);
            return prepareCipher(mode, spec, nonce, id).doFinal(data);
        } catch (Exception e) {
            throw new PornViewerSecurityException(e);
        }
    }


    private static @NonNull Cipher prepareCipher(int mode, SecretKeySpec spec, byte[] nonce, byte[] id) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException {
        IvParameterSpec parameterSpec = CryptoUtils.createParameterSpecFromNonce(nonce);
        Cipher cipher = Cipher.getInstance(CryptoUtils.CIPHER_ALGORITHM);
        cipher.init(mode, spec, parameterSpec);
        cipher.updateAAD(id);

        return cipher;
    }
}