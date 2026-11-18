package ru.mirea.ivanovrr.lapka.presentation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;

/** Сетка альбома: снимок встречи (асинхронно через Picasso), порода и дата. */
public class EncounterAdapter extends RecyclerView.Adapter<EncounterAdapter.Holder> {

    public interface OnEncounterClickListener {
        void onEncounterClick(Encounter encounter);
    }

    private static final int[] TILES = {
            R.drawable.bg_tile_light,
            R.drawable.bg_tile_dark,
            R.drawable.bg_tile_accent,
            R.drawable.bg_tile_light
    };

    private final OnEncounterClickListener listener;
    private List<Encounter> items = new ArrayList<>();

    public EncounterAdapter(OnEncounterClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Encounter> encounters) {
        this.items = encounters == null ? new ArrayList<>() : encounters;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_encounter, parent, false));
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
        private final ImageView photo;
        private final ImageView paw;
        private final TextView breed;
        private final TextView date;

        Holder(@NonNull View itemView) {
            super(itemView);
            tile = itemView.findViewById(R.id.photoTile);
            photo = itemView.findViewById(R.id.imagePhoto);
            paw = itemView.findViewById(R.id.imagePaw);
            breed = itemView.findViewById(R.id.textBreed);
            date = itemView.findViewById(R.id.textDate);
            tile.setClipToOutline(true);
        }

        void bind(Encounter encounter, int position, OnEncounterClickListener listener) {
            breed.setText(encounter.getBreedName());
            String dateText = LapkaFormat.dayMonth(encounter.getDateMillis());
            if (!encounter.getPetName().trim().isEmpty()) {
                date.setText(encounter.getPetName().trim() + " · " + dateText);
            } else if (!encounter.getLocation().trim().isEmpty()) {
                date.setText(encounter.getLocation().trim() + " · " + dateText);
            } else {
                date.setText(dateText);
            }
            int tileRes = TILES[position % TILES.length];
            tile.setBackgroundResource(tileRes);

            String path = encounter.getPhotoUri();
            File file = path == null || path.isEmpty() ? null : new File(path);
            if (file != null && file.isFile()) {
                photo.setVisibility(View.VISIBLE);
                paw.setVisibility(View.GONE);
                Picasso.get()
                        .load(file)
                        .fit()
                        .centerCrop()
                        .into(photo, new Callback() {
                            @Override
                            public void onSuccess() {
                                // фото загружено
                            }

                            @Override
                            public void onError(Exception e) {
                                showFallbackPaw(tileRes);
                            }
                        });
            } else {
                Picasso.get().cancelRequest(photo);
                showFallbackPaw(tileRes);
            }

            itemView.setOnClickListener(v -> listener.onEncounterClick(encounter));
        }

        private void showFallbackPaw(int tileRes) {
            photo.setImageDrawable(null);
            photo.setVisibility(View.GONE);
            paw.setVisibility(View.VISIBLE);
            boolean dark = tileRes == R.drawable.bg_tile_dark;
            paw.setImageResource(dark ? R.drawable.ic_paw_on_dark : R.drawable.ic_paw_dark);
            if (dark) {
                paw.clearColorFilter();
            } else {
                paw.setColorFilter(itemView.getContext().getColor(R.color.colorTextPrimary));
            }
        }
    }
}
