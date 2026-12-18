package com.plovdev.pornviewer.pvvfsupport;

import com.plovdev.pornviewer.pvvfsupport.videomodel.VideoChunk;

public class PVVFUtils {
    private PVVFUtils() {
        throw new UnsupportedOperationException();
    }

    public static long calculateTotalEncVideoSize(long plainSize) {
        long totalPlainChunks = Math.ceilDiv(plainSize, VideoChunk.PLAIN_CHUNK_SIZE);
        return VideoChunk.TOTAL_CHUNK_SIZE * totalPlainChunks;
    }
}