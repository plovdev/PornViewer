package com.plovdev.pornviewer.system.events;

import org.plovdev.eda.ChannelEvent;

public class InternetChangedEvent extends ChannelEvent {
    public static final String CHANNEL = "system.internet.changed";
    private boolean hasInternet;

    public InternetChangedEvent(boolean hi) {
        super(CHANNEL);
        this.hasInternet = hi;
    }

    public boolean isHasInternet() {
        return hasInternet;
    }

    public void setHasInternet(boolean hasInternet) {
        this.hasInternet = hasInternet;
    }

    @Override
    public String toString() {
        return "Internet status: " + hasInternet;
    }
}