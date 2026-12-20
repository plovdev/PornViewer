package com.plovdev.pornviewer.ui.tools;

import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.http.PornClient;
import com.plovdev.pornviewer.http.PornClientImpl;

import java.net.Proxy;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class PornClientHolder {
    private static final AtomicReference<PornClient> pornClientRef = new AtomicReference<>(new PornClientImpl());

    private PornClientHolder() {
        throw new UnsupportedOperationException();
    }

    static {
        Globals.addShutdownHook(() -> {
            PornClient client = pornClientRef.get();
            client.close();
        });
    }

    public static void setPornClient(PornClient client) {
        Objects.requireNonNull(client);
        PornClient oldClient = pornClientRef.getAndSet(client);

        if (oldClient != client) {
            client.setProxy(oldClient.getProxy());
            Globals.executeVirtual(oldClient::close);
        }
    }

    public static void setProxy(Proxy proxy) {
        pornClientRef.get().setProxy(proxy);
    }

    public static PornClient getPornClient() {
        return pornClientRef.get();
    }
}