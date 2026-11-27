package com.plovdev.pornviewer.init;

import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.server.PornViewerServer;

public class ServerInitializer implements AppInitializer {
    @Override
    public InitType getInitType() {
        return InitType.INIT_SERVER;
    }

    @Override
    public void initialize() {
        PornViewerServer server = PornViewerServer.getInstance();
        server.startServer();
        Globals.addShutdownHook(server::stopServer);
    }
}