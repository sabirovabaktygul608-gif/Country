package com.example.country;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.Serializable;

public class MainActivity extends AppCompatActivity {

    private CountryViewModel viewModel;
    private CountryAdapter adapter;
    private RecyclerView recycler;
    private EditText editSearch;
    private ProgressBar progress;
    private TextView textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- ИНИЦИАЛИЗАЦИЯ UI ---
        recycler = findViewById(R.id.recyclerViewCountries);
        editSearch = findViewById(R.id.editTextSearch);
        progress = findViewById(R.id.progressBarLoading);
        textEmpty = findViewById(R.id.textViewEmpty);

        // --- НАСТРОЙКА СПИСКА ---
        adapter = new CountryAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        // --- ПОЛУЧАЕМ ViewModel ---
        viewModel = new ViewModelProvider(this).get(CountryViewModel.class);

        // --- НАБЛЮДАЕМ ЗА ДАННЫМИ ---
        viewModel.getAllCountries().observe(this, list -> {
            progress.setVisibility(android.view.View.GONE);

            if (list == null || list.isEmpty()) {
                textEmpty.setVisibility(android.view.View.VISIBLE);
                recycler.setVisibility(android.view.View.GONE);
            } else {
                textEmpty.setVisibility(android.view.View.GONE);
                recycler.setVisibility(android.view.View.VISIBLE);

                // Обновляем данные адаптера
                adapter.setCountries(list);
            }
        });

        // --- ПОИСК ПО ENTER ---
        editSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.searchCountries(editSearch.getText().toString())
                        .observe(this, list -> adapter.setCountries(list));
                return true;
            }
            return false;
        });

        // --- КЛИК ПО КАРТОЧКЕ ---
        adapter.setOnItemClickListener(country -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("country", (Serializable) country); // CountryEntity должен быть Serializable
            startActivity(i);
        });

        // --- ИЗМЕНЕНИЕ ИЗБРАННОГО ---
        adapter.setOnFavoriteClickListener(country -> {
            viewModel.updateCountry(country); // предполагается, что флаг избранного уже изменен
        });

        // --- ПЕРЕХОД В ИЗБРАННОЕ ---
        findViewById(R.id.fabFavorites).setOnClickListener(v ->
                startActivity(new Intent(this, FavoritesActivity.class))
        );

        // --- Загрузка данных с API при старте ---
        viewModel.fetchCountriesFromApi();

        // 🔥 ДОБАВЛЕНО: тестируем все остальные endpoинты Mock-сервера
        viewModel.testAllEndpoints();   // теперь в Logcat увидишь и другие запросы
    }
}
