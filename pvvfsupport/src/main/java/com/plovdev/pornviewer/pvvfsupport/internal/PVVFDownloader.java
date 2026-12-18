package com.plovdev.pornviewer.pvvfsupport.internal;

import com.plovdev.pornviewer.core.models.porn.FullVideoInfo;
import com.plovdev.pornviewer.pvvfsupport.videomodel.VideoChunk;
import com.plovdev.pornviewer.pvvfsupport.videomodel.VideoHeader;
import com.plovdev.pornviewer.pvvfsupport.videomodel.VideoMetadata;
import com.plovdev.pornviewer.pvvfsupport.write.PVVFWriter;
import com.plovdev.pornviewer.security.CryptoEngine;
import com.plovdev.pornviewer.security.CryptoUtils;
import com.plovdev.pornviewer.security.PVSecurityManager;
import com.plovdev.pornviewer.services.json.VideoInfoSerializer;
import org.jspecify.annotations.NonNull;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;

import static com.plovdev.pornviewer.pvvfsupport.videomodel.VideoChunk.PLAIN_CHUNK_SIZE;

/**
 * Внутренний класс для скачивания видео.
 * Создан для союлюдения security-module для получения ключа.
 * Закрыт через JPMS и порядок вызовов методов долже быть строго таким:
 * writeHeader -> saveChunk(в цикле вызывающего) -> writeMetadata -> close
 */
public class PVVFDownloader implements AutoCloseable {
    private final FullVideoInfo info;
    private final long plainVideoSize;
    private final PVVFWriter writer;
    private byte[] baseNonce;
    private CryptoEngine chunksEngine;

    public PVVFDownloader(@NonNull FullVideoInfo info, long videoSize, Path output) {
        this.info = info;
        writer = new PVVFWriter(output);
        plainVideoSize = videoSize;
    }

    public void writeHeader(String mimeType) {
        long remainder = plainVideoSize % PLAIN_CHUNK_SIZE;
        int lastChunkPaddingSize = (remainder == 0) ? 0 : (int) (PLAIN_CHUNK_SIZE - remainder);
        VideoHeader header = VideoHeader.ofOnlyRequired(mimeType, lastChunkPaddingSize, plainVideoSize);
        writer.writeVideoHeader(header);
        this.baseNonce = header.baseNonce();
        chunksEngine = new CryptoEngine(Cipher.ENCRYPT_MODE, PVSecurityManager.getPassword(), baseNonce);
    }

    public void saveChunk(int read, byte[] chunkBuffer, long chunkIndex) {
        if (chunksEngine == null) {
            throw new IllegalStateException("writeHeader() must be called before saveChunk()");
        }

        byte[] plainChunk = chunkBuffer;
        if (read < PLAIN_CHUNK_SIZE) {
            plainChunk = new byte[PLAIN_CHUNK_SIZE];
            System.arraycopy(chunkBuffer, 0, plainChunk, 0, read);
        }
        byte[] encryptedWithTag = chunksEngine.processChunk(chunkIndex, baseNonce, plainChunk);
        writer.appendVideoChunk(VideoChunk.ofEncryptedWithTag(chunkIndex, encryptedWithTag));
    }

    public void writeMetadata(byte[] preview) {
        byte[] salt = new byte[CryptoUtils.SALT_LENGTH];
        CryptoUtils.fillRandomBytes(salt);

        try (CryptoEngine engine = new CryptoEngine(Cipher.ENCRYPT_MODE, PVSecurityManager.getPassword(), salt)) {
            byte[] jsonNonce = new byte[VideoMetadata.NONCE_LENGTH];
            CryptoUtils.fillRandomBytes(jsonNonce);
            byte[] previewNonce = new byte[VideoMetadata.NONCE_LENGTH];
            CryptoUtils.fillRandomBytes(previewNonce);

            String json = VideoInfoSerializer.serializeInfo(info);
            byte[] jsonId = VideoMetadata.jsonId();
            byte[] encryptedJson = engine.processData(json.getBytes(StandardCharsets.UTF_8), jsonNonce, jsonId);
            byte[] previewId = VideoMetadata.previewId();
            byte[] encryptedPreview = engine.processData(preview, previewNonce, previewId);

            VideoMetadata metadata = VideoMetadata.ofOnlyRequired(jsonNonce, previewNonce, salt, encryptedJson, encryptedPreview);
            writer.writeVideoMetadata(metadata);
        }
    }

    @Override
    public void close() {
        if (chunksEngine != null) {
            chunksEngine.close();
        }
        Arrays.fill(baseNonce, (byte) 0);
        writer.close();
    }
}