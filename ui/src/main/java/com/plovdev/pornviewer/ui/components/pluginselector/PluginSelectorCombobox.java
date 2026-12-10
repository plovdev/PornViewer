package com.plovdev.pornviewer.ui.components.pluginselector;

import com.plovdev.pornviewer.core.models.adapter.PluginInfo;
import com.plovdev.pornviewer.ui.components.dialogs.FileChooserDialog;
import javafx.application.Platform;
import javafx.scene.control.ComboBox;

import java.io.File;

public class PluginSelectorCombobox extends ComboBox<PluginSelectorItem> {
    private final PluginSelectorController controller;

    public PluginSelectorCombobox() {
        super();
        getStyleClass().add("plugins-selector");
        setPromptText("Выберите плагин");
        setPrefWidth(170);

        setCellFactory(_ -> new PluginSelectorListCell());
        setButtonCell(new PluginSelectorListCell());
        getItems().addAll(new PluginSelectorItem.SeparatorItem(), new PluginSelectorItem.ImportAction());
        setupListener();

        controller = new PluginSelectorControllerImpl(this);
        controller.init();
    }

    private void setupListener() {
        getSelectionModel().selectedItemProperty().addListener((p1, old, newVal) -> {
            switch (newVal) {
                case PluginSelectorItem.ImportAction() -> {
                    File plugin = FileChooserDialog.selectPvva(getScene().getWindow());
                    if (plugin != null && plugin.isFile()) {
                        disable();
                        controller.onPluginImport(plugin.toPath(), old);
                    } else {
                        select(old);
                    }
                }
                case PluginSelectorItem.PluginItem(PluginInfo info) -> controller.onAdapterSelected(info);
                case null, default -> {
                    /* NO-OP */
                }
            }
        });
    }

    void select(PluginSelectorItem item) {
        Platform.runLater(() -> {
            if (item == null) {
                getSelectionModel().clearSelection();
            } else {
                getSelectionModel().select(item);
            }
        });
    }

    void addItem(PluginInfo pluginInfo) {
        Platform.runLater(() -> {
            PluginSelectorItem item = new PluginSelectorItem.PluginItem(pluginInfo);
            if (!getItems().contains(item)) {
                getItems().addFirst(item);
            }
        });
    }

    void addAndSelectFirst(PluginSelectorItem item) {
        if (item instanceof PluginSelectorItem.PluginItem) {
            Platform.runLater(() -> {
                if (!getItems().contains(item)) {
                    getItems().addFirst(item);
                }
                getSelectionModel().select(item);
            });
        }
    }

    void disable() {
        Platform.runLater(() -> setDisable(true));
    }

    void enable() {
        Platform.runLater(() -> setDisable(false));
    }

    void removeById(String pluginId) {
        Platform.runLater(() -> getItems().removeIf(item -> {
            if (item instanceof PluginSelectorItem.PluginItem(PluginInfo info)) {
                return info.systemPluginId().equals(pluginId);
            }
            return false;
        }));
    }
}