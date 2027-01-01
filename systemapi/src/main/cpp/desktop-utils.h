#pragma once

#if defined(_WIN32) || defined(__CYGWIN__)
    #ifdef DESKTOP_API_BUILD
        #define DESKTOP_API __declspec(dllexport)
    #else
        #define DESKTOP_API __declspec(dllimport)
    #endif
#else
    #define DESKTOP_API __attribute__((visibility("default")))
#endif

#ifdef __cplusplus
extern "C" {
#endif
DESKTOP_API int32_t openURI(const uint8_t* uri, size_t uriSize);

DESKTOP_API void share(const uint8_t* link, size_t linkSize);
#ifdef __cplusplus
}
#endif