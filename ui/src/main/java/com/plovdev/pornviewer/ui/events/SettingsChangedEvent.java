package com.plovdev.pornviewer.ui.events;

import org.plovdev.eda.ChannelEvent;

public class SettingsChangedEvent extends ChannelEvent {
    public static final String CHANNEL = "app.settings.changed";
    public enum SettingsType {
        LANGUAGE
    }

    private SettingsType type;
    private String value;

    public SettingsChangedEvent(SettingsType type, String value) {
        super(CHANNEL);
        this.type = type;
        this.value = value;
    }

    public SettingsType getType() {
        return type;
    }

    public void setType(SettingsType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}