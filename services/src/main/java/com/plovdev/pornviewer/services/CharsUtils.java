package com.plovdev.pornviewer.services;

import org.jspecify.annotations.NonNull;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

public final class CharsUtils {
    private CharsUtils() {
        throw new UnsupportedOperationException();
    }

    public static char @NonNull [] bytesToCharsUTF_16LE(byte[] bytes) {
        CharBuffer cb = StandardCharsets.UTF_16LE.decode(ByteBuffer.wrap(bytes));
        char[] chars = new char[cb.remaining()];
        cb.get(chars);
        return chars;
    }
}