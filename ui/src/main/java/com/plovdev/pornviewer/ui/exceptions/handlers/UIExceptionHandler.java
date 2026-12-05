package com.plovdev.pornviewer.ui.exceptions.handlers;

import com.plovdev.pornviewer.core.errorapi.ErrorNotify;
import com.plovdev.pornviewer.core.errorapi.ExceptionContext;
import com.plovdev.pornviewer.core.errorapi.ExceptionHandler;
import com.plovdev.pornviewer.ui.alerts.Toast;
import com.plovdev.pornviewer.ui.alerts.ToastManager;
import com.plovdev.pornviewer.ui.notifies.Notify;
import com.plovdev.pornviewer.ui.notifies.NotifyManager;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UIExceptionHandler implements ExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(UIExceptionHandler.class);

    @Override
    public List<ErrorNotify.ErrorType> supportedErrorTypes() {
        return List.of(ErrorNotify.ErrorType.ALERT, ErrorNotify.ErrorType.WARN);
    }

    @Override
    public void handle(@NonNull ErrorNotify notify, ExceptionContext context) {
        log.warn("Error: {}", notify);
        if (notify.type() == ErrorNotify.ErrorType.ALERT) {
            ToastManager.showToast(new Toast(notify.message()));
        } else {
            NotifyManager.sendNotify(new Notify(Notify.NotifyType.WARN, context.callerClassName(), notify.message()));
        }
    }
}