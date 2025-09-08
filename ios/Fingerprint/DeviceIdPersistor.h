
#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

/**
 * DeviceIdPersistor provides methods to manage local persistance of the device id
 */
@interface DeviceIdPersistor : NSObject

/**
 * Stores the device identifier in Keychain for persistence across app updates.
 * Note: This will NOT survive app uninstall/reinstall.
 * 
 * @param identifier The identifier to store
 * @return BOOL indicating success
 */
+ (BOOL)storeIdentifierInKeychain:(NSString *)identifier;

/**
 * Retrieves the device identifier from Keychain.
 * 
 * @return NSString containing the stored identifier, or nil if not found
 */
+ (nullable NSString *)retrieveIdentifierFromKeychain;

/**
 * Removes the stored identifier from Keychain.
 * 
 * @return BOOL indicating success
 */
+ (BOOL)removeIdentifierFromKeychain;

@end

NS_ASSUME_NONNULL_END
