package com.plovdev.pornviewer.core.errorapi;

import java.time.Instant;

public final class ErrorPusher {
    private ErrorPusher() {
        throw new UnsupportedOperationException();
    }

    public static void alert(String message, Throwable error) {
        ExceptionManager.pushException(new ErrorNotify(ErrorNotify.ErrorType.ALERT, message, error, Instant.now()));
    }

    public static void warning(String message, Throwable error) {
        ExceptionManager.pushException(new ErrorNotify(ErrorNotify.ErrorType.WARN, message, error, Instant.now()));
    }

    public static void error(String message, Throwable error) {
        ExceptionManager.pushException(new ErrorNotify(ErrorNotify.ErrorType.ERROR, message, error, Instant.now()));
    }

    public static void fatal(String message, Throwable error) {
        ExceptionManager.pushException(new ErrorNotify(ErrorNotify.ErrorType.FATAL, message, error, Instant.now()));
    }
}