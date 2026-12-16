package com.plovdev.pornviewer;

import com.plovdev.pornviewer.core.errorapi.ExceptionManager;
import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.init.*;
import com.plovdev.pornviewer.system.protect.PornViewerProtectionManager;
import com.plovdev.pornviewer.ui.PornViewerApplication;
import javafx.application.Application;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PornViewer {
    private static final Logger log = LoggerFactory.getLogger(PornViewer.class);
    private static final SplashScreenHandler handler = new SplashScreenHandler();

    static void main(String[] args) {
        /*
        Этот код будет перемещен в отдельный лаунчер запуска приложения
         */
        {
            PornViewerProtectionManager.setupProtection();
        }

        handler.onNextInitStep(InitType.START, 0);
        log.info("Starting application");

        ExceptionManager.init();
        setupAppInitializer(args, handler);
        Application.launch(PornViewerApplication.class, args);
    }

    private static void setupAppInitializer(String @NonNull [] args, SplashScreenHandler handler) {
        GlobalEventManager.registerListener(handler);

        new InitializationManager(args)
                .addAppInitializer(new FilesInitializer())
                .addAppInitializer(new SecurityInitializer(null))
                .addAppInitializer(new SettingsInitializer())
                .addAppInitializer(new DatabaseInitializer())
                .addAppInitializer(new ServerInitializer())
                .addAppInitializer(new CommonInitializer())
                .setListener(handler::onNextInitStep)
                .initializeApplication();
    }
}