#include "../network.h"
#include <Network/Network.h>
#include <atomic>

namespace {
    nw_path_monitor_t g_monitor = nullptr;
    dispatch_queue_t g_queue = nullptr;
    std::atomic<NetStatusCallback> g_callback{nullptr};
    bool g_started = false;
}

bool net_monitor_init() {
    if (g_monitor != nullptr) {
        return false;
    }

    g_monitor = nw_path_monitor_create();
    if (!g_monitor) {
        return false;
    }

    g_queue = dispatch_queue_create("com.app.net_monitor", DISPATCH_QUEUE_SERIAL);
    if (!g_queue) {
        nw_release(g_monitor);
        g_monitor = nullptr;
        return false;
    }

    nw_path_monitor_set_queue(g_monitor, g_queue);

    nw_path_monitor_set_update_handler(g_monitor, ^(nw_path_t path) {
        NetStatusCallback cb = g_callback.load(std::memory_order_acquire);
        if (cb != nullptr) {
            bool has_interface = (nw_path_get_status(path) == nw_path_status_satisfied);
            cb(has_interface);
        }
    });

    return true;
}

void net_monitor_register_listener(NetStatusCallback callback) {
    if (!g_monitor) {
        return;
    }

    g_callback.store(callback, std::memory_order_release);
    if (!g_started && callback != nullptr) {
        g_started = true;
        nw_path_monitor_start(g_monitor);
    }
}

void net_monitor_cleanup() {
    g_callback.store(nullptr, std::memory_order_release);

    if (g_monitor) {
        nw_path_monitor_cancel(g_monitor);
        nw_release(g_monitor);
        g_monitor = nullptr;
    }

    if (g_queue) {
        dispatch_release(g_queue);
        g_queue = nullptr;
    }

    g_started = false;
}