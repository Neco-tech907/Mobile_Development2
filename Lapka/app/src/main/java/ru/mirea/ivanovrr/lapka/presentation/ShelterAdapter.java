package ru.mirea.ivanovrr.lapka.presentation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Shelter;

/**
 * Адаптер списка приютов и магазинов. Данные приходят из MainViewModel через LiveData:
 * Activity вызывает setItems, адаптер перерисовывает карточки.
 */
public class ShelterAdapter extends RecyclerView.Adapter<ShelterAdapter.ShelterViewHolder> {

    public interface OnShelterClickListener {
        void onShelterClick(Shelter shelter);
    }

    private List<Shelter> items = new ArrayList<>();
    private OnShelterClickListener listener;

    public void setOnShelterClickListener(OnShelterClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Shelter> shelters) {
        this.items = shelters == null ? new ArrayList<>() : shelters;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShelterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shelter, parent, false);
        return new ShelterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShelterViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** ViewHolder держит ссылки на view карточки, чтобы не искать их при каждой прокрутке. */
    static class ShelterViewHolder extends RecyclerView.ViewHolder {

        private final View photoTile;
        private final ImageView photo;
        private final TextView name;
        private final TextView type;
        private final TextView address;
        private final TextView hours;

        ShelterViewHolder(@NonNull View itemView) {
            super(itemView);
            photoTile = itemView.findViewById(R.id.photoTile);
            photo = itemView.findViewById(R.id.imageShelter);
            name = itemView.findViewById(R.id.textShelterName);
            type = itemView.findViewById(R.id.textShelterType);
            address = itemView.findViewById(R.id.textShelterAddress);
            hours = itemView.findViewById(R.id.textShelterHours);
        }

        void bind(Shelter shelter, OnShelterClickListener listener) {
            name.setText(LapkaFormat.shortName(shelter.getName()));
            type.setText(shelter.getType());
            address.setText(shelter.getAddress());
            hours.setText(LapkaFormat.distance(shelter.getId()));
            boolean shop = shelter.getType() != null && shelter.getType().contains("Магазин");
            type.setBackgroundResource(shop ? R.drawable.bg_chip_outline : R.drawable.bg_chip_accent);
            boolean dark = getBindingAdapterPosition() % 2 == 1;
            photoTile.setBackgroundResource(dark ? R.drawable.bg_tile_dark : R.drawable.bg_tile_light);
            photo.setImageResource(dark ? R.drawable.ic_paw_on_dark : R.drawable.ic_paw_dark);
            if (!dark) {
                photo.setColorFilter(itemView.getContext().getColor(R.color.colorTextPrimary));
            } else {
                photo.clearColorFilter();
            }
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onShelterClick(shelter);
                    return;
                }
                Toast.makeText(v.getContext(),
                        shelter.getName() + "\n" + shelter.getPhone(), Toast.LENGTH_SHORT).show();
            });
        }
    }
}
