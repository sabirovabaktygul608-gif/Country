package com.example.country;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "countries")
public class CountryEntity implements Serializable {

    @PrimaryKey
    public int id;

    public String name;
    public String region;
    public String subregion;
    public String capital;
    public String languages;   // JSON или CSV
    public String currencies;  // JSON или CSV
    public long population;
    public String flag;        // URL или локальный путь

    // Избранное
    public boolean isFavorite;
    public String comment;
    public int rating; // 1–5
}
