package com.plovdev.pornviewer.http.downloading;

import com.plovdev.pornviewer.core.events.DownloadingType;
import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.core.events.VideoDownloadingChannel;
import com.plovdev.pornviewer.core.exceptions.VideoDownloadingException;
import com.plovdev.pornviewer.core.http.PornRequest;
import com.plovdev.pornviewer.core.models.porn.FullVideoInfo;
import com.plovdev.pornviewer.core.models.video.DownloadedVideoInfo;
import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.http.providers.PornRequestProvider;
import com.plovdev.pornviewer.pvvfsupport.internal.PVVFDownloader;
import com.plovdev.pornviewer.security.DigestUtils;
import com.plovdev.pornviewer.services.files.PVFileManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

import static com.plovdev.pornviewer.pvvfsupport.videomodel.VideoChunk.PLAIN_CHUNK_SIZE;

public class PornDownloader {
    private static final Logger log = LoggerFactory.getLogger(PornDownloader.class);

    private final PornRequest request;
    private final PornRequestProvider requestProvider;

    public PornDownloader(PornRequestProvider provider, PornRequest request) {
        this.request = request;
        this.requestProvider = provider;
    }

    public CompletableFuture<DownloadedVideoInfo> startDownload(long plainVideoSize, FullVideoInfo info, byte[] videoPreview) {
        return CompletableFuture.supplyAsync(() -> {
            String hashedName = DigestUtils.sha256(info.videoUri().toString());
            Path output = PVFileManager.getPvDownloadsPath().resolve(Path.of(hashedName));

            try (PVVFDownloader downloader = new PVVFDownloader(info, plainVideoSize, output)) {
                downloader.writeHeader("video/mp4"); // TODO: convert through ffmpeg

                try (InputStream readStream = requestProvider.requestStream(request)) {
                    byte[] chunkBuffer = new byte[PLAIN_CHUNK_SIZE];
                    long totalRead = 0;
                    int read;
                    long chunkIndex = 0;

                    while ((read = readStream.readNBytes(chunkBuffer, 0, PLAIN_CHUNK_SIZE)) > 0) {
                        downloader.saveChunk(read, chunkBuffer, chunkIndex);
                        totalRead += read;
                        chunkIndex++;
                        GlobalEventManager.broadcastEvent(new VideoDownloadingChannel(info.videoId(), totalRead, DownloadingType.PROCESS));
                    }

                    if (plainVideoSize != totalRead) {
                        throw new IllegalStateException("Size mismatch: expected " + plainVideoSize + ", read " + totalRead);
                    }
                }

                downloader.writeMetadata(videoPreview);
                GlobalEventManager.broadcastEvent(new VideoDownloadingChannel(info.videoId(), plainVideoSize, DownloadingType.END));
                return new DownloadedVideoInfo(videoPreview, info.title(), info.description(), info.videoUri().toString(), info.timecodes(), info.tagLinks().keySet().stream().toList(), info.videoDuration());
            } catch (Exception e) {
                try {
                    Files.deleteIfExists(output);
                } catch (IOException ex) {
                    log.error("Unable to delete bad file: ", ex);
                }
                GlobalEventManager.broadcastEvent(new VideoDownloadingChannel(info.videoId(), e, DownloadingType.ERROR));
                log.error("Error to download video: ", e);
                throw new VideoDownloadingException("Error to download video: ", e);
            }
        }, Globals.VIRTUAL_EXECUTOR);
    }
}