
#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

@interface DeviceIdPersistor : NSObject


+ (BOOL)storeIdentifierInKeychain:(NSString *)identifier;

+ (nullable NSString *)retrieveIdentifierFromKeychain;

+ (BOOL)removeIdentifierFromKeychain;

@end

NS_ASSUME_NONNULL_END
