package com.plovdev.pornviewer.init;

import com.plovdev.pornviewer.database.SecureDB;

public class DatabaseInitializer implements AppInitializer {
    @Override
    public InitType getInitType() {
        return InitType.INIT_DATABASE;
    }

    @Override
    public void initialize() {
        SecureDB.init();
    }

    @Override
    public void cleanup() {
        SecureDB.cleanup();
    }
}