package com.plovdev.pornviewer.ui.controllers;

import com.plovdev.pornviewer.core.models.porn.Country;
import com.plovdev.pornviewer.core.models.porn.ModelInfo;
import com.plovdev.pornviewer.ui.tools.ComponentController;
import com.plovdev.pornviewer.ui.tools.ImageLoader;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class ModelCardController implements ComponentController {
    private ModelInfo modelInfo;

    @FXML
    private StackPane mainContainer;
    @FXML
    private Canvas avatarImage;
    @FXML
    private HBox infoOverlay;
    @FXML
    private Label countryLabel;
    @FXML
    private Label videosLabel;
    @FXML
    private Hyperlink nameLink;

    public void setData(ModelInfo info) {
        this.modelInfo = info;
        setupUI();
    }

    private void setupUI() {
        nameLink.setText(modelInfo.name());
        videosLabel.setText("#" + modelInfo.videoCount());
        countryLabel.setText(Country.stringify(modelInfo.country()));
        ImageLoader.loadImageIntoCanvas(modelInfo.avatar(), avatarImage);
    }

    @FXML
    private void onNameClick() {
    }

    @FXML
    private void onMouseEntered() {
        infoOverlay.setVisible(true);
    }

    @FXML
    private void onMouseExited() {
        infoOverlay.setVisible(false);
    }
}