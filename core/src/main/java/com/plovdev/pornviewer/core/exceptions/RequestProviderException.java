package com.plovdev.pornviewer.core.exceptions;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;

public class RequestProviderException extends PornViewerException {
    public RequestProviderException() {
        super();
    }

    public RequestProviderException(String message) {
        super(message);
    }

    public RequestProviderException(String message, Throwable cause) {
        super(message, cause);
    }

    public RequestProviderException(Throwable cause) {
        super(cause);
    }

    public RequestProviderException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    @Override
    public ErrorNotify.ErrorType getErrorType() {
        return ErrorNotify.ErrorType.WARN;
    }
}