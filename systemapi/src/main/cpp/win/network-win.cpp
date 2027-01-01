#define NET_MONITOR_EXPORTS
#include "../network.h"

#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif

#include <winsock2.h>
#include <ws2tcpip.h>
#include <iphlpapi.h>
#include <atomic>
#include <mutex>

#pragma comment(lib, "iphlpapi.lib")
#pragma comment(lib, "ws2_32.lib")

namespace {
    HANDLE g_notify_handle = nullptr;
    std::atomic<NetStatusCallback> g_callback{nullptr};
    std::mutex g_mutex;
    bool g_initialized = false;
    bool g_started = false;

    bool check_has_active_interface() {
        PMIB_IF_TABLE2 table = nullptr;
        if (GetIfTable2(&table) != NO_ERROR || table == nullptr) {
            return false;
        }

        bool has_interface = false;
        for (ULONG i = 0; i < table->NumEntries; ++i) {
            const MIB_IF_ROW2& row = table->Table[i];

            if (row.OperStatus == IfOperStatusUp &&
                row.Type != IF_TYPE_SOFTWARE_LOOPBACK &&
                row.Type != IF_TYPE_TUNNEL &&
                row.InterfaceAndOperStatusFlags.FilterInterface == 0) {
                has_interface = true;
                break;
            }
        }

        FreeMibTable(table);
        return has_interface;
    }

    VOID NETIOAPI_API_ on_interface_change(
        PVOID /*callerContext*/,
        PMIB_IPINTERFACE_ROW /*row*/,
        MIB_NOTIFICATION_TYPE /*notificationType*/
    ) {
        NetStatusCallback cb = g_callback.load(std::memory_order_acquire);
        if (cb != nullptr) {
            cb(check_has_active_interface());
        }
    }
}

bool net_monitor_init() {
    std::lock_guard<std::mutex> lock(g_mutex);
    if (g_initialized) {
        return false;
    }

    DWORD status = NotifyIpInterfaceChange(
        AF_UNSPEC,
        on_interface_change,
        nullptr,
        FALSE,
        &g_notify_handle
    );

    if (status != NO_ERROR) {
        g_notify_handle = nullptr;
        return false;
    }

    g_initialized = true;
    return true;
}

void net_monitor_register_listener(NetStatusCallback callback) {
    std::lock_guard<std::mutex> lock(g_mutex);
    if (!g_initialized) {
        return;
    }

    g_callback.store(callback, std::memory_order_release);
    if (!g_started && callback != nullptr) {
        g_started = true;
        callback(check_has_active_interface());
    }
}

void net_monitor_cleanup() {
    g_callback.store(nullptr, std::memory_order_release);

    HANDLE handle_to_cancel = nullptr;
    {
        std::lock_guard<std::mutex> lock(g_mutex);
        handle_to_cancel = g_notify_handle;
        g_notify_handle = nullptr;
        g_initialized = false;
        g_started = false;
    }

    if (handle_to_cancel != nullptr) {
        CancelMibChangeNotify2(handle_to_cancel);
    }
}