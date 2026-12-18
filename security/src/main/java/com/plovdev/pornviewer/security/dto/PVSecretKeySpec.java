package com.plovdev.pornviewer.security.dto;

import com.plovdev.pornviewer.security.CryptoUtils;

import javax.crypto.SecretKey;
import javax.security.auth.Destroyable;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

public class PVSecretKeySpec implements KeySpec, SecretKey, Destroyable {
    private final AtomicBoolean DESTROYED = new AtomicBoolean(false);

    /**
     * The secret key.
     */
    private final byte[] key;

    public PVSecretKeySpec(byte[] key) {
        if (key == null || key.length == 0) {
            throw new IllegalArgumentException("Secret Key is empty");
        }

        this.key = key.clone();
    }

    /**
     * Returns the name of the algorithm associated with this secret key.
     *
     * @return the secret key algorithm.
     */
    @Override
    public String getAlgorithm() {
        return CryptoUtils.CIPHER_ALGORITHM;
    }

    /**
     * Returns the name of the encoding format for this secret key.
     *
     * @return the string "RAW".
     */
    @Override
    public String getFormat() {
        return "RAW";
    }

    /**
     * Returns the key material of this secret key.
     *
     * @return the key material. Returns a new array
     * each time this method is called.
     */
    @Override
    public byte[] getEncoded() {
        return this.key.clone();
    }

    @Override
    public boolean isDestroyed() {
        return DESTROYED.get();
    }

    @Override
    public void destroy() {
        if (!isDestroyed()) {
            Arrays.fill(key, (byte) 0);
            DESTROYED.set(true);
        }
    }
}