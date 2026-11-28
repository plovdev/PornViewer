package com.plovdev.pornviewer.ui;

import com.plovdev.pornviewer.core.errorapi.ExceptionManager;
import com.plovdev.pornviewer.core.events.BasicChannelEvent;
import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.services.files.ConfigReader;
import com.plovdev.pornviewer.settings.SettingsManager;
import com.plovdev.pornviewer.system.events.InternetChangedEvent;
import com.plovdev.pornviewer.ui.exceptions.handlers.UIExceptionHandler;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.plovdev.eda.reflect.Subscribe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class PornViewerApplication extends Application {
    private static final Logger log = LoggerFactory.getLogger(PornViewerApplication.class);
    private final SettingsManager SETTINGS = SettingsManager.getInstance();

    @Override
    public void init() {
        ExceptionManager.registerExceptionHandler(new UIExceptionHandler());
        GlobalEventManager.registerListener(new internetListener());
    }

    @Override
    public void start(@NonNull Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/plovdev/pornviewer/fxml/screens/main-layout.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Objects.requireNonNull(PornViewerApplication.class.getResource("/com/plovdev/pornviewer/css/white.css")).toExternalForm());

        primaryStage.setTitle(ConfigReader.loadAppInfo().appName());
        primaryStage.setScene(scene);
        primaryStage.show();

        GlobalEventManager.broadcastEvent(new BasicChannelEvent("app.initializing.finish"));
    }

    private static final class internetListener {
        @Subscribe(channel = InternetChangedEvent.CHANNEL)
        void onInternet(@NonNull InternetChangedEvent event) {
            log.info("Internet status: {}", event.isHasInternet());
        }
    }

    @Override
    public void stop() {
        SETTINGS.saveAppSettings();
        //TODO: cleanup
    }
}