#ifndef NET_MONITOR_H
#define NET_MONITOR_H

#include <stdbool.h>

#if defined(_WIN32) || defined(__CYGWIN__)
    #ifdef NET_MONITOR_EXPORTS
        #define NET_MONITOR_API __declspec(dllexport)
    #else
        #define NET_MONITOR_API __declspec(dllimport)
    #endif
#else
    #define NET_MONITOR_API __attribute__((visibility("default")))
#endif

#ifdef __cplusplus
extern "C" {
#endif

typedef void (*NetStatusCallback)(bool has_interface);

NET_MONITOR_API bool net_monitor_init();
NET_MONITOR_API void net_monitor_register_listener(NetStatusCallback callback);
NET_MONITOR_API void net_monitor_cleanup();

#ifdef __cplusplus
}
#endif

#endif // NET_MONITOR_H