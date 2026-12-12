package com.plovdev.pornviewer.server.utils;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.plovdev.pornviewer.pvvfsupport.read.PVVFVideoReader;
import com.plovdev.pornviewer.pvvfsupport.videomodel.EncryptedVideo;

import java.io.File;
import java.time.Duration;

public final class VideoRequestsCache {
    private VideoRequestsCache() {
    }

    private static final Cache<File, EncryptedVideo> CACHED_VIDEOS = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(30))
            .maximumSize(100)
            .build();

    public static EncryptedVideo getEncryptedVideo(File requestedFile) {
        return CACHED_VIDEOS.get(requestedFile, PVVFVideoReader::readVideo);
    }
}