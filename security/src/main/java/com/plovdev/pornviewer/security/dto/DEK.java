package com.plovdev.pornviewer.security.dto;

import com.plovdev.pornviewer.security.CryptoEngine;
import com.plovdev.pornviewer.security.CryptoUtils;
import com.plovdev.pornviewer.security.exceptions.PornViewerSecurityException;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Objects;

public record DEK(boolean encrypted, byte @Nullable [] nonce,
                  byte @NonNull [] data) implements AutoCloseable {
    private static final int FLAG_ENCRYPTED = 0;
    private static final int FLAG_UNENCRYPTED = 1;
    private static final Logger log = LoggerFactory.getLogger(DEK.class);

    public static @NonNull DEK generate(boolean encrypted, String moduleId, PVSecretKeySpec keySpec) {
        byte[] nonce = null;
        byte[] data;

        if (encrypted) {
            if (keySpec == null) {
                throw new IllegalArgumentException("SecretKeySpec is null");
            }

            nonce = new byte[12];
            CryptoUtils.fillRandomBytes(nonce);

            byte[] raw = new byte[32];
            try {
                CryptoUtils.fillRandomBytes(raw);
                data = CryptoEngine.encryptData(keySpec, nonce, moduleId, raw);
            } catch (Exception e) {
                throw new PornViewerSecurityException("Error encrypt generated DEK data", e);
            } finally {
                Arrays.fill(raw, (byte) 0);
            }
        } else {
            data = new byte[32];
            CryptoUtils.fillRandomBytes(data);
        }

        return new DEK(encrypted, nonce, Arrays.copyOf(data, data.length));
    }

    public static @NonNull DEK ofRaw(byte[] raw) {
        try {
            return new DEK(false, null, Arrays.copyOf(raw, raw.length));
        } finally {
            Arrays.fill(raw, (byte) 0);
        }
    }

    public static byte @NonNull [] wrapRaw(byte[] raw) {
        try {
            byte[] dek = new byte[33];
            dek[0] = FLAG_UNENCRYPTED;
            System.arraycopy(raw, 0, dek, 1, 32);

            return dek;
        } finally {
            Arrays.fill(raw, (byte) 0);
        }
    }

    @Contract("null -> fail")
    public static @NonNull DEK deserialize(byte[] raw) {
        if (raw == null || raw.length < 33) { // 1 byte type + + 12 bytes nonce(may be 0), 32 bytes key(min)
            throw new IllegalArgumentException("Raw DEK is empty");
        }

        try {
            boolean encrypted = (raw[0] == FLAG_ENCRYPTED);
            byte[] nonce = null;
            byte[] data;

            if (encrypted) {
                nonce = new byte[12];
                data = new byte[48];

                System.arraycopy(raw, 1, nonce, 0, 12);
                System.arraycopy(raw, 13, data, 0, 48);
            } else {
                data = new byte[32];
                System.arraycopy(raw, 1, data, 0, 32);
            }

            return new DEK(encrypted, nonce, data);
        } finally {
            Arrays.fill(raw, (byte) 0);
        }
    }

    public static byte @NonNull [] serialize(DEK dek) {
        if (dek == null) {
            throw new IllegalArgumentException("DEK is empty");
        }

        try (dek) {
            int size = dek.encrypted() ? 61 : 33;
            byte[] serialized = new byte[size];
            serialized[0] = (byte) (dek.encrypted() ? FLAG_ENCRYPTED : FLAG_UNENCRYPTED);

            if (dek.encrypted()) {
                System.arraycopy(Objects.requireNonNull(dek.nonce()), 0, serialized, 1, 12);
                System.arraycopy(dek.data(), 0, serialized, 13, 48);
            } else {
                System.arraycopy(dek.data(), 0, serialized, 1, 32);
            }

            return serialized;
        }
    }

    @Override
    public byte @NonNull [] data() {
        return Arrays.copyOf(data, data.length);
    }

    @Override
    public void close() {
        if (nonce != null) {
            Arrays.fill(nonce, (byte) 0);
        }

        Arrays.fill(data, (byte) 0);
    }
}