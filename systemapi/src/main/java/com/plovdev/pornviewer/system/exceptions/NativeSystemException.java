package com.plovdev.pornviewer.system.exceptions;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;
import com.plovdev.pornviewer.core.exceptions.PornViewerException;

public class NativeSystemException extends PornViewerException {
    public NativeSystemException() {
    }

    public NativeSystemException(String message) {
        super(message);
    }

    public NativeSystemException(String message, Throwable cause) {
        super(message, cause);
    }

    public NativeSystemException(Throwable cause) {
        super(cause);
    }

    public NativeSystemException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    @Override
    public ErrorNotify.ErrorType getErrorType() {
        return ErrorNotify.ErrorType.FATAL;
    }
}