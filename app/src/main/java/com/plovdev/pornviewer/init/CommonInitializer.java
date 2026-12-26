package com.plovdev.pornviewer.init;

import com.plovdev.pornviewer.core.http.InternalHttpClient;
import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.pvvasupport.loading.PVVALoaderManager;
import com.plovdev.pornviewer.system.SystemApi;
import com.plovdev.pornviewer.system.network.NetworkManager;
import org.plovdev.pvva.plugins.PVVAHostProviderManager;

public class CommonInitializer implements AppInitializer {
    @Override
    public InitType getInitType() {
        return InitType.INIT_COMMON;
    }

    @Override
    public void initialize() {
        SystemApi.init();
        NetworkManager.init();
        PVVAHostProviderManager.setPluginsProvider(PVVALoaderManager::getCachedPlugin);
    }

    @Override
    public void cleanup() {
        NetworkManager.cleanup();
        InternalHttpClient.cleanup();
        Globals.cleanup();
    }
}