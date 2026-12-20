package com.plovdev.pornviewer.ui.components;

import com.plovdev.pornviewer.core.models.adapter.PluginInfo;
import com.plovdev.pornviewer.ui.controllers.PluginViewController;
import com.plovdev.pornviewer.ui.tools.ComponentLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class PluginView extends StackPane {
    private final PluginViewController controller;

    public PluginView(PluginInfo pluginInfo) {
        controller = new PluginViewController(this, pluginInfo);
        ComponentLoader.loadComponent("PluginView", this, controller);
    }

    public static void showDialog(PluginInfo info) {
        Stage.getWindows().stream().filter(Window::isShowing).findFirst().ifPresent(window -> {
            Stage stage = new Stage();
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setTitle("PluginView — " + info.title());
            stage.initOwner(window);

            PluginView root = new PluginView(info);
            Scene scene = new Scene(root);

            if (window.getScene() != null) {
                scene.getStylesheets().addAll(window.getScene().getStylesheets());
            }

            stage.setScene(scene);
            stage.showAndWait();
        });
    }
}