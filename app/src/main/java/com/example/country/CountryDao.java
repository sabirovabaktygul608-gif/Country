package com.example.country;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.country.CountryEntity;

import java.util.List;

@Dao
public interface CountryDao {

    // Вставка новой страны (или замена, если уже есть)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCountry(CountryEntity country);

    // Вставка списка стран
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCountries(List<CountryEntity> countries);

    // Получить все страны
    @Query("SELECT * FROM countries ORDER BY name ASC")
    LiveData<List<CountryEntity>> getAllCountries();

    // Поиск по названию
    @Query("SELECT * FROM countries WHERE name LIKE :query ORDER BY name ASC")
    LiveData<List<CountryEntity>> searchCountries(String query);

    // Фильтр по региону
    @Query("SELECT * FROM countries WHERE region = :region ORDER BY name ASC")
    LiveData<List<CountryEntity>> filterByRegion(String region);

    // Получить избранные
    @Query("SELECT * FROM countries WHERE isFavorite = 1 ORDER BY name ASC")
    LiveData<List<CountryEntity>> getFavoriteCountries();

    // Обновление страны (например, комментарий/оценка)
    @Update
    void updateCountry(CountryEntity country);

    // Удаление страны
    @Query("DELETE FROM countries WHERE id = :countryId")
    void deleteCountry(int countryId);

    // Очистить таблицу
    @Query("DELETE FROM countries")
    void clearTable();
}
