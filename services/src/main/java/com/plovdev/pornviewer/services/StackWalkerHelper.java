package com.plovdev.pornviewer.services;

import com.plovdev.pornviewer.core.exceptions.NotFoundException;
import com.plovdev.pornviewer.core.exceptions.PornViewerException;
import org.jspecify.annotations.NonNull;

public final class StackWalkerHelper {
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private StackWalkerHelper() {
        throw new UnsupportedOperationException();
    }

    public static Class<?> getCallerClass() {
        return WALKER.walk(frames -> frames
                .map(StackWalker.StackFrame::getDeclaringClass)
                .skip(2) // this + utility class, which use this method
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Caller Class not found")));
    }

    public static String getNameOfCallerModule(@NonNull Class<?> caller) {
        Module module = caller.getModule();
        if (!module.isNamed()) {
            throw new PornViewerException("Permission denied for an unnamed module");
        }

        return module.getName();
    }

    public static void validateCallerClass(Class<?> caller) {

    }
}