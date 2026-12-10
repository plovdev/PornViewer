#pragma once

#include <stddef.h>
#include <stdint.h>

#if defined(_WIN32) || defined(__CYGWIN__)
    #ifdef PVIMAGE_BUILD
        #define PVIMAGE_API __declspec(dllexport)
    #else
        #define PVIMAGE_API __declspec(dllimport)
    #endif
#else
    #define PVIMAGE_API __attribute__((visibility("default")))
#endif

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Декодирует изображение любого поддерживаемого формата (WebP, AVIF, PNG, JPEG, GIF и др.)
 * из буфера в памяти и возвращает плоский массив пикселей в формате BGRA32 (8 бит на канал).
 *
 * @param data       указатель на сырые байты файла изображения
 * @param size       размер входного буфера в байтах
 * @param target_w   целевая ширина (0 или <= 0 — оставить оригинальную)
 * @param target_h   целевая высота (0 или <= 0 — оставить оригинальную)
 * @param out_w      [out] итоговая ширина декодированного изображения
 * @param out_h      [out] итоговая высота декодированного изображения
 * @param out_size   [out] размер возвращаемого буфера пикселей в байтах (out_w * out_h * 4)
 * @return           указатель на выделенный буфер пикселей BGRA32 или NULL при ошибке
 */
PVIMAGE_API uint8_t* pv_decode_image(
    const uint8_t* data,
    size_t size,
    int32_t target_w,
    int32_t target_h,
    int32_t* out_w,
    int32_t* out_h,
    size_t* out_size
);

/**
 * Возвращает текст последней ошибки декодирования в текущем потоке (или пустую строку).
 */
PVIMAGE_API const char* pv_get_last_error(void);

/**
 * Освобождает буфер пикселей, выделенный функцией pv_decode_image.
 */
PVIMAGE_API void pv_free_buffer(void* ptr);

#ifdef __cplusplus
}
#endif