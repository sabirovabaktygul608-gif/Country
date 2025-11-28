package com.example.country;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CountryRepository {

    private CountryDao countryDao;
    private LiveData<List<CountryEntity>> allCountries;
    private ExecutorService executorService;
    private ApiService apiService;

    public CountryRepository(Application application) {
        CountryDatabase database = CountryDatabase.getInstance(application);
        countryDao = database.countryDao();
        allCountries = countryDao.getAllCountries();
        executorService = Executors.newSingleThreadExecutor();
        apiService = RetrofitClient.api(); // Retrofit API
    }

    // -------------------- ROOM: локальная база --------------------

    // Получить все страны из локальной базы
    public LiveData<List<CountryEntity>> getAllCountries() {
        return allCountries;
    }

    // Поиск по названию
    public LiveData<List<CountryEntity>> searchCountries(String query) {
        return countryDao.searchCountries("%" + query + "%");
    }

    // Фильтр по региону
    public LiveData<List<CountryEntity>> filterByRegion(String region) {
        return countryDao.filterByRegion(region);
    }

    // Избранные страны
    public LiveData<List<CountryEntity>> getFavoriteCountries() {
        return countryDao.getFavoriteCountries();
    }

    // Добавление/обновление страны (Room) в фоновом потоке
    public void insert(final CountryEntity country) {
        executorService.execute(() -> countryDao.insertCountry(country));
    }

    public void update(final CountryEntity country) {
        executorService.execute(() -> countryDao.updateCountry(country));
    }

    public void delete(final int countryId) {
        executorService.execute(() -> countryDao.deleteCountry(countryId));
    }

    // Очистка таблицы
    public void clearTable() {
        executorService.execute(() -> countryDao.clearTable());
    }

    // -------------------- Retrofit: загрузка в БД --------------------

    // Загрузка стран с сервера (GET /countries) и сохранение в Room
    public MutableLiveData<Boolean> fetchCountriesFromApi() {
        MutableLiveData<Boolean> isLoaded = new MutableLiveData<>();

        apiService.getCountries().enqueue(new Callback<List<CountryDto>>() {
            @Override
            public void onResponse(Call<List<CountryDto>> call, Response<List<CountryDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<CountryDto> dtoList = response.body();

                    executorService.execute(() -> {
                        for (CountryDto dto : dtoList) {
                            CountryEntity entity = CountryMapper.mapDtoToEntity(dto);
                            countryDao.insertCountry(entity);
                        }
                        isLoaded.postValue(true);
                    });
                } else {
                    isLoaded.postValue(false);
                    Log.e("Repository", "Ошибка загрузки: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<CountryDto>> call, Throwable t) {
                isLoaded.postValue(false);
                Log.e("Repository", "Ошибка сети: " + t.getMessage());
            }
        });

        return isLoaded;
    }

    // -------------------- ТЕСТ ВСЕХ ЭНДПОИНТОВ MOCK SERVER --------------------

    public void testAllEndpoints() {

        // 1. GET /countries — все страны
        apiService.getCountries().enqueue(new Callback<List<CountryDto>>() {
            @Override
            public void onResponse(Call<List<CountryDto>> call, Response<List<CountryDto>> response) {
                Log.d("API_TEST", "GET /countries: " + response.code());
            }

            @Override
            public void onFailure(Call<List<CountryDto>> call, Throwable t) {
                Log.e("API_TEST", "GET /countries ERROR: " + t.getMessage());
            }
        });

        // 2. GET /countries/1 — страна Japan
        apiService.getCountryById(1).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "GET /countries/1: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "GET /countries/1 PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "GET /countries/1 ERROR: " + t.getMessage());
            }
        });

        // 3. GET /countries/2 — страны Европы
        apiService.getEuropeanCountries().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "GET /countries/2: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "GET /countries/2 PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "GET /countries/2 ERROR: " + t.getMessage());
            }
        });

        // 4. GET /countries/attractions — достопримечательности
        apiService.getAttractions().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "GET /countries/attractions: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "GET /countries/attractions PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "GET /countries/attractions ERROR: " + t.getMessage());
            }
        });

        // 5. GET /countries/Visa-free — безвизовые страны
        apiService.getVisaFreeCountries().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "GET /countries/Visa-free: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "GET /countries/Visa-free PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "GET /countries/Visa-free ERROR: " + t.getMessage());
            }
        });

        // 6. GET /countries/currency — валюты
        apiService.getCurrencies().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "GET /countries/currency: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "GET /countries/currency PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "GET /countries/currency ERROR: " + t.getMessage());
            }
        });

        // 7. GET /countries/flag/KG — флаг Кыргызстана
        apiService.getKyrgyzstanFlag().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "GET /countries/flag/KG: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "GET /countries/flag/KG PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "GET /countries/flag/KG ERROR: " + t.getMessage());
            }
        });

        // ================== POST / PUT / DELETE ==================

        // Пример объекта для POST/PUT
        CountryDto newCountry = new CountryDto();
        newCountry.id = 10;
        newCountry.name = "NewCountry";
        newCountry.region = "TestRegion";
        newCountry.subregion = "TestSubregion";
        newCountry.capital = "TestCity";
        newCountry.population = 123456;

        // POST /countries/1 — добавляем новую страну
        apiService.addCountry(newCountry).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "POST /countries/1: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "POST /countries/1 PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "POST /countries/1 ERROR: " + t.getMessage());
            }
        });

        // PUT /countries/1 — обновляем Japan
        CountryDto japanUpdate = new CountryDto();
        japanUpdate.id = 1;
        japanUpdate.name = "Japan";
        japanUpdate.region = "Asia";
        japanUpdate.subregion = "East Asia";
        japanUpdate.capital = "Tokyo";
        japanUpdate.population = 126000000;

        apiService.updateJapan(japanUpdate).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "PUT /countries/1: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "PUT /countries/1 PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "PUT /countries/1 ERROR: " + t.getMessage());
            }
        });

        // PUT /countries/2 — обновляем Kyrgyzstan
        CountryDto kgUpdate = new CountryDto();
        kgUpdate.id = 2;
        kgUpdate.name = "Kyrgyzstan";
        kgUpdate.region = "Asia";
        kgUpdate.subregion = "Central Asia";
        kgUpdate.capital = "Bishkek";
        kgUpdate.population = 7000000;

        apiService.updateKyrgyzstan(kgUpdate).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "PUT /countries/2: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "PUT /countries/2 PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "PUT /countries/2 ERROR: " + t.getMessage());
            }
        });

        // DELETE /countries/1 — удаление Germany
        apiService.deleteGermany().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d("API_TEST", "DELETE /countries/1: " + response.code()
                            + " body=" + (response.body() != null ? response.body().string() : "null"));
                } catch (Exception e) {
                    Log.e("API_TEST", "DELETE /countries/1 PARSE ERROR: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_TEST", "DELETE /countries/1 ERROR: " + t.getMessage());
            }
        });
    }
}
