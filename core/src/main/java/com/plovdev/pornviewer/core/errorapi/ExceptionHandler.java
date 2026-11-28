package com.plovdev.pornviewer.core.errorapi;

import java.util.List;

public interface ExceptionHandler {
    List<ErrorNotify.ErrorType> supportedErrorTypes();

    void handle(ErrorNotify notify, ExceptionContext context);
}