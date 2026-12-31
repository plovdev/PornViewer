package com.plovdev.pornviewer;

import com.plovdev.pornviewer.init.InitType;
import com.plovdev.pornviewer.system.launcher.LauncherApi;
import org.jspecify.annotations.NonNull;
import org.plovdev.eda.ChannelEvent;
import org.plovdev.eda.reflect.Subscribe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SplashScreenHandler {
    private static final Logger log = LoggerFactory.getLogger(SplashScreenHandler.class);

    public SplashScreenHandler() {
    }

    public void onNextInitStep(@NonNull InitType status, int value) {
        try {
            LauncherApi.updateSplash(new LauncherApi.SplashStatus(value, status.getMessage()));
        } catch (Throwable t) {
            log.error("Unable to invoke splash updating: ", t);
        }
    }

    @Subscribe(channel = "app.initializing.finish")
    void onInitFinished(ChannelEvent e) {
        try {
            LauncherApi.closeSplash();
        } catch (Throwable t) {
            log.error("Unable to invoke splash closing: ", t);
        }
    }
}