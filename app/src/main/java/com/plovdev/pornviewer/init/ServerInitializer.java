package com.plovdev.pornviewer.init;

import com.plovdev.pornviewer.server.PornViewerServer;

public class ServerInitializer implements AppInitializer {
    private final PornViewerServer server = PornViewerServer.getInstance();

    @Override
    public InitType getInitType() {
        return InitType.INIT_SERVER;
    }

    @Override
    public void initialize() {
        server.startServer();
    }

    @Override
    public void cleanup() {
        server.stopServer();
    }
}