#pragma once

#include <cstdint>

struct SplashUpdate {
    int32_t value;
    int32_t msgSize;
    const char* message;
};

void initSplashScreen();
void runMainEventLoop();
void stopMainEventLoop();

extern "C" {
    __attribute__((visibility("default"))) void updateSplash(const SplashUpdate* data);
    __attribute__((visibility("default"))) void closeSplash();
}