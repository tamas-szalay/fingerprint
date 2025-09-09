package com.ts.fingerprint;

public interface DeviceIdentifierCallback {
    void onSuccess(String result);
    void onError(Error error);

}
