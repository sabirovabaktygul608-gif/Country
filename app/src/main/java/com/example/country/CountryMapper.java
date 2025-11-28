package com.example.country;


import com.example.country.CountryDto;
import com.example.country.CountryEntity;
import com.example.country.CountryUI;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class CountryMapper {

    // DTO → Entity
    public static CountryEntity mapDtoToEntity(CountryDto dto) {
        CountryEntity entity = new CountryEntity();
        entity.id = dto.id;
        entity.name = dto.name;
        entity.region = dto.region;
        entity.subregion = dto.subregion;
        entity.capital = dto.capital;
        entity.population = dto.population;
        entity.flag = dto.flag;

        // Списки храним как JSON строки
        entity.languages = listToJson(dto.languages);
        entity.currencies = listToJson(dto.currencies);

        entity.isFavorite = false;
        entity.comment = "";
        entity.rating = 0;
        return entity;
    }

    // Entity → UI
    public static CountryUI mapEntityToUI(CountryEntity entity) {
        return new CountryUI(
                entity.id,
                entity.name,
                entity.capital,
                entity.flag,
                entity.isFavorite,
                entity.comment,
                entity.rating
        );
    }

    // Вспомогательный метод: List<String> → JSON
    private static String listToJson(List<String> list) {
        JSONArray jsonArray = new JSONArray();
        if (list != null) {
            for (String item : list) {
                jsonArray.put(item);
            }
        }
        return jsonArray.toString();
    }
}

