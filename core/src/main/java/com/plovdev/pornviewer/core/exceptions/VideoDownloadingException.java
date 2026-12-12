package com.plovdev.pornviewer.core.exceptions;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;

public class VideoDownloadingException extends PornViewerException {
    public VideoDownloadingException() {
    }

    public VideoDownloadingException(String message) {
        super(message);
    }

    public VideoDownloadingException(String message, Throwable cause) {
        super(message, cause);
    }

    public VideoDownloadingException(Throwable cause) {
        super(cause);
    }

    public VideoDownloadingException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    @Override
    public ErrorNotify.ErrorType getErrorType() {
        return ErrorNotify.ErrorType.WARN;
    }
}