package com.plovdev.pornviewer.init;

import com.plovdev.pornviewer.pvvasupport.loading.PVVALoaderManager;
import org.plovdev.pvva.plugins.PVVAHostProviderManager;

public class CommonInitializer implements AppInitializer {
    @Override
    public InitType getInitType() {
        return InitType.INIT_COMMON;
    }

    @Override
    public void initialize() {
        PVVAHostProviderManager.setPluginsProvider(PVVALoaderManager::getCachedPlugin);
    }
}