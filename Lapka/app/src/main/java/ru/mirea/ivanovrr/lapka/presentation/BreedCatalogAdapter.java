package ru.mirea.ivanovrr.lapka.presentation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;

/** Сетка справочника пород (TheDogAPI/TheCatAPI + Picasso + бейджи из Room). */
public class BreedCatalogAdapter extends RecyclerView.Adapter<BreedCatalogAdapter.Holder> {

    public interface Listener {
        void onBreedClick(BreedCatalogItem item);
    }

    private final Listener listener;
    private List<BreedCatalogItem> items = new ArrayList<>();

    public BreedCatalogAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<BreedCatalogItem> items) {
        this.items = items == null ? new ArrayList<>() : items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_breed_catalog, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final View cardRoot;
        private final View tile;
        private final ImageView photo;
        private final TextView badgeSpecies;
        private final TextView badgeStatus;
        private final TextView badgeMet;
        private final TextView name;
        private final TextView meta;

        Holder(@NonNull View itemView) {
            super(itemView);
            cardRoot = itemView.findViewById(R.id.cardRoot);
            tile = itemView.findViewById(R.id.photoTile);
            photo = itemView.findViewById(R.id.imagePhoto);
            badgeSpecies = itemView.findViewById(R.id.badgeSpecies);
            badgeStatus = itemView.findViewById(R.id.badgeStatus);
            badgeMet = itemView.findViewById(R.id.badgeMet);
            name = itemView.findViewById(R.id.textBreedName);
            meta = itemView.findViewById(R.id.textMeta);
            tile.setClipToOutline(true);
        }

        void bind(BreedCatalogItem item, Listener listener) {
            cardRoot.setBackgroundResource(item.selectedForCompare
                    ? R.drawable.bg_card_selected
                    : R.drawable.bg_card);

            name.setText(item.breed.getName());
            badgeSpecies.setText(item.breed.getSpecies());

            String weight = item.breed.getWeightKg();
            String life = item.breed.getLifeSpan();
            if (!weight.isEmpty() && !life.isEmpty()) {
                meta.setText(weight + " · " + life);
            } else if (!weight.isEmpty()) {
                meta.setText(weight);
            } else if (!life.isEmpty()) {
                meta.setText(life);
            } else {
                meta.setText(item.breed.getSpecies());
            }

            if (BreedCollectionEntry.STATUS_WANT.equals(item.status)) {
                badgeStatus.setVisibility(View.VISIBLE);
                badgeStatus.setText(R.string.badge_status_want);
                badgeStatus.setBackgroundResource(R.drawable.bg_chip_accent);
                badgeStatus.setTextColor(itemView.getContext().getColor(R.color.colorTextPrimary));
            } else if (BreedCollectionEntry.STATUS_PET.equals(item.status)) {
                badgeStatus.setVisibility(View.VISIBLE);
                badgeStatus.setText(R.string.badge_status_pet);
                badgeStatus.setBackgroundResource(R.drawable.bg_badge_success);
                badgeStatus.setTextColor(itemView.getContext().getColor(R.color.white));
            } else {
                badgeStatus.setVisibility(View.GONE);
            }

            if (item.encounterCount > 0) {
                badgeMet.setVisibility(View.VISIBLE);
                badgeMet.setText(item.encounterCount > 1 ? "✓ ×" + item.encounterCount : "✓");
            } else {
                badgeMet.setVisibility(View.GONE);
            }

            String url = item.breed.getImageUrl();
            if (url != null && !url.trim().isEmpty()) {
                photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Picasso.get()
                        .load(url)
                        .placeholder(R.drawable.ic_paw_dark)
                        .error(R.drawable.ic_paw_dark)
                        .fit()
                        .centerCrop()
                        .into(photo);
            } else {
                Picasso.get().cancelRequest(photo);
                photo.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                photo.setImageResource(R.drawable.ic_paw_dark);
            }

            itemView.setOnClickListener(v -> listener.onBreedClick(item));
        }
    }
}
