package ru.mirea.ivanovrr.fragmentmanagerapp;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CountryAdapter extends RecyclerView.Adapter<CountryAdapter.CountryViewHolder> {

    interface OnCountryClick {
        void onClick(Country country);
    }

    private final List<Country> items;
    private final OnCountryClick listener;

    CountryAdapter(List<Country> items, OnCountryClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CountryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView view = (TextView) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_country, parent, false);
        return new CountryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CountryViewHolder holder, int position) {
        Country country = items.get(position);
        holder.text.setText(country.getName());
        holder.text.setOnClickListener(v -> listener.onClick(country));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class CountryViewHolder extends RecyclerView.ViewHolder {
        final TextView text;

        CountryViewHolder(@NonNull TextView itemView) {
            super(itemView);
            text = itemView;
        }
    }
}
