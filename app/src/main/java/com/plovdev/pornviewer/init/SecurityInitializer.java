package com.plovdev.pornviewer.init;

import com.plovdev.pornviewer.security.PVSecurityManager;

public class SecurityInitializer implements AppInitializer {
    private final byte[] pin;

    public SecurityInitializer(byte[] pin) {
        this.pin = pin;
    }

    @Override
    public InitType getInitType() {
        return InitType.INIT_SECURITY;
    }

    @Override
    public void initialize() {
        PVSecurityManager.init(pin);
    }
}