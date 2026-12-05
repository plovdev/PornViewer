package com.plovdev.pornviewer.ui.notifies;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.ui.events.NotifyChangedEvent;

public final class NotifyManager {
    public static void sendNotify(Notify notify) {
        GlobalEventManager.broadcastEvent(new NotifyChangedEvent(notify));
    }
}