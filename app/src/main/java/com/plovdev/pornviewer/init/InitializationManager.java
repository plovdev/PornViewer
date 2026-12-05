package com.plovdev.pornviewer.init;

import com.plovdev.pornviewer.exceptions.PornViewerInitializationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Application initializator manager.
 * Not thread safe
 */
public class InitializationManager {
    private static final Logger log = LoggerFactory.getLogger(InitializationManager.class);
    private final List<AppInitializer> initializers;
    private final List<AppInitializer> initialized;

    private volatile boolean isInitialized;
    private InitializationListener listener;

    private final String[] args;

    public InitializationManager(String[] args) {
        this.args = args;
        initializers = new ArrayList<>();
        initialized = new ArrayList<>();
    }

    public InitializationManager addAppInitializer(AppInitializer init) {
        checkInited();
        initializers.add(init);
        return this;
    }

    public InitializationManager removeAppInitializer(AppInitializer init) {
        checkInited();
        initializers.remove(init);
        return this;
    }

    public void initializeApplication() {
        if (args.length != 0) {
            String firstParam = args[0];
            if (firstParam.equalsIgnoreCase("--skip-init")) {
                log.warn("Skipping application initializing. Only for dev-mode.");
                return;
            }
        }

        if (!isInitialized) {
            if (initializers.isEmpty()) {
                log.warn("App initializers are empty");
                return;
            }
            if (listener == null) {
                log.warn("Listener is null");
                listener = (result, value) -> {
                };
            }

            int totalValue = 0;
            try {
                int percent = 100 / initializers.size(); // деление без float point для того чтобы в конце finish мог закончить status bar
                for (AppInitializer initializator : initializers) {
                    totalValue += percent;
                    InitType result = initializator.getInitType();
                    listener.onInit(result, totalValue);
                    log.info(result.getMessage());
                    initializator.initialize();
                    initialized.add(initializator);
                }

                listener.onInit(InitType.FINISH, 100); // Обновляем до finish в любом случае, чтобы выглядело что что то еще инициализируется.
                isInitialized = true;
                registerCleanup();

                log.info("Initialization finished");
            } catch (Exception e) {
                log.error("Error initialize app: ", e);
                listener.onInit(InitType.ERROR, totalValue);
                runCleanup();
                throw new PornViewerInitializationException("Unable to initialize PornViewer", e); // break app if error occured while initializing
            }
        }
    }

    private void registerCleanup() {
        Thread cleanupThread = new Thread(() -> {
            if (isInitialized) {
                runCleanup();
            }
        }, "pv-cleanup-thread");
        Runtime.getRuntime().addShutdownHook(cleanupThread);
    }

    private void runCleanup() {
        for (AppInitializer initializer : initialized.reversed()) {
            String name = initializer.getInitType().getName();
            try {
                log.info("Cleanup {}", name);
                initializer.cleanup();
            } catch (Exception e) {
                log.error("Error cleanup initializer {}, skip.", name, e);
            }
        }
        initializers.clear();
        initialized.clear();
        isInitialized = false;
        log.info("Cleanup finished, exiting.");
    }

    private void checkInited() {
        if (isInitialized) {
            throw new IllegalStateException("Initializer manager already initialized");
        }
    }

    public InitializationListener getListener() {
        return listener;
    }

    public InitializationManager setListener(InitializationListener listener) {
        this.listener = listener;
        return this;
    }
}