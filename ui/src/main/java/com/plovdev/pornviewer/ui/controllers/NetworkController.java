package com.plovdev.pornviewer.ui.controllers;

import com.plovdev.pornviewer.core.events.BasicChannelEvent;
import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.system.events.InternetChangedEvent;
import com.plovdev.pornviewer.system.network.InternetConnectionChecker;
import com.plovdev.pornviewer.ui.tools.PornClientHolder;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.jspecify.annotations.NonNull;
import org.plovdev.eda.reflect.Subscribe;

public class NetworkController {
    private final ToggleGroup networkGroup;
    private final ToggleButton direct;
    private final ToggleButton proxy;
    private final Circle status;

    public NetworkController(@NonNull ToggleGroup networkGroup, ToggleButton direct, ToggleButton proxy, Circle status) {
        this.networkGroup = networkGroup;
        this.direct = direct;
        this.proxy = proxy;
        this.status = status;
    }

    public void init() {
        networkGroup.selectedToggleProperty().addListener((_, oldTg, newTg) -> {
            if (newTg == null) {
                oldTg.setSelected(true);
                return;
            }

            if (newTg == direct) {
                PornClientHolder.setProxy(null); // NO_PROXY
            } else if (newTg == proxy) {
                // PornClientHolder.setProxy(AppSetings.getProxy());
            }
        });


        updateStatus(InternetConnectionChecker.pingInternet());
    }

    @Subscribe(channel = InternetChangedEvent.CHANNEL)
    void onInternetChanged(@NonNull InternetChangedEvent event) {
        updateStatus(event.isHasInternet());
        if (event.isHasInternet()) {
            GlobalEventManager.broadcastEvent(new BasicChannelEvent("app.content.status"));
        }
    }

    private void updateStatus(boolean hasInternet) {
        if (hasInternet) {
            status.setFill(Color.GREENYELLOW);
        } else {
            status.setFill(Color.RED);
        }
    }
}