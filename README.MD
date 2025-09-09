# Fingerprint (*SEON DI Mobile Take-Home Challenge*)

This repository contains the iOS and Android projects for the home assasment.
Both projects contains the actual library as well as an example application.
Both example applications loads the library from the projects, it makes the development easier, but I also built a standalone **XCFramework** and **aar** releases.
	
## Run example app
### iOS
Open **Fingerprint.xcworkspace** with XCode select **FingerprintDemo** scheme and run on selected device.

### Android
Open the **android** folder in Android Studio, select **example-app** configuration and run on selected device

## DeviceId analysis

To be sure of it's uniqueness, the code relies on a unique id that can be gathered from the system (identifierForVendor on iOS, android_id on Android), but I also combined it with the characteristics of the device, such as device model, manufacturer, hardware, screen characteristics, etc.

Instead of using the system provided unique id (or when, for some reason, it's not available), we could generate a UUID, but there is no 100% safe storage that lives through an app uninstall/re-install, so we couldn't gurantee to provide the same id for the same device consistently.

## Storing the DeviceId 
### iOS
Stored in the Keychain, which is secure and keeps the data after app uninstall/re-install (but it's not guaranteed).
### Android
Stored in EncryptedSharedPreferences, which is secure, but also became deprecated, so there is a fallback for the regular SharedPreferences. This could be improved by implementing custom encryption, and storing the cryptographic key in the KeyStore, or using a cryptographic 3rd party library. Also, it could be stored in an external directory too, but it's important to encrypt it, and also store it or it's hash internally in the app, because it's easy to access and modify by the user or other applications.

## Time tracking
I worked ~4 hours on the iOS part, I haven't used Objective-C in the last 6-7 years, so it was a bit weird at first.
The Android part took about twice as long, since it's not my main speciality, and had to do a little more research.
