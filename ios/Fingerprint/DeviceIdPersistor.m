#import "DeviceIdPersistor.h"
#import "DeviceIdentifier.h"
#import <Security/Security.h>

static NSString *const kKeychainService = @"TS.Fingerprint.device.identifier";
static NSString *const kKeychainAccount = @"fingerprint_device_id";

@implementation DeviceIdPersistor


+ (BOOL)storeIdentifierInKeychain:(NSString *)identifier {
    // Delete any existing item first
    [self removeIdentifierFromKeychain];
    
    NSData *identifierData = [identifier dataUsingEncoding:NSUTF8StringEncoding];
    
    NSDictionary *keychainQuery = @{
        (__bridge NSString *)kSecClass: (__bridge NSString *)kSecClassGenericPassword,
        (__bridge NSString *)kSecAttrService: kKeychainService,
        (__bridge NSString *)kSecAttrAccount: kKeychainAccount,
        (__bridge NSString *)kSecValueData: identifierData,
        (__bridge NSString *)kSecAttrAccessible: (__bridge NSString *)kSecAttrAccessibleWhenUnlockedThisDeviceOnly
    };
    
    OSStatus status = SecItemAdd((__bridge CFDictionaryRef)keychainQuery, NULL);
    
    if (status == errSecSuccess) {
        NSLog(@"Device identifier stored successfully in Keychain");
        return YES;
    } else {
        NSLog(@"Failed to store device identifier in Keychain. Status: %d", (int)status);
        return NO;
    }
}

+ (nullable NSString *)retrieveIdentifierFromKeychain {
    NSDictionary *keychainQuery = @{
        (__bridge NSString *)kSecClass: (__bridge NSString *)kSecClassGenericPassword,
        (__bridge NSString *)kSecAttrService: kKeychainService,
        (__bridge NSString *)kSecAttrAccount: kKeychainAccount,
        (__bridge NSString *)kSecReturnData: @YES,
        (__bridge NSString *)kSecMatchLimit: (__bridge NSString *)kSecMatchLimitOne
    };
    
    CFTypeRef result = NULL;
    OSStatus status = SecItemCopyMatching((__bridge CFDictionaryRef)keychainQuery, &result);
    
    if (status == errSecSuccess && result) {
        NSData *identifierData = (__bridge_transfer NSData *)result;
        NSString *identifier = [[NSString alloc] initWithData:identifierData encoding:NSUTF8StringEncoding];
        NSLog(@"Device identifier retrieved successfully from Keychain");
        return identifier;
    } else if (status == errSecItemNotFound) {
        NSLog(@"No device identifier found in Keychain");
        return nil;
    } else {
        NSLog(@"Failed to retrieve device identifier from Keychain. Status: %d", (int)status);
        return nil;
    }
}

+ (BOOL)removeIdentifierFromKeychain {
    NSDictionary *keychainQuery = @{
        (__bridge NSString *)kSecClass: (__bridge NSString *)kSecClassGenericPassword,
        (__bridge NSString *)kSecAttrService: kKeychainService,
        (__bridge NSString *)kSecAttrAccount: kKeychainAccount
    };
    
    OSStatus status = SecItemDelete((__bridge CFDictionaryRef)keychainQuery);
    
    if (status == errSecSuccess || status == errSecItemNotFound) {
        NSLog(@"Device identifier removed from Keychain");
        return YES;
    } else {
        NSLog(@"Failed to remove device identifier from Keychain. Status: %d", (int)status);
        return NO;
    }
}

@end
