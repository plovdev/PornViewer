package com.plovdev.pornviewer.ui.controllers;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.core.models.adapter.PluginInfo;
import com.plovdev.pornviewer.ui.components.PluginView;
import com.plovdev.pornviewer.ui.components.PornTabPane;
import com.plovdev.pornviewer.ui.components.pluginselector.PluginSelectorCombobox;
import com.plovdev.pornviewer.ui.components.pluginselector.PluginSelectorItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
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
    private ToggleGroup networkGroup;

    @FXML
    private ToggleButton netDirect;

    @FXML
    private ToggleButton netProxy;

    @FXML
    private Circle netStatus;

    @FXML
    private VBox toastContainer;

    @FXML
    private NotifyPaneController notifyPaneController;

    @FXML
    public void initialize() {
        NetworkController networkController = new NetworkController(networkGroup, netDirect, netProxy, netStatus);
        networkController.init();
        GlobalEventManager.registerListener(networkController);
        GlobalEventManager.registerListener(pornTabPane.getController());
        pornTabPane.init();
        notifyPaneController.setToastContainer(toastContainer);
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

    public void handleToggleNotifies() {
        notifyPaneController.toggle();
    }
}