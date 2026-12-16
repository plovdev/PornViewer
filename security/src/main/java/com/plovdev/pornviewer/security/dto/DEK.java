package com.plovdev.pornviewer.security.dto;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

public record DEK(boolean encrypted, byte @Nullable [] salt, byte @Nullable [] nonce, byte @NonNull [] data) {
    private static final int FLAG_ENCRYPTED = 0;

    @Contract("null -> fail")
    public static @NonNull DEK parse(byte[] raw) {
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
}