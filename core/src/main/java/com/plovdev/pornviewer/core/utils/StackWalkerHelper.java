package com.plovdev.pornviewer.core.utils;

import com.plovdev.pornviewer.core.exceptions.NotFoundException;
import com.plovdev.pornviewer.core.exceptions.PornViewerException;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Optional;

public final class StackWalkerHelper {
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private StackWalkerHelper() {
        throw new UnsupportedOperationException();
    }

    public static@NonNull Class<?> getCallerClass(String... excludedPackages) {
        return findCallerClass(excludedPackages).orElseThrow(() -> new NotFoundException("Caller Class not found"));
    }

    public static Optional<Class<?>> findCallerClass(String... excludedPackages) {
        List<String> excluded = List.of(excludedPackages);
        return WALKER.walk(frames -> frames
                .<Class<?>>map(StackWalker.StackFrame::getDeclaringClass)
                .filter(clazz -> {
                    String packageName = clazz.getPackageName();
                    if (clazz == StackWalkerHelper.class || packageName.startsWith("java.") || packageName.startsWith("jdk.")) {
                        return false;
                    }
                    return !excluded.contains(packageName);
                })
                .findFirst()
        );
    }

    public static String getNameOfCallerModule(@NonNull Class<?> caller) {
        Module module = caller.getModule();
        if (!module.isNamed()) {
            throw new PornViewerException("Permission denied for an unnamed module");
        }

        return module.getName();
    }
}