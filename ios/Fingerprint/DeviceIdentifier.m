#import "DeviceIdentifier.h"
#import "DeviceIdPersistor.h"
#import <UIKit/UIKit.h>
#import <sys/utsname.h>
#import <CommonCrypto/CommonDigest.h>

@implementation DeviceIdentifier

static NSString *cachedDeviceId = nil;

+ (void)getDeviceId:(FingerprintCompletiBlock)completionBlock; {
    if (cachedDeviceId != nil) {
        [self callCompletion:completionBlock deviceId:cachedDeviceId error:nil];
        return;
    }
    
    dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT, 0), ^{
        NSString *deviceId = nil;
        
        deviceId = [DeviceIdPersistor retrieveIdentifierFromKeychain];
        NSError *error;
        
        if (deviceId == nil) {
            deviceId = [self generateDeviceIdWithError:&error];
            if (deviceId != nil) {
                [DeviceIdPersistor storeIdentifierInKeychain:deviceId];
            }
        }
        
        cachedDeviceId = deviceId;
        
        [self callCompletion:completionBlock deviceId:deviceId error:error];
    });
}

+ (nullable NSString *)generateDeviceIdWithError:(NSError **)errorPtr; {
    NSString *vendorId = [self getIDFV];

    // If no unique ID is available, return nil and set error
    // Alternatively we could generate a UUID
    if (vendorId == nil) {
        *errorPtr = [NSError errorWithDomain:@"com.fingerpint.error" code:-9001 userInfo:@{ NSLocalizedDescriptionKey : @"Can not generate unique device ID" }];
        return nil;
    }
    
    UIDevice *device = [UIDevice currentDevice];
    
    struct utsname systemInfo;
    uname(&systemInfo);
    NSString *deviceModel = [NSString stringWithCString:systemInfo.machine encoding:NSUTF8StringEncoding];
    
    UIScreen *screen = [UIScreen mainScreen];
    CGRect screenBounds = screen.bounds;
    CGFloat screenScale = screen.scale;
    
    NSString *screenInfo = [NSString stringWithFormat:@"%.0fx%.0f@%.1f", screenBounds.size.width, screenBounds.size.height, screenScale];
    
    NSString *systemName = device.systemName;
    
    NSBundle *mainBundle = [NSBundle mainBundle];
    NSString *bundleId = mainBundle.bundleIdentifier ?: @"unknown";
    
    NSString *combinedString = [NSString stringWithFormat:@"%@|%@|%@|%@|%@",
                                vendorId ?: @"", deviceModel, systemName, screenInfo, bundleId];
    
    return [self sha256Hash:combinedString];
    
}

+ (nullable NSString *)getIDFV {
    NSUUID *vendorIdentifier = [[UIDevice currentDevice] identifierForVendor];
    
    if (vendorIdentifier) {
        return [vendorIdentifier UUIDString];
    }
    
    NSLog(@"Warning: identifierForVendor returned nil. This can happen in rare cases.");
    return nil;
}

+ (NSString *)sha256Hash:(NSString *)input {
    const char *cstr = [input cStringUsingEncoding:NSUTF8StringEncoding];
    NSData *data = [NSData dataWithBytes:cstr length:input.length];
    
    uint8_t digest[CC_SHA256_DIGEST_LENGTH];
    CC_SHA256(data.bytes, (CC_LONG)data.length, digest);
    
    NSMutableString *output = [NSMutableString stringWithCapacity:CC_SHA256_DIGEST_LENGTH * 2];
    for (int i = 0; i < CC_SHA256_DIGEST_LENGTH; i++) {
        [output appendFormat:@"%02x", digest[i]];
    }
    
    return output;
}

+ (void) callCompletion:(FingerprintCompletiBlock)completion deviceId:(nullable NSString*)deviceId error:(nullable NSError*)error {
    if ([NSThread isMainThread]) {
        completion(deviceId, error);
    }
    else {
        dispatch_sync(dispatch_get_main_queue(), ^{
            completion(deviceId, error);
        });
    }
}

@end
