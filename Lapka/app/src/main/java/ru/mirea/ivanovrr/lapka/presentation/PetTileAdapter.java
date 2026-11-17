package ru.mirea.ivanovrr.lapka.presentation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Pet;

/** Горизонтальный ряд питомцев на странице приюта. */
public class PetTileAdapter extends RecyclerView.Adapter<PetTileAdapter.Holder> {

    public interface OnPetClickListener {
        void onPetClick(Pet pet);
    }

    private List<Pet> items = new ArrayList<>();
    private OnPetClickListener listener;

    public void setOnPetClickListener(OnPetClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Pet> pets) {
        this.items = pets == null ? new ArrayList<>() : pets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pet_tile, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position), position, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final View tile;
        private final ImageView paw;
        private final TextView name;

        Holder(@NonNull View itemView) {
            super(itemView);
            tile = itemView.findViewById(R.id.photoTile);
            paw = itemView.findViewById(R.id.imagePaw);
            name = itemView.findViewById(R.id.textPetName);
        }

        void bind(Pet pet, int position, OnPetClickListener listener) {
            name.setText(pet.getName());
            boolean dark = position % 2 == 1;
            tile.setBackgroundResource(dark ? R.drawable.bg_tile_dark : R.drawable.bg_tile_light);
            paw.setImageResource(dark ? R.drawable.ic_paw_on_dark : R.drawable.ic_paw_dark);
            if (dark) {
                paw.clearColorFilter();
            } else {
                paw.setColorFilter(itemView.getContext().getColor(R.color.colorTextPrimary));
            }
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPetClick(pet);
                }
            });
        }
    }
}
