package com.example.country;

import java.util.List;

public class CountryDto {
    public int id;
    public String name;
    public String region;
    public String subregion;
    public String capital;
    public List<String> languages; // языки
    public List<String> currencies; // валюты
    public long population;
    public String flag; // ссылка на флаг
}
