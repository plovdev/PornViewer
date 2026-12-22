package com.plovdev.pornviewer.ui.tools;

import com.plovdev.pornviewer.core.exceptions.RequestProviderException;
import com.plovdev.pornviewer.http.PornClient;
import com.plovdev.pornviewer.system.pvif.PVImage;
import com.plovdev.pornviewer.system.pvif.PVImageConverter;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.nio.ByteBuffer;
import java.util.concurrent.Semaphore;

public final class ImageLoader {
    private static final Logger log = LoggerFactory.getLogger(ImageLoader.class);
    private static final Semaphore REQUEST_LIMITER = new Semaphore(Integer.getInteger("pornviewer.limits.image-requests", 3));

    private ImageLoader() {
        throw new UnsupportedOperationException();
    }

    public static void loadImageIntoCanvas(URI imageURI, Canvas canvas) {
        Thread.startVirtualThread(() -> {
            log.trace("Renderring image {} into the canvas.", imageURI);
            PornClient client = PornClientHolder.getPornClient();
            byte[] imageBytes;
            try {
                REQUEST_LIMITER.acquire();
                try {
                    imageBytes = client.requestBytes(imageURI);
                } finally {
                    REQUEST_LIMITER.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RequestProviderException("Unable to acquire semaphore permit: ", e);
            }

            int w = (int) canvas.getWidth();
            int h = (int) canvas.getHeight();
            PVImage rawImage = PVImageConverter.ofBytes(imageBytes, w, h);

            Platform.runLater(() -> {
                PixelFormat<ByteBuffer> format = PixelFormat.getByteBgraInstance();
                GraphicsContext context = canvas.getGraphicsContext2D();
                PixelWriter writer = context.getPixelWriter();
                writer.setPixels(0, 0, w, h, format, rawImage.rawPixels(), 0, w * 4);
            });
        });
    }
}