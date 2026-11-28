package com.plovdev.pornviewer.core.errorapi.handlers;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;
import com.plovdev.pornviewer.core.errorapi.ExceptionContext;
import com.plovdev.pornviewer.core.errorapi.ExceptionHandler;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class LogExceptionHandler implements ExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(LogExceptionHandler.class);

    @Override
    public List<ErrorNotify.ErrorType> supportedErrorTypes() {
        return List.of(ErrorNotify.ErrorType.WARN, ErrorNotify.ErrorType.ERROR);
    }

    @Override
    public void handle(@NonNull ErrorNotify notify, ExceptionContext context) {
        log.error("Error({}) handled: \"{}\". Throwed at: {}:", notify.type(), notify.message(), notify.errorTime().getEpochSecond(), notify.error());
    }
}