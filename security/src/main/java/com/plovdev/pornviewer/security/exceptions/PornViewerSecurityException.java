package com.plovdev.pornviewer.security.exceptions;

import com.plovdev.pornviewer.core.exceptions.PornViewerException;

public class PornViewerSecurityException extends PornViewerException {
    public PornViewerSecurityException() {
    }

    public PornViewerSecurityException(String s) {
        super(s);
    }

    public PornViewerSecurityException(String message, Throwable cause) {
        super(message, cause);
    }

    public PornViewerSecurityException(Throwable cause) {
        super(cause);
    }
}