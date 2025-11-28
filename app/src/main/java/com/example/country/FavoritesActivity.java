package com.example.country;


import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.country.R;
import com.example.country.CountryEntity;
import com.example.country.CountryMapper;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private CountryViewModel viewModel;
    private CountryAdapter adapter;
    private RecyclerView recycler;
    private TextView textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        recycler = findViewById(R.id.recyclerFavorites);
        textEmpty = findViewById(R.id.textEmptyFavorites);

        adapter = new CountryAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(CountryViewModel.class);

        viewModel.getFavoriteCountries().observe(this, list -> {
            if (list == null || list.isEmpty()) {
                textEmpty.setVisibility(android.view.View.VISIBLE);
                recycler.setVisibility(android.view.View.GONE);
            } else {
                textEmpty.setVisibility(android.view.View.GONE);
                recycler.setVisibility(android.view.View.VISIBLE);

                List listUI = new ArrayList<>();
                for (CountryEntity c : list) {
                    listUI.add(CountryMapper.mapEntityToUI(c));
                }
                adapter.setCountries(list);
            }
        });

        adapter.setOnItemClickListener(country -> {
            // открыть детали страны
            DetailActivity.start(this, country);
        });
    }
}

