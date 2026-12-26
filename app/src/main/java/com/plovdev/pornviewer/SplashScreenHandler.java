package com.plovdev.pornviewer;

import com.plovdev.pornviewer.init.InitType;
import com.plovdev.pornviewer.system.splashscreen.SplashScreenApi;
import com.plovdev.pornviewer.system.splashscreen.SplashStatus;
import org.jspecify.annotations.NonNull;
import org.plovdev.eda.ChannelEvent;
import org.plovdev.eda.reflect.Subscribe;

public class SplashScreenHandler {
    public SplashScreenHandler() {
    }

    public void onNextInitStep(@NonNull InitType status, int value) {
        SplashScreenApi.unpdateSplash(new SplashStatus(value, status.getMessage()));
    }

    @Subscribe(channel = "app.initializing.finish")
    void onInitFinished(ChannelEvent e) {
        SplashScreenApi.closeSplash();
    }
}