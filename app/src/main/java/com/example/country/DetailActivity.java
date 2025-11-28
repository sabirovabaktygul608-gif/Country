package com.example.country;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;

public class DetailActivity extends AppCompatActivity {

    private CountryViewModel viewModel;

    private ImageView imageFlag;
    private TextView textName, textCapital, textRegion, textPopulation, textLanguages, textCurrencies;
    private CheckBox checkFavorite;
    private EditText editComment;
    private RatingBar ratingBar;
    private Button buttonSave;

    private CountryEntity country;

    // Удобный старт из любой Activity/Context
    public static void start(Context context, CountryEntity country) {
        Intent intent = new Intent(context, DetailActivity.class);
        intent.putExtra("country", country);  // CountryEntity должен быть Serializable или Parcelable
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        viewModel = new ViewModelProvider(this).get(CountryViewModel.class);

        imageFlag = findViewById(R.id.imageFlag);
        textName = findViewById(R.id.textName);
        textCapital = findViewById(R.id.textCapital);
        textRegion = findViewById(R.id.textRegion);
        textPopulation = findViewById(R.id.textPopulation);
        textLanguages = findViewById(R.id.textLanguages);
        textCurrencies = findViewById(R.id.textCurrencies);
        checkFavorite = findViewById(R.id.checkFavorite);
        editComment = findViewById(R.id.editComment);
        ratingBar = findViewById(R.id.ratingBar);
        buttonSave = findViewById(R.id.buttonSave);

        // Получаем страну из Intent
        if (getIntent() != null && getIntent().hasExtra("country")) {
            country = (CountryEntity) getIntent().getSerializableExtra("country");
            if (country != null) {
                bindData(country);
            }
        }

        // Сохранение изменений
        buttonSave.setOnClickListener(v -> {
            if (country != null) {
                country.isFavorite = checkFavorite.isChecked();
                country.comment = editComment.getText().toString();
                country.rating = (int) ratingBar.getRating();
                viewModel.updateCountry(country);
                finish();
            }
        });
    }

    private void bindData(CountryEntity country) {
        textName.setText(country.name);
        textCapital.setText("Столица: " + country.capital);
        textRegion.setText("Регион: " + country.region + ", " + country.subregion);
        textPopulation.setText("Население: " + country.population);
        textLanguages.setText("Языки: " + country.languages);
        textCurrencies.setText("Валюты: " + country.currencies);
        checkFavorite.setChecked(country.isFavorite);
        editComment.setText(country.comment);
        ratingBar.setRating(country.rating);

        Glide.with(this)
                .load(country.flag)
                .circleCrop()
                .into(imageFlag);
    }
}
