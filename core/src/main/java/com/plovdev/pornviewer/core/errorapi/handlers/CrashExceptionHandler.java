package com.plovdev.pornviewer.core.errorapi.handlers;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;
import com.plovdev.pornviewer.core.errorapi.ExceptionContext;
import com.plovdev.pornviewer.core.errorapi.ExceptionHandler;

import java.util.List;

public class CrashExceptionHandler implements ExceptionHandler {
    @Override
    public List<ErrorNotify.ErrorType> supportedErrorTypes() {
        return List.of(ErrorNotify.ErrorType.FATAL);
    }

    @Override
    public void handle(ErrorNotify notify, ExceptionContext context) {
        // TODO: create log report and write
    }
}