package com.plovdev.pornviewer.core.errorapi;

import com.plovdev.pornviewer.core.utils.StackWalkerHelper;
import org.jspecify.annotations.NonNull;

public record ExceptionContext(
        String callerModuleName,
        String callerClassName,
        String threadName,
        long usedMemoryBytes,
        long maxMemoryBytes
) {
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    public static @NonNull ExceptionContext capture(Throwable error) {
        String moduleName = null;
        String className = null;

        if (error != null) {
            StackTraceElement[] trace = error.getStackTrace();
            if (trace != null && trace.length > 0) {
                moduleName = trace[0].getModuleName();
                className = trace[0].getClassName();
            }
        }

        if (className == null) {
            Class<?> caller = StackWalkerHelper.findCallerClass("com.plovdev.pornviewer.core.errorapi", "com.plovdev.pornviewer.core.errorapi.handlers").orElse(ExceptionManager.class);
            className = caller.getName();
            moduleName = caller.getModule().isNamed() ? caller.getModule().getName() : null;
        }
        Runtime rt = Runtime.getRuntime();

        return new ExceptionContext(moduleName, className, Thread.currentThread().getName(), rt.totalMemory() - rt.freeMemory(), rt.maxMemory());
    }
}