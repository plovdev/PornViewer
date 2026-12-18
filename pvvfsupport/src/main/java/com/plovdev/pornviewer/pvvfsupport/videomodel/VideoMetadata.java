package com.plovdev.pornviewer.pvvfsupport.videomodel;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

import static com.plovdev.pornviewer.security.CryptoUtils.SALT_LENGTH;

/**
 * Метаданные видеофайла PVVF.
 * Содержит зашифрованный JSON и Preview с их индивидуальными тегами Poly1305.
 */
public record VideoMetadata(int metadataSize, int encryptedJsonSize, int encryptedPreviewSize, byte[] jsonNonce,
                            byte[] previewNonce, byte[] salt, byte[] encryptedJson, byte[] encryptedPreview) {

    public static final int NONCE_LENGTH = 12;
    public static final int TAG_SIZE = 16;
    public static final String JSON_INDIFICATOR = "JSON";
    public static final String PREVIEW_INDIFICATOR = "PRVW";

    public VideoMetadata {
        Objects.requireNonNull(jsonNonce);
        Objects.requireNonNull(previewNonce);
        Objects.requireNonNull(salt);
        Objects.requireNonNull(encryptedJson);
        Objects.requireNonNull(encryptedPreview);

        if (jsonNonce.length != NONCE_LENGTH) {
            throw new IllegalArgumentException("Json nonce must be 12 bytes");
        }
        if (previewNonce.length != NONCE_LENGTH) {
            throw new IllegalArgumentException("Preview nonce must be 8 bytes");
        }

        if (salt.length != SALT_LENGTH) {
            throw new IllegalArgumentException("Metadata salt must be 16 bytes");
        }
    }

    /**
     * Создает VideoMetadata из минимального набора данных.
     *
     * @param encryptedJson    зашифрованная json строка с тегом, полученная из CryptoEngine.
     * @param encryptedPreview зашифрованное preview с тегом, полученное из CryptoEngine.
     * @return VideoMetadata class
     */
    public static @NonNull VideoMetadata ofOnlyRequired(byte[] jsonNonce, byte[] previewNonce, byte[] salt, byte @NonNull [] encryptedJson, byte @NonNull [] encryptedPreview) {
        int jsonSize = encryptedJson.length;
        int previewSize = encryptedPreview.length;
        int metadataSize = 20 + encryptedJson.length + encryptedPreview.length; // 20b metadata technical fields + content sizes

        return new VideoMetadata(metadataSize, jsonSize, previewSize, jsonNonce, previewNonce, salt, encryptedJson, encryptedPreview);
    }

    @Contract(pure = true)
    public static byte @NonNull [] jsonId() {
        return JSON_INDIFICATOR.getBytes(StandardCharsets.US_ASCII);
    }

    @Contract(pure = true)
    public static byte @NonNull [] previewId() {
        return PREVIEW_INDIFICATOR.getBytes(StandardCharsets.US_ASCII);
    }

    @Override
    public @NonNull String toString() {
        return "VideoMetadata{" +
                "metadataSize=" + metadataSize +
                ", encryptedJsonSize=" + encryptedJsonSize +
                ", encryptedPreviewSize=" + encryptedPreviewSize +
                ", jsonNonce=" + Arrays.toString(jsonNonce) +
                ", previewNonce=" + Arrays.toString(previewNonce) +
                ", salt=" + Arrays.toString(salt) +
                ", encryptedJson=" + Arrays.toString(encryptedJson) +
                ", encryptedPreview=" + Arrays.toString(encryptedPreview) +
                '}';
    }
}