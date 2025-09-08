#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

typedef void(^FingerprintCompletiBlock)(NSString * _Nullable deviceId, NSError * _Nullable error);


/**
 * DeviceIdentifier provides methods to uniquely identify an iOS device
 * using the most reliable and privacy-compliant approaches available.
 */
@interface DeviceIdentifier : NSObject

/**
 * Returns a hash-based unique identifier combining IDFV with device characteristics.
 * 
 * @param completionBlock A block called when the operation completed
 */
+ (void)getDeviceId:(FingerprintCompletiBlock)completionBlock;

@end

NS_ASSUME_NONNULL_END
