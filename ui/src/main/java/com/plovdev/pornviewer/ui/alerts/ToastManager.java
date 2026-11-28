package com.plovdev.pornviewer.ui.alerts;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import org.jspecify.annotations.NonNull;

public final class ToastManager {
    private ToastManager() {
        throw new UnsupportedOperationException();
    }

    public static void showToast(Toast toast) {
        Platform.runLater(() -> Stage.getWindows().stream().filter(Window::isShowing).findFirst().ifPresent(window -> {
            Popup popup = new Popup();
            Label label = new Label(toast.text());

            StackPane pane = new StackPane(label);
            pane.getStyleClass().addAll("toast-notify", toast.styleClass());
            popup.getContent().setAll(pane);

            popup.setAutoFix(true);
            popup.setAutoHide(false);
            popup.setConsumeAutoHidingEvents(true);

            popup.show(window);
            popup.setX(window.getX() + window.getWidth() / 2 - pane.getWidth() / 2);
            popup.setY(window.getY() + window.getHeight() * 0.8);

            animToast(popup, pane, toast);
        }));
    }

    private static void animToast(@NonNull Popup popup, @NonNull StackPane pane, @NonNull Toast toast) {
        if (toast.playAnim()) {
            FadeTransition fadeIn = new FadeTransition(Duration.millis(toast.animDelay()), pane);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        }

        PauseTransition closePopup = new PauseTransition(Duration.millis(toast.toastTime()));
        closePopup.setOnFinished(a -> {
            if (toast.playAnim()) {
                FadeTransition fadeOut = new FadeTransition(Duration.millis(toast.animDelay()), pane);
                fadeOut.setFromValue(1.0);
                fadeOut.setToValue(0.0);
                fadeOut.setOnFinished(e -> popup.hide());
                fadeOut.play();
            } else {
                popup.hide();
            }
        });
        closePopup.play();
    }
}