package com.plovdev.pornviewer.init;

public interface AppInitializer {
    InitType getInitType();
    void initialize();

    default void cleanup() {
    }
}