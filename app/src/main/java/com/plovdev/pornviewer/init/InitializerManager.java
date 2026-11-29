package com.plovdev.pornviewer.init;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Application initializator manager.
 * Not thread safe
 */
public class InitializerManager {
    private static final Logger log = LoggerFactory.getLogger(InitializerManager.class);
    private final List<AppInitializer> initializers;
    private volatile boolean isInitialized;
    private InitializerListener listener;

    public InitializerManager() {
        initializers = new ArrayList<>();
    }

    public void addAppInitializer(AppInitializer init) {
        checkInited();
        initializers.add(init);
    }

    public void removeAppInitializer(AppInitializer init) {
        checkInited();
        initializers.remove(init);
    }

    public void initializeApplication() {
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
                    InitType result = initializator.getInitType();
                    listener.onInit(result, totalValue);
                    log.info(result.getMessage());
                    initializator.initialize();
                    totalValue += percent;
                }

                listener.onInit(InitType.FINISH, 100); // Обновляем до finish в любом случае, чтобы выглядело что что то еще инициализируется.
                isInitialized = true;
                registerCleanup();

                log.info("Initialization finished");
            } catch (Exception e) {
                log.error("Error initialize app: ", e);
                listener.onInit(InitType.ERROR, totalValue);
                throw e; // drop app if error occured while initializing
            }
        }
    }

    private void registerCleanup() {
        Thread cleanupThread = new Thread(() -> {
            if (isInitialized) {
                for (AppInitializer initializer : initializers) {
                    String name = initializer.getInitType().getName();
                    try {
                        log.info("Cleanup {}", name);
                        initializer.cleanup();
                    } catch (Exception e) {
                        log.error("Error cleanup initializer {}, skip.", name);
                    }
                }
                initializers.clear();
                isInitialized = false;
                log.info("Cleanup finished, exiting.");
            }
        }, "pv-cleanup-thread");
        Runtime.getRuntime().addShutdownHook(cleanupThread);
    }

    private void checkInited() {
        if (isInitialized) {
            throw new IllegalStateException("Initializer manager already initialized");
        }
    }

    public InitializerListener getListener() {
        return listener;
    }

    public void setListener(InitializerListener listener) {
        this.listener = listener;
    }
}