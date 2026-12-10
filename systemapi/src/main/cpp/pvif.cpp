#include "pvif.h"

#include <SDL3/SDL.h>
#include <SDL3_image/SDL_image.h>

#include <cstdlib>
#include <cstring>
#include <string>

namespace {
    thread_local std::string g_last_error;

    void set_error_from_sdl() {
        const char* err = SDL_GetError();
        g_last_error = (err != nullptr && err[0] != '\0') ? err : "Unknown SDL error";
    }
}

extern "C" {

PVIMAGE_API uint8_t* pv_decode_image(
    const uint8_t* data,
    size_t size,
    int32_t target_w,
    int32_t target_h,
    int32_t* out_w,
    int32_t* out_h,
    size_t* out_size
) {
    g_last_error.clear();

    if (data == nullptr || size == 0 || out_w == nullptr || out_h == nullptr || out_size == nullptr) {
        g_last_error = "Invalid arguments passed to pv_decode_image";
        return nullptr;
    }

    SDL_IOStream* io = SDL_IOFromConstMem(data, size);
    if (io == nullptr) {
        set_error_from_sdl();
        return nullptr;
    }

    SDL_Surface* raw = IMG_Load_IO(io, true);
    if (raw == nullptr) {
        set_error_from_sdl();
        return nullptr;
    }

    SDL_Surface* bgra = SDL_ConvertSurface(raw, SDL_PIXELFORMAT_BGRA32);
    SDL_DestroySurface(raw);
    if (bgra == nullptr) {
        set_error_from_sdl();
        return nullptr;
    }

    if (target_w > 0 && target_h > 0 && (bgra->w != target_w || bgra->h != target_h)) {
        SDL_Surface* scaled = SDL_ScaleSurface(bgra, target_w, target_h, SDL_SCALEMODE_LINEAR);
        SDL_DestroySurface(bgra);
        if (scaled == nullptr) {
            set_error_from_sdl();
            return nullptr;
        }
        bgra = scaled;
    }

    const int32_t w = bgra->w;
    const int32_t h = bgra->h;
    const size_t row_bytes = static_cast<size_t>(w) * 4;
    const size_t total_bytes = row_bytes * static_cast<size_t>(h);

    auto* result = static_cast<uint8_t*>(std::malloc(total_bytes));
    if (result == nullptr) {
        SDL_DestroySurface(bgra);
        g_last_error = "Out of memory allocating pixel buffer";
        return nullptr;
    }

    const auto* src_pixels = static_cast<const uint8_t*>(bgra->pixels);
    for (int32_t y = 0; y < h; ++y) {
        std::memcpy(
            result + static_cast<size_t>(y) * row_bytes,
            src_pixels + static_cast<size_t>(y) * static_cast<size_t>(bgra->pitch),
            row_bytes
        );
    }

    SDL_DestroySurface(bgra);

    *out_w = w;
    *out_h = h;
    *out_size = total_bytes;

    return result;
}

PVIMAGE_API const char* pv_get_last_error(void) {
    return g_last_error.c_str();
}

PVIMAGE_API void pv_free_buffer(void* ptr) {
    if (ptr != nullptr) {
        std::free(ptr);
    }
}
}