package com.example.country;


public class CountryUI {
    public int id;
    public String name;
    public String capital;
    public String flag;
    public boolean isFavorite;
    public String comment;
    public int rating;

    // Конструктор
    public CountryUI(int id, String name, String capital, String flag, boolean isFavorite, String comment, int rating) {
        this.id = id;
        this.name = name;
        this.capital = capital;
        this.flag = flag;
        this.isFavorite = isFavorite;
        this.comment = comment;
        this.rating = rating;
    }
}

