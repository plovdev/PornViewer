package com.plovdev.pornviewer.ui.events;

import com.plovdev.pornviewer.ui.notifies.Notify;
import org.plovdev.eda.ChannelEvent;

public class NotifyChangedEvent extends ChannelEvent {
    public static final String CHANNEL = "ui.notifies.states";
    private Notify notify;

    public NotifyChangedEvent(Notify notify) {
        super(CHANNEL);
        this.notify = notify;
    }

    public Notify getNotify() {
        return notify;
    }

    public void setNotify(Notify notify) {
        this.notify = notify;
    }
}