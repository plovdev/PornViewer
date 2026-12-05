package com.plovdev.pornviewer.ui.controllers;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.ui.components.cards.NotifyCard;
import com.plovdev.pornviewer.ui.events.NotifyChangedEvent;
import com.plovdev.pornviewer.ui.notifies.Notify;
import com.plovdev.pornviewer.ui.notifies.NotifyCellFactory;
import com.plovdev.pornviewer.ui.tools.ComponentController;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.jspecify.annotations.NonNull;
import org.plovdev.eda.reflect.Subscribe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NotifyPaneController implements ComponentController {
    private static final Logger log = LoggerFactory.getLogger(NotifyPaneController.class);
    private boolean isOpen = false;
    private VBox toastContainer;

    public void setToastContainer(VBox toastContainer) {
        this.toastContainer = toastContainer;
    }

    @FXML
    private VBox root;

    @FXML
    private TextField searchField;

    @FXML
    private ListView<Notify> notifyListView;

    @FXML
    public void initialize() {
        notifyListView.setCellFactory(new NotifyCellFactory());
        GlobalEventManager.registerListener(this);
    }

    @Subscribe(channel = NotifyChangedEvent.CHANNEL)
    void onNotify(@NonNull NotifyChangedEvent event) {
        Notify notify = event.getNotify();
        log.info("Notify: {}", notify);
        Platform.runLater(() -> {
            notifyListView.getItems().addFirst(notify);
            if (!isOpen) {
                while (toastContainer.getChildren().size() > 5) {
                    toastContainer.getChildren().removeLast();
                }
                animNotify(new NotifyCard(notify), notify);
            }
        });
    }

    private void animNotify(@NonNull NotifyCard notifyCard, Notify notify) {
        notifyCard.setOpacity(0);
        notifyCard.setTranslateX(40);
        toastContainer.getChildren().addFirst(notifyCard);

        TranslateTransition slideIn = new TranslateTransition(Duration.millis(220), notifyCard);
        slideIn.setInterpolator(Interpolator.EASE_OUT);
        slideIn.setToX(0);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(220), notifyCard);
        fadeIn.setToValue(1.0);

        ParallelTransition showAnim = new ParallelTransition(slideIn, fadeIn);
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(250), notifyCard);
        slideOut.setInterpolator(Interpolator.EASE_IN);
        slideOut.setToX(60);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(250), notifyCard);
        fadeOut.setToValue(0.0);
        ParallelTransition hideAnim = new ParallelTransition(slideOut, fadeOut);
        hideAnim.setOnFinished(e -> toastContainer.getChildren().remove(notifyCard));

        PauseTransition delay = new PauseTransition(Duration.seconds(5));
        delay.setOnFinished(e -> hideAnim.play());

        showAnim.setOnFinished(e -> delay.play());
        showAnim.play();

        notifyCard.setOnMouseClicked(e -> {
            showAnim.stop();
            delay.stop();
            if (hideAnim.getStatus() != Animation.Status.RUNNING) {
                hideAnim.play();
            }
            if (notify.onClick() != null) {
                notify.onClick().run();
            }
        });
    }

    public void toggle() {
        TranslateTransition transition = new TranslateTransition(Duration.millis(200), root);
        transition.setInterpolator(Interpolator.EASE_IN);

        transition.setToX(isOpen ? root.getPrefWidth() : 0);
        transition.play();

        isOpen = !isOpen;
    }
}