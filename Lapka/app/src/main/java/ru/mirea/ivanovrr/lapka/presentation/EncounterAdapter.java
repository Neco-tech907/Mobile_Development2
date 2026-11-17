package ru.mirea.ivanovrr.lapka.presentation;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;

/** Сетка альбома: снимок встречи, порода и дата. */
public class EncounterAdapter extends RecyclerView.Adapter<EncounterAdapter.Holder> {

    private static final int[] TILES = {
            R.drawable.bg_tile_light,
            R.drawable.bg_tile_dark,
            R.drawable.bg_tile_accent,
            R.drawable.bg_tile_light
    };

    private List<Encounter> items = new ArrayList<>();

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
        holder.bind(items.get(position), position);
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

        void bind(Encounter encounter, int position) {
            breed.setText(encounter.getBreedName());
            date.setText(LapkaFormat.dayMonth(encounter.getDateMillis()));
            int tileRes = TILES[position % TILES.length];
            tile.setBackgroundResource(tileRes);
            Bitmap bitmap = decodeThumb(encounter.getPhotoUri());
            if (bitmap != null) {
                photo.setImageBitmap(bitmap);
                photo.setVisibility(View.VISIBLE);
                paw.setVisibility(View.GONE);
                return;
            }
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

        private static Bitmap decodeThumb(String path) {
            if (path == null || path.isEmpty()) {
                return null;
            }
            File file = new File(path);
            if (!file.isFile()) {
                return null;
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int sample = 1;
            int maxSide = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxSide / sample > 480) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = Math.max(sample, 1);
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
            if (bitmap == null) {
                return null;
            }
            return rotate(bitmap, file.getAbsolutePath());
        }

        private static Bitmap rotate(Bitmap bitmap, String path) {
            int degrees;
            try {
                ExifInterface exif = new ExifInterface(path);
                int orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                switch (orientation) {
                    case ExifInterface.ORIENTATION_ROTATE_90:
                        degrees = 90;
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_180:
                        degrees = 180;
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_270:
                        degrees = 270;
                        break;
                    default:
                        return bitmap;
                }
            } catch (IOException e) {
                return bitmap;
            }
            Matrix matrix = new Matrix();
            matrix.postRotate(degrees);
            Bitmap rotated = Bitmap.createBitmap(
                    bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            if (rotated != bitmap) {
                bitmap.recycle();
            }
            return rotated;
        }
    }
}
