package com.plovdev.pornviewer.ui.notifies;

import com.plovdev.pornviewer.ui.components.cards.NotifyCard;
import javafx.geometry.Insets;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.Callback;

public class NotifyCellFactory implements Callback<ListView<Notify>, ListCell<Notify>> {
    @Override
    public ListCell<Notify> call(ListView<Notify> param) {
        return new ListCell<>() {
            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setPadding(new Insets(4, 0, 4, 0));
                getStyleClass().add("notify-list-cell");
            }

            @Override
            protected void updateItem(Notify notify, boolean isEmpty) {
                if (isEmpty || notify == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    NotifyCard card = new NotifyCard(notify);
                    card.prefWidthProperty().bind(param.widthProperty().subtract(16));
                    card.maxWidthProperty().bind(param.widthProperty().subtract(16));
                    setGraphic(card);
                }
            }
        };
    }
}