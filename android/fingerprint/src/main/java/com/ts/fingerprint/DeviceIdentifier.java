package com.ts.fingerprint;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;

import androidx.core.os.HandlerCompat;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * DeviceIdentifier provides methods to uniquely identify an Android device
 * using the most reliable and privacy-compliant approaches available.
 */
public class DeviceIdentifier {

    private static final String PREFS_FILE = "device_identifier_prefs_encrypted";
    private static final String PREFS_DEVICE_ID = "device_id";
    private static final String MASTER_KEY_ALIAS = "_androidx_security_master_key_";

    private static String cachedDeviceId = null;

    private static final ExecutorService executor = Executors.newFixedThreadPool(1);
    private static final Handler resultHandler = HandlerCompat.createAsync(Looper.getMainLooper());

    /**
     * Returns the most reliable unique device identifier available.
     *
     *
     * @param context The application context
     * @param callback A callback to handle the result
     *
     */
    public static void getDeviceId(Context context, DeviceIdentifierCallback callback) {
        if (cachedDeviceId != null) {
            callback.onSuccess(cachedDeviceId);
            return;
        }

        executor.execute(new Runnable() {
            @Override
            public void run() {
//                SharedPreferences prefs = getSecureSharedPreferences(context);
//                String storedDeviceId = prefs.getString(PREFS_DEVICE_ID, null);
//                if (storedDeviceId != null && !storedDeviceId.isEmpty()) {
//                    notifyResult(storedDeviceId, null, callback);
//                    return;
//                }

                String deviceId = generateDeviceId(context);
                if (deviceId != null && !deviceId.isEmpty()) {
                    // Store it for faster access next time
//                    prefs.edit().putString(PREFS_DEVICE_ID, deviceId).apply();
                    cachedDeviceId = deviceId;
                    notifyResult(deviceId, null, callback);
                    return;
                }

                notifyResult(null, new Error("Failed to generate device ID"), callback);
            }
        });
    }

    private static void notifyResult(final String deviceId,  final Error error,  final DeviceIdentifierCallback callback) {
        resultHandler.post(new Runnable() {
            @Override
            public void run() {
                if (deviceId != null) {
                    callback.onSuccess(deviceId);
                } else {
                    callback.onError(error);
                }
            }
        });
    }

    private static SharedPreferences getSecureSharedPreferences(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context, MASTER_KEY_ALIAS)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            return EncryptedSharedPreferences.create(
                    context,
                    PREFS_FILE,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            // Fallback to regular SharedPreferences if encryption fails
            return context.getSharedPreferences(PREFS_FILE + "_fallback", Context.MODE_PRIVATE);
        }
    }

    private static String generateDeviceId(Context context) {
        ArrayList<String> fingerprint = new ArrayList<String>();

        // Android ID (most reliable and persistent)
        @SuppressLint("HardwareIds")
        String androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);

        // Handle an old issue
        // https://issuetracker.google.com/issues/36920653
        if (androidId != null && !"9774d56d682e549c".equals(androidId)) {
            fingerprint.add(androidId);
        }

        // Google Services Framework ID (persistent across re-installs)
        String gsfId = getGoogleServicesFrameworkId(context);
        if (gsfId != null && !gsfId.isEmpty()) {
            fingerprint.add(gsfId);
        }

        // If no unique ID is available, return null and handle error above
        // Alternatively we could generate a UUID
        if (fingerprint.isEmpty()) {
            return null;
        }

        // Device hardware information
        fingerprint.add(Build.MANUFACTURER);
        fingerprint.add(Build.MODEL);
        fingerprint.add(Build.PRODUCT);
        fingerprint.add(Build.DEVICE);
        fingerprint.add(Build.BOARD);
        fingerprint.add(Build.HARDWARE);

        // Screen characteristics
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null) {
            DisplayMetrics metrics = new DisplayMetrics();
            wm.getDefaultDisplay().getMetrics(metrics);

            fingerprint.add(String.valueOf(metrics.widthPixels));
            fingerprint.add(String.valueOf(metrics.heightPixels));
            fingerprint.add(String.valueOf(metrics.density));
            fingerprint.add(String.valueOf(metrics.densityDpi));
        }

        // Telephony services
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);

            if (tm != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    fingerprint.add(String.valueOf(tm.getSubscriptionId()));
                }
            }

        } catch (SecurityException e) {
            Log.d("DeviceIdentifier","SecurityException: " + e.getMessage());
        }

        return sha256Hash(String.join("|", fingerprint));
    }

    @SuppressLint("HardwareIds")
    private static String getGoogleServicesFrameworkId(Context context) {
        try {
            return Settings.Secure.getString(context.getContentResolver(), "android_id");
        } catch (Exception e) {
            return null;
        }
    }

    private static String sha256Hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes("UTF-8"));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
            // Fallback to simple string if hashing fails
            return input.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        }
    }
}
