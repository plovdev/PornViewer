package com.plovdev.pornviewer.system.pvif;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.nio.ByteBuffer;

public record PVImage(byte[] rawPixels, int weight, int height) {
    @Contract(" -> new")
    public @NonNull ByteBuffer asByteBuffer() {
        return ByteBuffer.wrap(rawPixels);
    }
}