package com.example.country;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.country.R;
import com.example.country.CountryEntity;

import java.util.ArrayList;
import java.util.List;

public class CountryAdapter extends RecyclerView.Adapter<CountryAdapter.CountryViewHolder> {

    private List<CountryEntity> countries = new ArrayList<>();
    private OnItemClickListener clickListener;
    private OnFavoriteClickListener favoriteListener;

    @NonNull
    @Override
    public CountryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_country, parent, false);
        return new CountryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CountryViewHolder holder, int position) {
        CountryEntity country = countries.get(position);
        holder.textName.setText(country.name);
        holder.textCapital.setText(country.capital);
        Glide.with(holder.itemView.getContext())
                .load(country.flag)
                .circleCrop()
                .into(holder.imageFlag);

        holder.toggleFavorite.setChecked(country.isFavorite);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onItemClick(country);
        });

        holder.toggleFavorite.setOnClickListener(v -> {
            if (favoriteListener != null) favoriteListener.onFavoriteClick(country);
        });
    }

    @Override
    public int getItemCount() {
        return countries.size();
    }

    public void setCountries(List<CountryEntity> list) {
        countries = list;
        notifyDataSetChanged();
    }

    static class CountryViewHolder extends RecyclerView.ViewHolder {
        ImageView imageFlag;
        TextView textName, textCapital;
        ToggleButton toggleFavorite;

        public CountryViewHolder(@NonNull View itemView) {
            super(itemView);
            imageFlag = itemView.findViewById(R.id.imageFlagItem);
            textName = itemView.findViewById(R.id.textNameItem);
            textCapital = itemView.findViewById(R.id.textCapitalItem);
            toggleFavorite = itemView.findViewById(R.id.toggleFavoriteItem);
        }
    }

    public interface OnItemClickListener {
        void onItemClick(CountryEntity country);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(CountryEntity country);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.favoriteListener = listener;
    }
}
