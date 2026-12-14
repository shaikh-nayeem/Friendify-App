package com.example.project_2application;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("chat/send")
    Call<MessageResponse> sendMessage(@Body MessageRequest request);
}
