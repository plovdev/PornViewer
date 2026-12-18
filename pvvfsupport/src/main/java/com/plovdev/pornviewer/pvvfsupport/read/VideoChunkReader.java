package com.plovdev.pornviewer.pvvfsupport.read;

import com.plovdev.pornviewer.pvvfsupport.videomodel.VideoChunk;
import com.plovdev.pornviewer.security.CryptoEngine;
import com.plovdev.pornviewer.security.PVSecurityManager;

import javax.crypto.Cipher;
import java.io.File;

public class VideoChunkReader implements AutoCloseable {
    private final PVVFParser pvvfParser;
    private final CryptoEngine engine;
    private final byte[] baseNonce;

    public VideoChunkReader(File file, byte[] salt, byte[] baseNonce) {
        pvvfParser = new PVVFParser(file);
        this.baseNonce = baseNonce;
        engine = new CryptoEngine(Cipher.DECRYPT_MODE, PVSecurityManager.getPassword(), salt);
    }

    public byte[] readEncryptedChunk(long chunkIndex) {
        VideoChunk chunk = pvvfParser.parseVideoChunk(chunkIndex);
        return engine.processChunk(chunkIndex, chunk.prepareChunk(), baseNonce);
    }

    @Override
    public void close() {
        engine.close();
        pvvfParser.close();
    }
}