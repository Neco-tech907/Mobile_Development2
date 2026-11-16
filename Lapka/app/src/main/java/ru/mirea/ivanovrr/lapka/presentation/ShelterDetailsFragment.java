package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.squareup.picasso.Picasso;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Shelter;

/** Карточка выбранного приюта. Назад возвращает к списку по бэк-стеку. */
public class ShelterDetailsFragment extends Fragment {

    private static final String ARG_NAME = "name";
    private static final String ARG_TYPE = "type";
    private static final String ARG_ADDRESS = "address";
    private static final String ARG_PHONE = "phone";
    private static final String ARG_HOURS = "hours";
    private static final String ARG_IMAGE = "image";

    static ShelterDetailsFragment newInstance(Shelter shelter) {
        Bundle args = new Bundle();
        args.putString(ARG_NAME, shelter.getName());
        args.putString(ARG_TYPE, shelter.getType());
        args.putString(ARG_ADDRESS, shelter.getAddress());
        args.putString(ARG_PHONE, shelter.getPhone());
        args.putString(ARG_HOURS, shelter.getWorkingHours());
        args.putString(ARG_IMAGE, shelter.getImageUrl());
        ShelterDetailsFragment fragment = new ShelterDetailsFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelter_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        ((TextView) view.findViewById(R.id.textName)).setText(args.getString(ARG_NAME));
        ((TextView) view.findViewById(R.id.textType)).setText(args.getString(ARG_TYPE));
        ((TextView) view.findViewById(R.id.textAddress)).setText(args.getString(ARG_ADDRESS));
        ((TextView) view.findViewById(R.id.textPhone)).setText(args.getString(ARG_PHONE));
        ((TextView) view.findViewById(R.id.textHours)).setText(args.getString(ARG_HOURS));

        ImageView photo = view.findViewById(R.id.imageShelter);
        String imageUrl = args.getString(ARG_IMAGE);
        if (imageUrl == null || imageUrl.isEmpty()) {
            photo.setImageResource(R.drawable.ic_paw_dark);
            return;
        }
        Picasso.get()
                .load(imageUrl)
                .placeholder(R.drawable.ic_paw_dark)
                .error(R.drawable.ic_paw_dark)
                .fit()
                .centerCrop()
                .into(photo);
    }
}
