package com.plovdev.pornviewer;

import com.plovdev.pornviewer.core.errorapi.ExceptionManager;
import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.init.*;
import com.plovdev.pornviewer.ui.PornViewerApplication;
import javafx.application.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PornViewer {
    private static final Logger log = LoggerFactory.getLogger(PornViewer.class);
    private static final SplashScreenHandler handler = new SplashScreenHandler();

    static void main(String[] args) {
        handler.onNextInitStep(InitType.START, 0);
        log.info("Starting application");

        ExceptionManager.init();
        setupAppInitializer(handler);
        Application.launch(PornViewerApplication.class, args);
    }

    private static void setupAppInitializer(SplashScreenHandler handler) {
        GlobalEventManager.registerListener(handler);

        InitializerManager manager = new InitializerManager();
        manager.addAppInitializer(new FilesInitializer());
        manager.addAppInitializer(new SecurityInitializer());
        manager.addAppInitializer(new SettingsInitializer());
        manager.addAppInitializer(new DatabaseInitializer());
        manager.addAppInitializer(new ServerInitializer());
        manager.addAppInitializer(new CommonInitializer());

        manager.setListener(handler::onNextInitStep);
        manager.initializeApplication();
    }
}