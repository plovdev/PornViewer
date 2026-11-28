package com.plovdev.pornviewer.ui;

import com.plovdev.pornviewer.core.errorapi.ExceptionManager;
import com.plovdev.pornviewer.core.events.BasicChannelEvent;
import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.settings.SettingsManager;
import com.plovdev.pornviewer.ui.exceptions.handlers.UIExceptionHandler;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public class PornViewerApplication extends Application {
    private final SettingsManager SETTINGS = SettingsManager.getInstance();

    @Override
    public void init() {
        ExceptionManager.registerExceptionHandler(new UIExceptionHandler());
    }

    @Override
    public void start(@NonNull Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/plovdev/pornviewer/fxml/screens/main-layout.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Objects.requireNonNull(PornViewerApplication.class.getResource("/com/plovdev/pornviewer/css/white.css")).toExternalForm());

        primaryStage.setTitle("PornViewer 2");
        primaryStage.setScene(scene);
        primaryStage.show();

        GlobalEventManager.broadcastEvent(new BasicChannelEvent("app.initializing.finish"));
    }

    @Override
    public void stop() {
        SETTINGS.saveAppSettings();
        //TODO: cleanup
    }
}