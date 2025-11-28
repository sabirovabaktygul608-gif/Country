package com.example.country;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // URL Mock сервера (обязательно заканчивается на /)
    private static final String BASE_URL = "https://35cd5926-7ac6-4324-845e-3b15d1cedb12.mock.pstmn.io/";

    private static Retrofit retrofit;

    public static Retrofit getInstance() {
        if (retrofit == null) {

            // Интерсептор для логирования запросов/ответов
            HttpLoggingInterceptor logger = new HttpLoggingInterceptor();
            logger.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logger)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    // Быстрый доступ к API
    public static ApiService api() {
        return getInstance().create(ApiService.class);
    }
}
