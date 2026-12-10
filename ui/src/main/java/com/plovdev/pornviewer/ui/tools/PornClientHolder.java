package com.plovdev.pornviewer.ui.tools;

import com.plovdev.pornviewer.http.PornClient;
import com.plovdev.pornviewer.http.PornClientImpl;

import java.util.concurrent.atomic.AtomicReference;

public final class PornClientHolder {
    private static final AtomicReference<PornClient> pornClientRef = new AtomicReference<>(new PornClientImpl());

    private PornClientHolder() {
        throw new UnsupportedOperationException();
    }

    public static void setPornClient(PornClient client) {
        pornClientRef.set(client);
    }

    public static PornClient getPornClient() {
        return pornClientRef.get();
    }
}