package com.plovdev.pornviewer.ui.notifies;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

public record Notify(NotifyType type, String header, String message, @Nullable Runnable onClick) {
    public enum NotifyType {
        ALERT, WARN, ERROR
    }

    public Notify(NotifyType type, String header, String message) {
        this(type, header, message, null);
    }

    public Notify(String header, String message) {
        this(NotifyType.ALERT, header, message, null);
    }

    public Notify(String header, String message, Runnable onClick) {
        this(NotifyType.ALERT, header, message, onClick);
    }

    public Notify {
        Objects.requireNonNull(type);
        Objects.requireNonNull(header);
        Objects.requireNonNull(message);
    }
}