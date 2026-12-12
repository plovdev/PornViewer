package com.plovdev.pornviewer.ui.tools;

import org.jspecify.annotations.NonNull;

import java.time.Duration;

public final class DurationConverter {
    private DurationConverter() {
        throw new UnsupportedOperationException();
    }

    public static @NonNull String toUIString(@NonNull Duration duration) {
        long h = duration.toHours();
        long m = duration.toMinutesPart();
        long s = duration.toSecondsPart();

        return h > 0 ? String.format("%02d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }

    public static Duration ofJavaFxDuraion(javafx.util.@NonNull Duration duration) {
        return Duration.ofMillis((long) duration.toMillis());
    }

    public static javafx.util.Duration ofJavaDuration(@NonNull Duration duration) {
        return javafx.util.Duration.millis(duration.toMillis());
    }
}