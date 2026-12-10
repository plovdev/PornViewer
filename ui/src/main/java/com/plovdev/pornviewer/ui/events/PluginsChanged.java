package com.plovdev.pornviewer.ui.events;

import org.plovdev.eda.ChannelEvent;

public class PluginsChanged extends ChannelEvent {
    public static final String CHANNEL = "pvva.plugins.changed";
    private final String pluginId;
    private final Action action;

    public enum Action {
        ADD, DELETE
    }

    public PluginsChanged(String pluginId, Action action) {
        super(CHANNEL);
        this.pluginId = pluginId;
        this.action = action;
    }

    public String getPluginId() {
        return pluginId;
    }

    public Action getAction() {
        return action;
    }
}