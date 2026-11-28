package com.plovdev.pornviewer.ui.controllers;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.core.models.adapter.PluginInfo;
import com.plovdev.pornviewer.ui.components.PluginView;
import com.plovdev.pornviewer.ui.components.PornTabPane;
import com.plovdev.pornviewer.ui.components.pluginselector.PluginSelectorCombobox;
import com.plovdev.pornviewer.ui.components.pluginselector.PluginSelectorItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainLayoutController {
    private static final Logger log = LoggerFactory.getLogger(MainLayoutController.class);

    public MainLayoutController() {
    }

    @FXML
    private PornTabPane pornTabPane;

    @FXML
    private PluginSelectorCombobox pluginSelector;

    @FXML
    public void initialize() {
        GlobalEventManager.registerListener(pornTabPane.getController());
        pornTabPane.init();
        log.info("Main app layout has been loaded successfully");
    }

    public void handlePluginSettings() {
        Platform.runLater(() -> {
            PluginSelectorItem selectorItem = pluginSelector.getSelectionModel().getSelectedItem();
            if (selectorItem instanceof PluginSelectorItem.PluginItem(PluginInfo info)) {
                PluginView.showDialog(info);
            }
        });
    }
}