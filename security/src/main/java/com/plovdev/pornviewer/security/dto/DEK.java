package com.plovdev.pornviewer.security.dto;

import com.plovdev.pornviewer.security.CryptoEngine;
import com.plovdev.pornviewer.security.CryptoUtils;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

public record DEK(boolean encrypted, byte @Nullable [] salt, byte @Nullable [] nonce,
                  byte @NonNull [] data) implements AutoCloseable {
    private static final int FLAG_ENCRYPTED = 0;
    private static final int FLAG_UNENCRYPTED = 1;

    public static @NonNull DEK generate(boolean encrypted, String moduleId, SecretKeySpec keySpec) {
        byte[] salt = null;
        byte[] nonce = null;
        byte[] data;

        if (encrypted) {
            if (keySpec == null) {
                throw new IllegalArgumentException("SecretKeySpec is null");
            }

            salt = new byte[16];
            nonce = new byte[12];

            CryptoUtils.fillRandomBytes(salt);
            CryptoUtils.fillRandomBytes(nonce);

            byte[] raw = new byte[32];
            try {
                CryptoUtils.fillRandomBytes(raw);
                data = CryptoEngine.encryptData(keySpec, nonce, moduleId.getBytes(StandardCharsets.US_ASCII), raw);
            } finally {
                Arrays.fill(raw, (byte) 0);
            }
        } else {
            data = new byte[32];
            CryptoUtils.fillRandomBytes(data);
        }

        return new DEK(encrypted, salt, nonce, Arrays.copyOf(data, data.length));
    }

    @Contract("null -> fail")
    public static @NonNull DEK deserialize(byte[] raw) {
        if (raw == null || raw.length < 33) { // 1 byte type + 16 bytes salt(maybe 0) + 12 bytes nonce(may be 0), 32 bytes key(min)
            throw new IllegalArgumentException("Raw DEK is empty");
        }

        try {
            boolean encrypted = (raw[0] == FLAG_ENCRYPTED);
            byte[] salt = null;
            byte[] nonce = null;
            byte[] data;

            if (encrypted) {
                salt = new byte[16];
                nonce = new byte[12];
                data = new byte[48];

                System.arraycopy(raw, 1, salt, 0, 16);
                System.arraycopy(raw, 17, nonce, 0, 12);
                System.arraycopy(raw, 29, data, 0, 48);
            } else {
                data = new byte[32];
                System.arraycopy(raw, 1, data, 0, 32);
            }

            return new DEK(encrypted, salt, nonce, data);
        } finally {
            Arrays.fill(raw, (byte) 0);
        }
    }

    public static byte @NonNull [] serialize(DEK dek) {
        if (dek == null) {
            throw new IllegalArgumentException("DEK is empty");
        }

        try (dek) {
            int size = dek.encrypted() ? 77 : 33;
            byte[] serialized = new byte[size];
            serialized[0] = (byte) (dek.encrypted() ? FLAG_ENCRYPTED : FLAG_UNENCRYPTED);

            if (dek.encrypted()) {
                System.arraycopy(Objects.requireNonNull(dek.salt()), 0, serialized, 1, 16);
                System.arraycopy(Objects.requireNonNull(dek.nonce()), 0, serialized, 17, 12);
                System.arraycopy(dek.data(), 0, serialized, 29, 48);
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
        if (salt != null) {
            Arrays.fill(salt, (byte) 0);
        }
        if (nonce != null) {
            Arrays.fill(nonce, (byte) 0);
        }

        Arrays.fill(data, (byte) 0);
    }
}