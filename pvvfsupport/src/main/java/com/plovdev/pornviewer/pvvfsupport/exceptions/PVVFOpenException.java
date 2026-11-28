package com.plovdev.pornviewer.pvvfsupport.exceptions;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;

public class PVVFOpenException extends PVVFException {
    public PVVFOpenException() {
    }

    public PVVFOpenException(String message) {
        super(message);
    }

    public PVVFOpenException(String message, Throwable cause) {
        super(message, cause);
    }

    public PVVFOpenException(Throwable cause) {
        super(cause);
    }

    public PVVFOpenException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    @Override
    public ErrorNotify.ErrorType getErrorType() {
        return ErrorNotify.ErrorType.WARN;
    }
}