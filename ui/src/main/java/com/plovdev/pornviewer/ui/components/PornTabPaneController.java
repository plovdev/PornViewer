package com.plovdev.pornviewer.ui.components;

import com.plovdev.pornviewer.core.errorapi.ErrorPusher;
import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.http.PornClient;
import com.plovdev.pornviewer.http.PornClientImpl;
import com.plovdev.pornviewer.ui.components.cards.ModelCard;
import com.plovdev.pornviewer.ui.components.cards.VideoCard;
import com.plovdev.pornviewer.ui.events.ParseCommand;
import com.plovdev.pornviewer.ui.events.PluginAdapterChanged;
import com.plovdev.pornviewer.ui.tools.ComponentController;
import com.plovdev.pornviewer.ui.tools.cardsvisitors.TabCardsVisitor;
import javafx.scene.Node;
import org.jspecify.annotations.NonNull;
import org.plovdev.eda.reflect.Subscribe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public class PornTabPaneController implements ComponentController {
    private static final Logger log = LoggerFactory.getLogger(PornTabPaneController.class);
    private final ExecutorService loadingExecutor = Executors.newFixedThreadPool(4); // TODO: creatie single common cleanup system

    private final AtomicReference<PornClient> pornClientRef = new AtomicReference<>(new PornClientImpl());
    private final PornTabPane tabPane;

    public PornTabPaneController(PornTabPane tabPane) {
        this.tabPane = tabPane;
    }

    private PornTab homeTab;
    private PornTab modelsTab;

    void initialize(PornTab home, PornTab models) {
        this.homeTab = home;
        this.modelsTab = models;

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab instanceof PornTab pornTab && pornTab.isDirty()) {
                refreshTab(pornTab);
            }
        });

        refreshTab(homeTab);
    }

    @Subscribe(channel = PluginAdapterChanged.CHANNEL)
    void onPluginChanged(PluginAdapterChanged changed) {
        pornClientRef.set(new PornClientImpl()); // Update client plugin
        homeTab.setDirty(true);
        modelsTab.setDirty(true);
        if (tabPane.getSelectionModel().getSelectedItem() instanceof PornTab selected && selected.isDirty()) {
            refreshTab(selected);
        }
    }

    @Subscribe(channel = ParseCommand.CHANNEL)
    void onParseCommand(ParseCommand command) {
        PornClient client = pornClientRef.get();
        if (client == null) {
            return;
        }

        loadingExecutor.execute(() -> {
            try {
                switch (command.getTabType()) {
                    case HOME -> {
                        TabCardsVisitor<Node> cardsVisitor = tabPane.homeCardsVisitor();
                        cardsVisitor.clear();
                        client.requestMainPage(command.getPage()).forEach(videoInfo -> cardsVisitor.addCard(new VideoCard(videoInfo)));
                    }
                    case MODELS -> {
                        TabCardsVisitor<Node> cardsVisitor = tabPane.modelsCardsVisitor();
                        cardsVisitor.clear();
                        client.requestModelsPage(command.getPage()).forEach(info -> cardsVisitor.addCard(new ModelCard(info)));
                    }
                }
            } catch (UnsupportedOperationException e) {
                ErrorPusher.alert("Plugin don't support method " + command.getTabType(), e);
            }
        });
    }

    void refreshTab(@NonNull PornTab tab) {
        tab.setDirty(false);
        GlobalEventManager.broadcastEvent(new ParseCommand(tab.getTabType(), 0));
    }
}