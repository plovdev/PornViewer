package com.plovdev.pornviewer.ui.components.pluginselector;

import javafx.scene.control.ListCell;
import javafx.scene.control.Separator;

public class PluginSelectorListCell extends ListCell<PluginSelectorItem> {
    private final Separator separator = new Separator();

    public PluginSelectorListCell() {
        separator.setPrefWidth(150);
    }

    @Override
    protected void updateItem(PluginSelectorItem item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
            setGraphic(null);
            setDisable(false);
            return;
        }

        if (getListView() == null) {
            setText("Выберите плагин");
            setGraphic(null);
            return;
        }

        switch (item) {
            case PluginSelectorItem.PluginItem(var info) -> {
                setText(info.pluginId());
                setGraphic(null);
                setDisable(false);
            }
            case PluginSelectorItem.SeparatorItem() -> {
                setText(null);
                setGraphic(separator);
                setDisable(true);
            }
            case PluginSelectorItem.ImportAction() -> {
                setText("Импортировать плагин");
                setGraphic(null);
                setDisable(false);
            }
        }
    }
}