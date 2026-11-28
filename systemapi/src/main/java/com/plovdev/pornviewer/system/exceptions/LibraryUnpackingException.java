package com.plovdev.pornviewer.system.exceptions;

public class LibraryUnpackingException extends NativeInitializingException {
    public LibraryUnpackingException() {
    }

    public LibraryUnpackingException(String message) {
        super(message);
    }

    public LibraryUnpackingException(String message, Throwable cause) {
        super(message, cause);
    }

    public LibraryUnpackingException(Throwable cause) {
        super(cause);
    }

    public LibraryUnpackingException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}