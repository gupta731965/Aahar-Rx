package com.aaharrx.app.network;

import com.aaharrx.app.model.InteractionResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

/**
 * Retrofit API interface for Aahar-Rx backend gateway.
 * Dispatches multipart images (meal plate + medicine strip) and language code.
 */
public interface ApiService {

    @Multipart
    @POST("api/v1/analyze")
    Call<InteractionResponse> analyzeInteraction(
            @Part MultipartBody.Part mealImage,
            @Part MultipartBody.Part medicineImage,
            @Part("language") RequestBody language
    );
}
