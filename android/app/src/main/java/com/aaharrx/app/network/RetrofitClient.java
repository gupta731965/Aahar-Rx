package com.aaharrx.app.network;

/**
 * Compatibility wrapper delegating to ApiClient.
 */
public final class RetrofitClient {

    public static RetrofitClient getInstance() {
        return new RetrofitClient();
    }

    public ApiService getApiService() {
        return ApiClient.getApiService();
    }
}
