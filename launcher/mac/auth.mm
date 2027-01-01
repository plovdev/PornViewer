#import <Cocoa/Cocoa.h>
#include <cstring>
#include <cstdlib>
#include "../auth.h"

static int32_t showDialog(uint8_t** outputText, int32_t* outputTextSize) {
    @autoreleasepool {
        [NSApplication sharedApplication];
        NSAlert* alert = [[NSAlert alloc] init];
        NSImage* lockIcon = [NSImage imageNamed:NSImageNameLockLockedTemplate];
        [lockIcon setSize:NSMakeSize(64, 64)];
        [alert setIcon:lockIcon];

        [alert addButtonWithTitle:@"OK"];
        [alert addButtonWithTitle:@"Cancel"];
        [alert setMessageText:@"Enter PornViewer Password:"];

        NSSecureTextField* input = [[NSSecureTextField alloc] initWithFrame:NSMakeRect(0, 0, 220, 24)];
        [alert setAccessoryView:input];
        [NSApp activateIgnoringOtherApps:YES];
        [[alert window] makeFirstResponder:input];

        NSModalResponse response = [alert runModal];
        if (response != NSAlertFirstButtonReturn) {
            return -2;
        }
        NSString* password = [input stringValue];
        NSUInteger byteLen = [password lengthOfBytesUsingEncoding:NSUTF16LittleEndianStringEncoding];
        uint8_t* buf = static_cast<uint8_t*>(std::malloc(byteLen + 2));
        if (buf == nullptr) {
            return -3;
        }
        NSUInteger usedBytes = 0;
        BOOL ok = [password getBytes:buf maxLength:byteLen usedLength:&usedBytes encoding:NSUTF16LittleEndianStringEncoding options:0 range:NSMakeRange(0, [password length]) remainingRange:NULL];
        [input setStringValue:@""];
        if (ok) {
            buf[usedBytes] = 0;
            buf[usedBytes + 1] = 0;
            *outputText = buf;
            *outputTextSize = (int32_t)usedBytes;
            return 0;
        } else {
            std::memset(buf, 0, byteLen + 2);
            std::free(buf);
            return -3;
        }
    }
    return -3;
}

extern "C" __attribute__((visibility("default")))
int32_t requestInput(uint8_t** outputText, int32_t* outputTextSize) {
    if (outputText == nullptr || outputTextSize == nullptr) {
        return -1;
    }

    __block int32_t result = -1;
    @autoreleasepool {
        if ([NSThread isMainThread]) {
            result = showDialog(outputText, outputTextSize);
        } else {
            dispatch_sync(dispatch_get_main_queue(), ^{
                result = showDialog(outputText, outputTextSize);
            });
        }
    }

    return result;
}