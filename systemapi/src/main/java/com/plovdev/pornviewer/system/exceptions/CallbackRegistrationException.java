package com.plovdev.pornviewer.system.exceptions;

public class CallbackRegistrationException extends NativeInitializingException {
    public CallbackRegistrationException() {
    }

    public CallbackRegistrationException(String message) {
        super(message);
    }

    public CallbackRegistrationException(String message, Throwable cause) {
        super(message, cause);
    }

    public CallbackRegistrationException(Throwable cause) {
        super(cause);
    }

    public CallbackRegistrationException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}