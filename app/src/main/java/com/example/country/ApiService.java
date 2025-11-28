package com.example.country;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.Body;
import retrofit2.http.Path;

public interface ApiService {

    // ====== GET ======

    @GET("countries")
    Call<List<CountryDto>> getCountries();

    @GET("countries/{id}")
    Call<ResponseBody> getCountryById(@Path("id") int id);

    @GET("countries/2")
    Call<ResponseBody> getEuropeanCountries();

    @GET("countries/attractions")
    Call<ResponseBody> getAttractions();

    @GET("countries/Visa-free")
    Call<ResponseBody> getVisaFreeCountries();

    @GET("countries/currency")
    Call<ResponseBody> getCurrencies();

    @GET("countries/flag/KG")
    Call<ResponseBody> getKyrgyzstanFlag();

    // ====== POST / PUT / DELETE ======

    // POST /countries/1 — Добавляем новую страну
    @POST("countries/1")
    Call<ResponseBody> addCountry(@Body CountryDto country);

    // PUT /countries/1 — Обновляем страну Japan
    @PUT("countries/1")
    Call<ResponseBody> updateJapan(@Body CountryDto country);

    // PUT /countries/2 — Обновим население Кыргызстана
    @PUT("countries/2")
    Call<ResponseBody> updateKyrgyzstan(@Body CountryDto country);

    // DELETE /countries/1 — Удаление Germany
    @DELETE("countries/1")
    Call<ResponseBody> deleteGermany();
}
