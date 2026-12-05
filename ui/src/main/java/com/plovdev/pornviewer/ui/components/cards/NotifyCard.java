package com.plovdev.pornviewer.ui.components.cards;

import com.plovdev.pornviewer.ui.notifies.Notify;
import com.plovdev.pornviewer.ui.tools.ComponentController;
import com.plovdev.pornviewer.ui.tools.ComponentLoader;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class NotifyCard extends StackPane implements ComponentController {
    private final Notify notify;

    @FXML
    private Region typeIndicator;

    @FXML
    private Label headerLabel;

    @FXML
    private Label messageLabel;

    public NotifyCard(Notify notify) {
        this.notify = notify;
        ComponentLoader.loadComponent("NotifyCard", this, this);
    }

    @FXML
    public void initialize() {
        headerLabel.setText(notify.header());
        messageLabel.setText(notify.message());

        String cssClass = switch (notify.type()) {
            case ALERT -> "notify-alert";
            case WARN -> "notify-warn";
            case ERROR -> "notify-error";
        };

        getStyleClass().add(cssClass);
        typeIndicator.getStyleClass().add(cssClass);

        Runnable onClick = notify.onClick();
        if (onClick != null) {
            setOnMouseClicked(a -> {
                if (a.isPrimaryButtonDown()) {
                    onClick.run();
                }
            });
        }
    }
}