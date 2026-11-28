package com.plovdev.pornviewer.system.exceptions;

public class NativeInitializingException extends NativeSystemException {
    public NativeInitializingException() {
    }

    public NativeInitializingException(String message) {
        super(message);
    }

    public NativeInitializingException(String message, Throwable cause) {
        super(message, cause);
    }

    public NativeInitializingException(Throwable cause) {
        super(cause);
    }

    public NativeInitializingException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}