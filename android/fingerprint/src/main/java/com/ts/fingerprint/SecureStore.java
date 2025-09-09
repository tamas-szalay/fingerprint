package com.ts.fingerprint;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

interface Store {

}

class SecureStore {
    private final String provider = "AndroidKeyStore";

    private final String keyAlias = "DeviceIdKey";
    private final Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    private final java.nio.charset.Charset charset = java.nio.charset.StandardCharsets.UTF_8;
    private final KeyStore keyStore = KeyStore.getInstance(provider);

    public SecureStore() throws Exception {
        keyStore.load(null);
    }

    private final KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, provider);

    public synchronized Pair<byte[], byte[]> encryptData(String text) throws Exception {
        SecretKey secretKey = generateSecretKey();
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedData = cipher.doFinal(text.getBytes(charset));
        byte[] iv = cipher.getIV();
        return new Pair<>(iv, encryptedData);
    }

    public synchronized String decryptData(String keyAlias, byte[] iv, byte[] encryptedData) throws Exception {
        SecretKey secretKey = getSecretKey(keyAlias);
        GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmParameterSpec);
        return new String(cipher.doFinal(encryptedData), charset);
    }

    private synchronized SecretKey generateSecretKey() throws Exception {
        KeyStore.SecretKeyEntry keyEntry = (KeyStore.SecretKeyEntry) keyStore.getEntry(keyAlias, null);
        if (keyEntry != null) {
            return keyEntry.getSecretKey();
        } else {
            keyGenerator.init(new KeyGenParameterSpec.Builder(keyAlias, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build());
            return keyGenerator.generateKey();
        }
    }

    private SecretKey getSecretKey(String keyAlias) throws Exception {
        return ((KeyStore.SecretKeyEntry) keyStore.getEntry(keyAlias, null)).getSecretKey();
    }

    public static class Pair<A, B> {
        public final A first;
        public final B second;

        public Pair(A first, B second) {
            this.first = first;
            this.second = second;
        }
    }
}
