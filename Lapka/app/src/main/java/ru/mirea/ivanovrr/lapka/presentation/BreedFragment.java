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
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.util.Locale;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.BreedArticle;

/** Экран 06. Карточка породы: название, уверенность и статья из Википедии. */
public class BreedFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_breed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.marginTop(view.findViewById(R.id.buttonBack));
        view.findViewById(R.id.buttonBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);
        TextView name = view.findViewById(R.id.textBreedName);
        TextView confidence = view.findViewById(R.id.textConfidence);
        TextView character = view.findViewById(R.id.textCharacter);
        TextView message = view.findViewById(R.id.textSaveMessage);
        ImageView photo = view.findViewById(R.id.imageBreed);
        ImageView paw = view.findViewById(R.id.imagePaw);

        vm.getRecognition().observe(getViewLifecycleOwner(), result -> {
            if (result == null) {
                return;
            }
            int percent = Math.round(result.getConfidence() * 100f);
            confidence.setText(String.format(Locale.getDefault(), "%d%%", percent));
            name.setText(result.getBreedName());
        });
        vm.getBreedArticle().observe(getViewLifecycleOwner(), article -> {
            if (article == null) {
                return;
            }
            character.setText(article.getExtract());
            showPhoto(photo, paw, article.getImageUrl());
        });
        vm.getBreedArticleStatus().observe(getViewLifecycleOwner(), status -> {
            if (status == null || "ready".equals(status)) {
                return;
            }
            showPaw(photo, paw);
            if ("missing".equals(status)) {
                character.setText(R.string.breed_wiki_missing);
            } else if ("offline".equals(status)) {
                character.setText(R.string.breed_wiki_offline);
            } else {
                character.setText(R.string.breed_loading);
            }
        });

        boolean[] waitingSave = {false};
        View save = view.findViewById(R.id.buttonSave);
        save.setOnClickListener(v -> {
            waitingSave[0] = true;
            save.setEnabled(false);
            vm.saveCurrentEncounter();
        });
        vm.getScreenMessage().observe(getViewLifecycleOwner(), text -> {
            if (!waitingSave[0] || text == null) {
                return;
            }
            if (text.startsWith("guest-save")) {
                save.setEnabled(true);
                message.setText(R.string.breed_guest_save);
                message.setVisibility(View.VISIBLE);
            } else if (text.startsWith("saved")) {
                NavOptions options = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setPopUpTo(R.id.recognizeFragment, false, false)
                        .build();
                Navigation.findNavController(view).navigate(R.id.albumFragment, null, options);
            }
        });
    }

    private void showPhoto(ImageView photo, ImageView paw, String url) {
        if (url == null || url.isEmpty()) {
            showPaw(photo, paw);
            return;
        }
        photo.setVisibility(View.INVISIBLE);
        Picasso.get()
                .load(url)
                .fit()
                .centerCrop()
                .into(photo, new Callback() {
                    @Override
                    public void onSuccess() {
                        if (!isAdded()) {
                            return;
                        }
                        photo.setVisibility(View.VISIBLE);
                        paw.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(Exception e) {
                        if (!isAdded()) {
                            return;
                        }
                        showPaw(photo, paw);
                    }
                });
    }

    private void showPaw(ImageView photo, ImageView paw) {
        Picasso.get().cancelRequest(photo);
        photo.setImageDrawable(null);
        photo.setVisibility(View.GONE);
        paw.setVisibility(View.VISIBLE);
    }
}
