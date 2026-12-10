package com.plovdev.pornviewer.core.errorapi;

import com.plovdev.pornviewer.core.errorapi.handlers.CrashExceptionHandler;
import com.plovdev.pornviewer.core.errorapi.handlers.DialogExceptionHandler;
import com.plovdev.pornviewer.core.errorapi.handlers.LogExceptionHandler;
import com.plovdev.pornviewer.core.exceptions.PornViewerException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ExceptionManager {
    private static final List<ExceptionHandler> REGISTERED_HANDLERS = new CopyOnWriteArrayList<>();
    private static final Logger log = LoggerFactory.getLogger(ExceptionManager.class);
    private static final ScopedValue<Boolean> IS_HANDLING = ScopedValue.newInstance();

    public static void init() {
        registerExceptionHandler(new LogExceptionHandler());
        registerExceptionHandler(new CrashExceptionHandler());
        registerExceptionHandler(new DialogExceptionHandler());
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> pushException(new ErrorNotify(ErrorNotify.ErrorType.AUTO, e.getMessage() == null ? "Uncaught exception handled" : e.getMessage(), e, Instant.now())));
    }

    private ExceptionManager() {
        throw new UnsupportedOperationException();
    }

    public static void registerExceptionHandler(ExceptionHandler handler) {
        REGISTERED_HANDLERS.add(handler);
    }

    public static void deleteExceptionHandler(ExceptionHandler handler) {
        REGISTERED_HANDLERS.remove(handler);
    }

    static void pushException(@NonNull ErrorNotify errorNotify) {
        if (IS_HANDLING.orElse(false)) {
            System.err.println("[CRITICAL] Recursive exception inside ExceptionHandler: " + errorNotify);
            if (errorNotify.type() == ErrorNotify.ErrorType.FATAL) {
                System.exit(1);
            }
            return;
        }

        ScopedValue.where(IS_HANDLING, true).run(() -> processHandle(errorNotify));
    }

    private static void processHandle(@NonNull ErrorNotify errorNotify) {
        ExceptionContext context = ExceptionContext.capture(errorNotify.error());
        if (errorNotify.type() == ErrorNotify.ErrorType.AUTO) {
            ErrorNotify.ErrorType resolvedType = resolveAutoType(errorNotify.error());
            errorNotify = new ErrorNotify(resolvedType, errorNotify.message(), errorNotify.error(), errorNotify.errorTime());
        }

        if (errorNotify.type() != ErrorNotify.ErrorType.NONE) {
            for (ExceptionHandler handler : REGISTERED_HANDLERS) {
                if (handler.supportedErrorTypes().contains(errorNotify.type())) {
                    try {
                        handler.handle(errorNotify, context);
                    } catch (Throwable e) {
                        log.error("Error handle exception {}: ", errorNotify, e);
                    }
                }
            }
        }
    }

    private static ErrorNotify.ErrorType resolveAutoType(Throwable error) {
        Throwable cause = unwrap(error);
        return switch (cause) {
            case VirtualMachineError _, LinkageError _-> ErrorNotify.ErrorType.FATAL;
            case PornViewerException e -> e.getErrorType();

            case java.net.SocketException _,
                 UnsupportedOperationException _,
                 java.net.UnknownHostException _,
                 java.net.http.HttpTimeoutException _,
                 java.util.concurrent.TimeoutException _ -> ErrorNotify.ErrorType.WARN;
            case java.nio.file.AccessDeniedException _,
                 java.io.FileNotFoundException _,
                 java.nio.file.NoSuchFileException _ -> ErrorNotify.ErrorType.INFO;

            case NullPointerException e -> {
                // Fix for JavaFx bug
                if (e.getMessage().contains("com.sun.prism.GraphicsPipeline.is3DSupported")) {
                    yield ErrorNotify.ErrorType.NONE;
                }
                yield ErrorNotify.ErrorType.ERROR;
            }
            case RuntimeException _ -> ErrorNotify.ErrorType.FATAL; // Unresolved runtime exception
            case null, default -> ErrorNotify.ErrorType.ERROR;
        };
    }

    private static Throwable unwrap(Throwable error) {
        while (error != null && error.getCause() != null &&
                (error instanceof java.util.concurrent.ExecutionException ||
                        error instanceof java.util.concurrent.CompletionException ||
                        error instanceof java.lang.reflect.InvocationTargetException)) {
            error = error.getCause();
        }
        return error;
    }
}