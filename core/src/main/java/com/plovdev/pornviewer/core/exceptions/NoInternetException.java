package com.plovdev.pornviewer.core.exceptions;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;

public class NoInternetException extends RequestProviderException {
    public static final String ERR_MESSAGE = "No Internet. Check your intenrent connection";

    public NoInternetException() {
        super(ERR_MESSAGE);
    }

    public NoInternetException(Throwable cause) {
        super(ERR_MESSAGE, cause);
    }

    public NoInternetException(Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(ERR_MESSAGE, cause, enableSuppression, writableStackTrace);
    }

    @Override
    public ErrorNotify.ErrorType getErrorType() {
        return ErrorNotify.ErrorType.ALERT;
    }
}