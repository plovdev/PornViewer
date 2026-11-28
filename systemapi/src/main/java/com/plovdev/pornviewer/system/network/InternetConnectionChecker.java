package com.plovdev.pornviewer.system.network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public final class InternetConnectionChecker {
    private static final InetSocketAddress PRIMARY_DNS = new InetSocketAddress("8.8.8.8", 53);
    private static final InetSocketAddress SECONDARY_DNS = new InetSocketAddress("8.8.4.4", 53);

    private InternetConnectionChecker() {
        throw new UnsupportedOperationException();
    }

    public static boolean pingInternet() {
        return hasInternet(PRIMARY_DNS) || hasInternet(SECONDARY_DNS);
    }

    private static boolean hasInternet(InetSocketAddress address) {
        try (Socket socket = new Socket()) {
            socket.connect(address, 1000);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}