#import <Cocoa/Cocoa.h>
#include <cstring>
#include "../auth.h"

static int32_t showDialog(uint16_t* outputText, int32_t outputTextSize) {
    @autoreleasepool {
        [NSApplication sharedApplication];
        NSAlert* alert = [[NSAlert alloc] init];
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
        NSUInteger usedBytes = 0;
        BOOL ok = [password getBytes:outputText maxLength:(NSUInteger)(outputTextSize - 1) * sizeof(uint16_t) usedLength:&usedBytes encoding:NSUTF16LittleEndianStringEncoding options:0 range:NSMakeRange(0, [password length]) remainingRange:NULL];
        [input setStringValue:@""];
        if (ok) {
            outputText[usedBytes / 2] = 0;
            return 0;
        }
        std::memset(outputText, 0, outputTextSize * sizeof(uint16_t));
    }
    return -3;
}

/*
Return codes:
-3: unknown error;
-2: bad button pressed;
-1: illegal args;
 0: success
*/
extern "C" __attribute__((visibility("default")))
int32_t requestInput(uint16_t* outputText, int32_t outputTextSize) {
    if (outputText == nullptr || outputTextSize <= 1) {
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