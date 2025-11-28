package com.example.country;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

public class CountryViewModel extends AndroidViewModel {

    private CountryRepository repository;

    private LiveData<List<CountryEntity>> allCountries;
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<Boolean> isError = new MutableLiveData<>();

    public CountryViewModel(@NonNull Application application) {
        super(application);
        repository = new CountryRepository(application);
        allCountries = repository.getAllCountries();
    }

    // Получить все страны
    public LiveData<List<CountryEntity>> getAllCountries() {
        return allCountries;
    }

    // Поиск по названию
    public LiveData<List<CountryEntity>> searchCountries(String query) {
        return repository.searchCountries(query);
    }

    // Фильтр по региону
    public LiveData<List<CountryEntity>> filterByRegion(String region) {
        return repository.filterByRegion(region);
    }

    // Избранное
    public LiveData<List<CountryEntity>> getFavoriteCountries() {
        return repository.getFavoriteCountries();
    }

    // Добавление/обновление страны
    public void insertCountry(CountryEntity country) {
        repository.insert(country);
    }

    public void updateCountry(CountryEntity country) {
        repository.update(country);
    }

    public void deleteCountry(int countryId) {
        repository.delete(countryId);
    }

    // Загрузка данных с API
    public void fetchCountriesFromApi() {
        isLoading.setValue(true);
        repository.fetchCountriesFromApi().observeForever(success -> {
            isLoading.postValue(false);
            isError.postValue(!success);
        });
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Boolean> getIsError() {
        return isError;
    }

    // 🔥 Тест всех эндпоинтов Mock-сервера
    public void testAllEndpoints() {
        repository.testAllEndpoints();
    }
}
