package com.plovdev.pornviewer.ui.components;

import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

public class CardsFlowPane extends StackPane {
    private final FlowPane flowPane = new FlowPane(50, 50);
    private final Label emptyLabel = new Label("Нет Элементов");

    public CardsFlowPane() {
        flowPane.getStyleClass().add("main-pane-content");
        emptyLabel.getStyleClass().add("no-elements-label");
        flowPane.setAlignment(Pos.TOP_CENTER);
        flowPane.setPadding(new Insets(10, 10, 50, 10));
        emptyLabel.setMouseTransparent(true);
        emptyLabel.visibleProperty().bind(Bindings.isEmpty(flowPane.getChildren()));

        super.getChildren().addAll(flowPane, emptyLabel);
    }

    public ObservableList<Node> getCards() {
        return flowPane.getChildren();
    }
}