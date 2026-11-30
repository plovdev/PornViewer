package com.plovdev.pornviewer.system.exceptions;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;

public class NativeResultException extends NativeSystemException {
    private final int result;

    public NativeResultException(String message, int result) {
        super(message);
        this.result = result;
    }

    public NativeResultException(String message, int result, Throwable cause) {
        super(message, cause);
        this.result = result;
    }

    public int getResult() {
        return result;
    }

    @Override
    public ErrorNotify.ErrorType getErrorType() {
        return ErrorNotify.ErrorType.ERROR;
    }
}