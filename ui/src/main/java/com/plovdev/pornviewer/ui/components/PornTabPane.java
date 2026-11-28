package com.plovdev.pornviewer.ui.components;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.ui.events.ParseCommand;
import com.plovdev.pornviewer.ui.tools.ComponentController;
import com.plovdev.pornviewer.ui.tools.ComponentLoader;
import com.plovdev.pornviewer.ui.tools.cardsvisitors.TabCardsVisitor;
import com.plovdev.pornviewer.ui.tools.cardsvisitors.TabCardsVisitorImpl;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TabPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PornTabPane extends TabPane implements ComponentController {
    private static final Logger log = LoggerFactory.getLogger(PornTabPane.class);
    @FXML
    private CardsFlowPane homeContainer;
    @FXML
    private CardsScrollPane homeScrollPane;
    @FXML
    private PornTab homeTab;

    @FXML
    private CardsFlowPane modelsContainer;
    @FXML
    private CardsScrollPane modelsScrollPane;
    @FXML
    private PornTab modelsTab;

    @FXML
    private CardsFlowPane favoritesContainer;
    @FXML
    private PornTab favoritesTab;

    @FXML
    private CardsFlowPane downloadsContainer;
    @FXML
    private PornTab downloadsTab;

    private final PornTabPaneController controller;

    public PornTabPane() {
        ComponentLoader.loadComponent("PornTabPane", this, this);
        tabMinWidthProperty().bind(widthProperty().divide(4.5));
        tabMaxWidthProperty().bind(widthProperty().divide(4.5));

        controller = new PornTabPaneController(this);
    }

    @FXML
    public void initialize() {
        homeScrollPane.setOnPulledOf(() -> GlobalEventManager.broadcastEvent(new ParseCommand(ParseCommand.TabType.HOME)));
        modelsScrollPane.setOnPulledOf(() -> GlobalEventManager.broadcastEvent(new ParseCommand(ParseCommand.TabType.MODELS)));

        homeScrollPane.initialize();
        modelsScrollPane.initialize();
    }

    public void init() {
        controller.initialize(homeTab, modelsTab);
    }

    public PornTabPaneController getController() {
        return controller;
    }

    TabCardsVisitor<Node> homeCardsVisitor() {
        return new TabCardsVisitorImpl<>(homeContainer);
    }

    TabCardsVisitor<Node> modelsCardsVisitor() {
        return new TabCardsVisitorImpl<>(modelsContainer);
    }

    TabCardsVisitor<Node> favoritesCardsVisitor() {
        return new TabCardsVisitorImpl<>(favoritesContainer);
    }

    TabCardsVisitor<Node> downloadsCardsVisitor() {
        return new TabCardsVisitorImpl<>(downloadsContainer);
    }
}