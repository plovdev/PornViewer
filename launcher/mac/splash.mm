#import <Cocoa/Cocoa.h>
#include "../splash.h"
#include "../splash_data.h"

@interface PornViewerSplashView : NSView
@property (nonatomic, strong) NSImage* bgImage;
@property (nonatomic, assign) int32_t progressValue;
@property (nonatomic, copy) NSString* statusText;
@end

@implementation PornViewerSplashView

- (BOOL)isFlipped {
    return YES;
}

- (void)drawRect:(NSRect)dirtyRect {
    [super drawRect:dirtyRect];

    NSSize bounds = self.bounds.size;
    if (self.bgImage) {
        [self.bgImage drawInRect:NSMakeRect(0, 0, bounds.width, bounds.height)
                        fromRect:NSZeroRect
                       operation:NSCompositingOperationSourceOver
                        fraction:1.0
                  respectFlipped:YES
                           hints:@{NSImageHintInterpolation: @(NSImageInterpolationHigh)}];
    }
    NSColor* orangeColor = [NSColor colorWithSRGBRed:(255.0 / 255.0)
                                               green:(83.0 / 255.0)
                                                blue:0.0
                                               alpha:1.0];
    [orangeColor setFill];
    CGFloat maxProgressBarWidth = bounds.width * 0.9;
    CGFloat barX = (bounds.width - maxProgressBarWidth) / 2.0;
    CGFloat barY = bounds.height * (300.0 / 420.0);
    CGFloat currentWidth = (maxProgressBarWidth * self.progressValue) / 100.0;

    if (currentWidth > 0) {
        NSRect barRect = NSMakeRect(barX, barY, currentWidth, 6.0);
        NSBezierPath* barPath = [NSBezierPath bezierPathWithRoundedRect:barRect xRadius:2.0 yRadius:2.0];
        [barPath fill];
    }

    if (self.statusText && self.statusText.length > 0) {
        NSFont* font = [NSFont systemFontOfSize:13.0 weight:NSFontWeightRegular];
        NSDictionary* attrs = @{
            NSFontAttributeName: font,
            NSForegroundColorAttributeName: orangeColor
        };

        NSSize textSize = [self.statusText sizeWithAttributes:attrs];
        CGFloat textX = (bounds.width - textSize.width) / 2.0;
        CGFloat textBaselineY = bounds.height * (325.0 / 420.0);
        CGFloat textTopY = textBaselineY - font.ascender;

        [self.statusText drawAtPoint:NSMakePoint(textX, textTopY) withAttributes:attrs];
    }
}

@end

static NSWindow* gSplashWindow = nil;
static PornViewerSplashView* gSplashView = nil;

void initSplashScreen() {
    @autoreleasepool {
        [NSApplication sharedApplication];
        [NSApp setActivationPolicy:NSApplicationActivationPolicyRegular];

        NSData* imgData = [NSData dataWithBytesNoCopy:app_src_main_resources_splashscreen_2_png
                                               length:app_src_main_resources_splashscreen_2_png_len
                                         freeWhenDone:NO];

        NSBitmapImageRep* rep = [NSBitmapImageRep imageRepWithData:imgData];
        NSSize imgSize = NSMakeSize(620, 420);

        if (rep && [rep pixelsWide] > 0 && [rep pixelsHigh] > 0) {
            imgSize = NSMakeSize(static_cast<CGFloat>([rep pixelsWide]),
                                 static_cast<CGFloat>([rep pixelsHigh]));
            [rep setSize:imgSize];
        }

        NSImage* splashImage = [[NSImage alloc] initWithSize:imgSize];
        if (rep) {
            [splashImage addRepresentation:rep];
        }

        NSSize screenSize = [[NSScreen mainScreen] frame].size;
        NSRect winRect = NSMakeRect(
            (screenSize.width - imgSize.width) / 2.0,
            (screenSize.height - imgSize.height) / 2.0,
            imgSize.width,
            imgSize.height
        );

        gSplashWindow = [[NSWindow alloc] initWithContentRect:winRect
                                                    styleMask:NSWindowStyleMaskBorderless
                                                      backing:NSBackingStoreBuffered
                                                        defer:NO];
        [gSplashWindow setLevel:NSFloatingWindowLevel];
        [gSplashWindow setOpaque:NO];
        [gSplashWindow setBackgroundColor:[NSColor clearColor]];
        [gSplashWindow setHasShadow:NO];
        [gSplashWindow setReleasedWhenClosed:NO];

        gSplashView = [[PornViewerSplashView alloc] initWithFrame:NSMakeRect(0, 0, imgSize.width, imgSize.height)];
        gSplashView.bgImage = splashImage;
        gSplashView.progressValue = 0;
        gSplashView.statusText = @"";

        [gSplashWindow setContentView:gSplashView];
        [gSplashWindow makeKeyAndOrderFront:nil];
        [NSApp activateIgnoringOtherApps:YES];
    }
}

void runMainEventLoop() {
    @autoreleasepool {
        [NSApp run];
    }
}

void stopMainEventLoop() {
    dispatch_async(dispatch_get_main_queue(), ^{
        [NSApp stop:nil];
        NSEvent* wakeupEvent = [NSEvent otherEventWithType:NSEventTypeApplicationDefined
                                                  location:NSMakePoint(0, 0)
                                             modifierFlags:0
                                                 timestamp:0
                                              windowNumber:0
                                                   context:nil
                                                   subtype:0
                                                     data1:0
                                                     data2:0];
        [NSApp postEvent:wakeupEvent atStart:YES];
    });
}

extern "C" __attribute__((visibility("default")))
void updateSplash(const SplashUpdate* data) {
    if (!data) return;

    int32_t value = data->value;
    NSString* msgCopy = nil;

    if (data->message != nullptr && data->msgSize > 0) {
        msgCopy = [[NSString alloc] initWithBytes:data->message
                                           length:static_cast<NSUInteger>(data->msgSize)
                                         encoding:NSUTF8StringEncoding];
    }

    dispatch_async(dispatch_get_main_queue(), ^{
        if (!gSplashView) return;
        gSplashView.progressValue = value < 0 ? 0 : (value > 100 ? 100 : value);
        if (msgCopy) {
            gSplashView.statusText = msgCopy;
        }
        [gSplashView setNeedsDisplay:YES];
    });
}

extern "C" __attribute__((visibility("default")))
void closeSplash() {
    dispatch_async(dispatch_get_main_queue(), ^{
        if (!gSplashWindow) return;
        [gSplashWindow orderOut:nil];
        [gSplashWindow close];
        gSplashWindow = nil;
        gSplashView = nil;
    });
}