#include <CoreFoundation/CoreFoundation.h>
#include <ApplicationServices/ApplicationServices.h>

#include "../desktop-utils.h"

int32_t openURI(const uint8_t* uri, size_t uriSize) {
    if (uri == nullptr || uriSize <= 0) {
        return -1;
    }

    CFURLRef url = CFURLCreateWithBytes(
        kCFAllocatorDefault,
        uri,
        static_cast<CFIndex>(uriSize),
        kCFStringEncodingUTF8,
        nullptr
    );

    if (url == nullptr) {
        return -1;
    }

    OSStatus status = LSOpenCFURLRef(url, nullptr);
    CFRelease(url);

    if (status == noErr) {
        return 0;
    } else {
        return static_cast<int32_t>(status);
    }
}

void share(const uint8_t* link, size_t linkSize) {
    // NO-OP
}