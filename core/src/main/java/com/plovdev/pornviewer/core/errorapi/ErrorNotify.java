package com.plovdev.pornviewer.core.errorapi;

import java.time.Instant;

public record ErrorNotify(ErrorType type, String message, Throwable error, Instant errorTime) {
    public enum ErrorType {
        ALERT,
        WARN,
        ERROR,
        FATAL,
        AUTO
    }
}