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

    static void main(String[] args) {
        log.info("Starting application");
        ExceptionManager.init();

        setupAppInitializer();
        Application.launch(PornViewerApplication.class, args);
    }

    private static void setupAppInitializer() {
        SplashScreenHandler handler = new SplashScreenHandler();
        handler.onNextInitStep(InitType.START, 0);
        GlobalEventManager.registerListener(handler);

        InitializerManager manager = new InitializerManager();
        manager.addAppInitializator(new FilesInitializer());
        manager.addAppInitializator(new SecurityInitializer());
        manager.addAppInitializator(new SettingsInitializer());
        manager.addAppInitializator(new DatabaseInitializer());
        manager.addAppInitializator(new ServerInitializer());
        manager.addAppInitializator(new CommonInitializer());
        manager.setListener(handler::onNextInitStep);
        manager.initializeApplication();
    }
}