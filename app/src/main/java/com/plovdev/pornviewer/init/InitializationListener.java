package com.plovdev.pornviewer.init;

@FunctionalInterface
public interface InitializationListener {
    void onInit(InitType result, int value);
}