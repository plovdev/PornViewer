cmake_minimum_required(VERSION 3.24)
project(pornviewer LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

include(FetchContent)

set(SDL_STATIC ON CACHE BOOL "" FORCE)
set(SDL_SHARED OFF CACHE BOOL "" FORCE)
set(SDL_TEST_LIBRARY OFF CACHE BOOL "" FORCE)
set(SDL_LIBC ON CACHE BOOL "" FORCE)

set(SDL_AUDIO OFF CACHE BOOL "" FORCE)
set(SDL_VIDEO OFF CACHE BOOL "" FORCE)
set(SDL_RENDER OFF CACHE BOOL "" FORCE)
set(SDL_CAMERA OFF CACHE BOOL "" FORCE)
set(SDL_JOYSTICK OFF CACHE BOOL "" FORCE)
set(SDL_HAPTIC OFF CACHE BOOL "" FORCE)
set(SDL_HIDAPI OFF CACHE BOOL "" FORCE)
set(SDL_POWER OFF CACHE BOOL "" FORCE)
set(SDL_SENSOR OFF CACHE BOOL "" FORCE)
set(SDL_DIALOG OFF CACHE BOOL "" FORCE)
set(SDL_GPU OFF CACHE BOOL "" FORCE)
set(SDL_TRAY OFF CACHE BOOL "" FORCE)
set(SDL_DYNAPI OFF CACHE BOOL "" FORCE)

set(SDL_EVENTS OFF CACHE BOOL "" FORCE)
set(SDL_TIMERS OFF CACHE BOOL "" FORCE)
set(SDL_THREADS OFF CACHE BOOL "" FORCE)
set(SDL_FILESYSTEM OFF CACHE BOOL "" FORCE)
set(SDL_LOCALE OFF CACHE BOOL "" FORCE)
set(SDL_MISC OFF CACHE BOOL "" FORCE)
set(SDL_CPUINFO OFF CACHE BOOL "" FORCE)
set(SDL_ATOMIC OFF CACHE BOOL "" FORCE)
set(SDL_ASSEMBLY OFF CACHE BOOL "" FORCE)
set(SDL_DBUS OFF CACHE BOOL "" FORCE)
set(SDL_IBUS OFF CACHE BOOL "" FORCE)

FetchContent_Declare(
    SDL3
    GIT_REPOSITORY https://github.com/libsdl-org/SDL
    GIT_TAG        release-3.4.18
    GIT_SHALLOW    TRUE
)

set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(SDLIMAGE_VENDORED ON CACHE BOOL "" FORCE)
set(SDLIMAGE_SAMPLES OFF CACHE BOOL "" FORCE)
set(SDLIMAGE_TESTS OFF CACHE BOOL "" FORCE)
set(SDLIMAGE_AVIF OFF CACHE BOOL "" FORCE)
set(SDLIMAGE_JXL OFF CACHE BOOL "" FORCE)
set(SDLIMAGE_TIF OFF CACHE BOOL "" FORCE)
set(SDLIMAGE_WEBP ON CACHE BOOL "" FORCE)
set(SDLIMAGE_PNG ON CACHE BOOL "" FORCE)
set(SDLIMAGE_JPG ON CACHE BOOL "" FORCE)

set(SDLIMAGE_WEBP_SHARED OFF CACHE BOOL "" FORCE)
set(FETCHCONTENT_QUIET OFF)

FetchContent_Declare(
    SDL3_image
    GIT_REPOSITORY https://github.com/libsdl-org/SDL_image
    GIT_TAG        release-3.2.4
    GIT_SHALLOW    TRUE
    GIT_SUBMODULES "external/libwebp"
)

FetchContent_MakeAvailable(SDL3 SDL3_image)

if(APPLE)
    get_target_property(SDL3_LIBS SDL3-static INTERFACE_LINK_LIBRARIES)
    if(SDL3_LIBS)
        list(FILTER SDL3_LIBS EXCLUDE REGEX "UniformTypeIdentifiers")
        set_target_properties(SDL3-static PROPERTIES INTERFACE_LINK_LIBRARIES "${SDL3_LIBS}")
    endif()
endif()

add_library(pornviewer SHARED desktop-utils.h network.h pvif.h pvif.cpp)

include(CheckIPOSupported)
check_ipo_supported(RESULT ipo_supported)
if(ipo_supported)
    set_property(TARGET pornviewer PROPERTY INTERPROCEDURAL_OPTIMIZATION_RELEASE TRUE)
endif()

if(APPLE)
    target_link_options(pornviewer PRIVATE -Wl,-dead_strip -Wl,-x)
elseif(UNIX)
    target_compile_options(pornviewer PRIVATE -ffunction-sections -fdata-sections)
    target_link_options(pornviewer PRIVATE -Wl,--gc-sections -Wl,--strip-all)
elseif(MINGW)
    target_compile_options(pornviewer PRIVATE -ffunction-sections -fdata-sections)
    target_link_options(pornviewer PRIVATE -Wl,--gc-sections -Wl,--strip-all)
endif()

target_compile_definitions(pornviewer PRIVATE PVIMAGE_BUILD NET_MONITOR_EXPORTS)
target_include_directories(pornviewer PUBLIC ${CMAKE_CURRENT_SOURCE_DIR})

target_link_libraries(pornviewer PRIVATE
    SDL3_image::SDL3_image-static
    SDL3::SDL3-static
)

if(APPLE)
    target_sources(pornviewer PRIVATE mac/network-mac.cpp mac/desktop-utils-mac.cpp)
    target_compile_options(pornviewer PRIVATE -fblocks)
    target_link_libraries(pornviewer PRIVATE "-framework Network")
endif()

if(WIN32)
    target_sources(pornviewer PRIVATE win/network-win.cpp win/desktop-utils-win.cpp)
    target_link_libraries(pornviewer PRIVATE iphlpapi ws2_32)
endif()

if(MINGW)
    target_link_options(pornviewer PRIVATE -static-libgcc -static-libstdc++)
endif()

set(NATIVE_LIBS_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../resources/native-libs")

add_custom_command(TARGET pornviewer POST_BUILD
    COMMAND ${CMAKE_COMMAND} -E make_directory "${NATIVE_LIBS_DIR}"
    COMMAND ${CMAKE_COMMAND} -E copy_if_different "$<TARGET_FILE:pornviewer>" "${NATIVE_LIBS_DIR}"
)