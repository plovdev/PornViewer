package com.plovdev.pornviewer.ui.controllers;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.core.models.adapter.PluginInfo;
import com.plovdev.pornviewer.ui.components.PluginView;
import com.plovdev.pornviewer.ui.events.PluginsChanged;
import com.plovdev.pornviewer.ui.tools.ComponentController;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.plovdev.pvva.utils.VersionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.util.Base64;

public class PluginViewController implements ComponentController {
    private static final Logger log = LoggerFactory.getLogger(PluginViewController.class);
    private final PluginView view;
    private final PluginInfo info;

    @FXML
    private ImageView iconView;
    @FXML
    private Label titleLabel;
    @FXML
    private Label versionLabel;
    @FXML
    private Label authorLabel;
    @FXML
    private TextArea descriptionArea;

    @FXML
    private Label pluginIdLabel;
    @FXML
    private Label developerIdLabel;
    @FXML
    private Label appVersionLabel;

    @FXML
    private HBox linksBox;
    @FXML
    private Hyperlink homepageLink;
    @FXML
    private Hyperlink authorLink;
    @FXML
    private Hyperlink licenseLink;

    public PluginViewController(@NonNull PluginView view, @NonNull PluginInfo info) {
        this.view = view;
        this.info = info;
    }

    @FXML
    private void initialize() {
        titleLabel.setText(info.title());
        versionLabel.setText("Версия " + info.version() + " (сборка " + info.buildId() + ")");
        descriptionArea.setText(info.description());

        pluginIdLabel.setText(info.pluginId());
        developerIdLabel.setText(info.developerId());
        appVersionLabel.setText(VersionUtils.intToVersion(info.minAppVersion()) + " – " + VersionUtils.intToVersion(info.maxAppVersion()));

        if (info.author() != null && !info.author().isBlank()) {
            authorLabel.setText("Автор: " + info.author());
        } else {
            hideNode(authorLabel);
        }

        boolean hasHomepage = setupLink(homepageLink, info.homepage());
        boolean hasAuthorPage = setupLink(authorLink, info.authorPage());
        boolean hasLicense = setupLink(licenseLink, info.license());

        if (!hasHomepage && !hasAuthorPage && !hasLicense) {
            hideNode(linksBox);
        }
        loadBase64Icon(info.imageString());
    }

    private void loadBase64Icon(@Nullable String imageString) {
        if (imageString == null || imageString.isBlank()) {
            hideNode(iconView);
            return;
        }

        try {
            String cleanBase64 = imageString.contains(",") ? imageString.substring(imageString.indexOf(',') + 1) : imageString;
            byte[] imageBytes = Base64.getMimeDecoder().decode(cleanBase64.trim());
            Image image = new Image(new ByteArrayInputStream(imageBytes));

            if (image.isError()) {
                hideNode(iconView);
            } else {
                iconView.setImage(image);
            }
        } catch (IllegalArgumentException e) {
            hideNode(iconView);
        }
    }

    private boolean setupLink(Hyperlink link, @Nullable URI uri) {
        if (uri == null) {
            hideNode(link);
            return false;
        }
        link.setOnAction(e -> openInBrowser(uri));
        return true;
    }

    private void openInBrowser(URI uri) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri);
            }
        } catch (Exception ignored) {
        }
    }

    private void hideNode(javafx.scene.@NonNull Node node) {
        node.setVisible(false);
        node.setManaged(false);
    }

    @FXML
    private void onCloseClick() {
        if (view.getScene() != null && view.getScene().getWindow() instanceof Stage stage) {
            stage.close();
        }
    }

    @FXML
    private void onDeleteClick() {
        String pluginId = info.systemPluginId();
        log.info("Deleting plugin {}", pluginId);
        GlobalEventManager.broadcastEvent(new PluginsChanged(pluginId, PluginsChanged.Action.DELETE));
        onCloseClick();
    }
}