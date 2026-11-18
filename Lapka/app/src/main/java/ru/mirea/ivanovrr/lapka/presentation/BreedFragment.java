package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Breed;
import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;
import ru.mirea.ivanovrr.lapka.domain.models.RecognitionResult;

/**
 * Единая карточка породы (из каталога TheDogAPI/TheCatAPI и после TFLite-распознавания).
 * Объединяет сеть (API + Википедия) и Room (статусы и встречи).
 */
public class BreedFragment extends Fragment {

    private String lastPhotoSource = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_breed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.marginTop(view.findViewById(R.id.buttonBack));

        View bottomActions = view.findViewById(R.id.bottomActions);
        int baseBottom = bottomActions.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(bottomActions, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(),
                    baseBottom + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(bottomActions);

        view.findViewById(R.id.buttonBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        TextView textName = view.findViewById(R.id.textBreedName);
        TextView textEnglishName = view.findViewById(R.id.textEnglishName);
        View layoutConfidence = view.findViewById(R.id.layoutConfidence);
        TextView textConfidence = view.findViewById(R.id.textConfidence);
        TextView textSpeciesChip = view.findViewById(R.id.textSpeciesChip);
        TextView textEncounterBadge = view.findViewById(R.id.textEncounterBadge);
        View layoutAlternatives = view.findViewById(R.id.layoutAlternatives);
        LinearLayout containerAlternatives = view.findViewById(R.id.containerAlternatives);

        View layoutMetrics = view.findViewById(R.id.layoutMetrics);
        TextView textWeight = view.findViewById(R.id.textWeight);
        TextView textHeight = view.findViewById(R.id.textHeight);
        TextView textLifeSpan = view.findViewById(R.id.textLifeSpan);

        View cardCatalogInfo = view.findViewById(R.id.cardCatalogInfo);
        TextView textTemperament = view.findViewById(R.id.textTemperament);
        TextView textGroupOrigin = view.findViewById(R.id.textGroupOrigin);

        TextView textWikiHeader = view.findViewById(R.id.textWikiHeader);
        TextView textWiki = view.findViewById(R.id.textWiki);

        TextView buttonStatusWant = view.findViewById(R.id.buttonStatusWant);
        TextView buttonStatusPet = view.findViewById(R.id.buttonStatusPet);

        TextView textSaveMessage = view.findViewById(R.id.textSaveMessage);
        ImageView imageBreed = view.findViewById(R.id.imageBreed);
        ImageView imagePaw = view.findViewById(R.id.imagePaw);
        Button buttonSave = view.findViewById(R.id.buttonSave);
        Button buttonCompare = view.findViewById(R.id.buttonCompareBreed);

        buttonStatusWant.setOnClickListener(v -> {
            BreedDetailState s = vm.getBreedDetailState().getValue();
            if (s != null) vm.setBreedStatus(s.breedName, BreedCollectionEntry.STATUS_WANT);
        });
        buttonStatusPet.setOnClickListener(v -> {
            BreedDetailState s = vm.getBreedDetailState().getValue();
            if (s != null) vm.setBreedStatus(s.breedName, BreedCollectionEntry.STATUS_PET);
        });
        buttonSave.setOnClickListener(v -> askSaveWithDetails(vm, textSaveMessage));
        buttonCompare.setOnClickListener(v -> {
            BreedDetailState s = vm.getBreedDetailState().getValue();
            if (s != null && s.catalogBreed != null) {
                vm.startCompareWith(s.catalogBreed);
                LapkaToast.show(this, R.string.breed_compare_pick_second);
                Navigation.findNavController(view).popBackStack(R.id.breedsFragment, false);
            }
        });

        vm.getBreedDetailState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            textName.setText(state.breedName);
            Breed b = state.catalogBreed;

            if (b != null && !b.getEnglishName().isEmpty()
                    && !b.getEnglishName().equalsIgnoreCase(state.breedName)) {
                textEnglishName.setText(b.getEnglishName());
                textEnglishName.setVisibility(View.VISIBLE);
            } else {
                textEnglishName.setVisibility(View.GONE);
            }

            // Уверенность (TFLite) или вид (каталог)
            if (state.fromRecognition && state.confidence >= 0f) {
                layoutConfidence.setVisibility(View.VISIBLE);
                textSpeciesChip.setVisibility(View.GONE);
                int percent = Math.round(state.confidence * 100f);
                textConfidence.setText(String.format(Locale.getDefault(), "%d%%", percent));
            } else {
                layoutConfidence.setVisibility(View.GONE);
                if (b != null && !b.getSpecies().isEmpty()) {
                    textSpeciesChip.setText(b.getSpecies());
                    textSpeciesChip.setVisibility(View.VISIBLE);
                } else {
                    textSpeciesChip.setVisibility(View.GONE);
                }
            }

            // Бейдж встреч из Room
            if (state.encounterCount > 0) {
                textEncounterBadge.setVisibility(View.VISIBLE);
                textEncounterBadge.setText(getResources().getQuantityString(
                        R.plurals.breed_met_times, state.encounterCount, state.encounterCount));
            } else {
                textEncounterBadge.setVisibility(View.GONE);
            }

            renderAlternatives(vm, layoutAlternatives, containerAlternatives, state);

            // 3 метрики из TheDogAPI / TheCatAPI
            if (b != null && (!b.getWeightKg().isEmpty() || !b.getHeightCm().isEmpty()
                    || !b.getLifeSpan().isEmpty())) {
                layoutMetrics.setVisibility(View.VISIBLE);
                textWeight.setText(b.getWeightKg().isEmpty() ? "—" : b.getWeightKg());
                textHeight.setText(b.getHeightCm().isEmpty() ? "—" : b.getHeightCm());
                textLifeSpan.setText(b.getLifeSpan().isEmpty() ? "—" : b.getLifeSpan());
            } else {
                layoutMetrics.setVisibility(View.GONE);
            }

            // Характер, группа и страна из API
            if (b != null && (!b.getTemperament().isEmpty() || !b.getBreedGroup().isEmpty()
                    || !b.getOrigin().isEmpty())) {
                cardCatalogInfo.setVisibility(View.VISIBLE);
                textTemperament.setText(b.getTemperament().isEmpty() ? "—" : b.getTemperament());
                StringBuilder meta = new StringBuilder();
                if (!b.getBreedGroup().isEmpty()) meta.append(b.getBreedGroup());
                if (!b.getOrigin().isEmpty()) {
                    if (meta.length() > 0) meta.append(" · ");
                    meta.append(b.getOrigin());
                }
                if (meta.length() > 0) {
                    textGroupOrigin.setText(meta.toString());
                    textGroupOrigin.setVisibility(View.VISIBLE);
                } else {
                    textGroupOrigin.setVisibility(View.GONE);
                }
            } else {
                cardCatalogInfo.setVisibility(View.GONE);
            }

            // Статья Википедии (если нет русской статьи — показываем описание из API)
            if ("ready".equals(state.articleStatus) && state.article != null) {
                textWikiHeader.setText(R.string.breed_about_wiki);
                textWiki.setText(state.article.getExtract());
            } else if ("missing".equals(state.articleStatus)) {
                if (b != null && !b.getDescription().isEmpty()) {
                    textWikiHeader.setText(R.string.breed_about_api);
                    textWiki.setText(b.getDescription());
                } else {
                    textWikiHeader.setText(R.string.breed_about_wiki);
                    textWiki.setText(R.string.breed_wiki_missing);
                }
            } else if ("offline".equals(state.articleStatus)) {
                textWikiHeader.setText(R.string.breed_about_wiki);
                textWiki.setText(R.string.breed_wiki_offline);
            } else {
                textWikiHeader.setText(R.string.breed_about_wiki);
                textWiki.setText(R.string.breed_loading);
            }

            // Статус в коллекции (Room)
            boolean isWant = BreedCollectionEntry.STATUS_WANT.equals(state.status);
            boolean isPet = BreedCollectionEntry.STATUS_PET.equals(state.status);
            buttonStatusWant.setText(isWant ? R.string.breed_status_want_active : R.string.breed_status_want);
            buttonStatusWant.setBackgroundResource(isWant ? R.drawable.bg_chip_accent : R.drawable.bg_chip_outline);
            buttonStatusPet.setText(isPet ? R.string.breed_status_pet_active : R.string.breed_status_pet);
            buttonStatusPet.setBackgroundResource(isPet ? R.drawable.bg_badge_success : R.drawable.bg_chip_outline);
            buttonStatusPet.setTextColor(requireContext().getColor(
                    isPet ? R.color.white : R.color.colorTextPrimary));

            // Фото с цепочкой откатов
            List<String> photoCandidates = resolvePhotoCandidates(state);
            String signature = String.join("|", photoCandidates);
            if (!signature.equals(lastPhotoSource)) {
                lastPhotoSource = signature;
                showPhotoFromCandidates(imageBreed, imagePaw, photoCandidates, 0);
            }

            // Нижняя кнопка
            if (state.fromRecognition) {
                buttonSave.setVisibility(View.VISIBLE);
                buttonCompare.setVisibility(View.GONE);
                buttonSave.setEnabled(!state.encounterSaved);
                buttonSave.setText(state.encounterSaved ? R.string.breed_saved : R.string.breed_save);
            } else {
                buttonSave.setVisibility(View.GONE);
                buttonCompare.setVisibility(b != null ? View.VISIBLE : View.GONE);
            }
        });

        vm.getUiEvent().observe(getViewLifecycleOwner(), event -> {
            if (event == null) return;
            if ("guest-save".equals(event)) {
                textSaveMessage.setText(R.string.breed_guest_save);
                textSaveMessage.setVisibility(View.VISIBLE);
                vm.consumeUiEvent();
            } else if ("guest-collection".equals(event)) {
                textSaveMessage.setText(R.string.breed_guest_collection);
                textSaveMessage.setVisibility(View.VISIBLE);
                vm.consumeUiEvent();
            } else if ("status-want".equals(event)) {
                textSaveMessage.setVisibility(View.GONE);
                LapkaToast.show(this, R.string.breed_status_want_toast);
                vm.consumeUiEvent();
            } else if ("status-pet".equals(event)) {
                textSaveMessage.setVisibility(View.GONE);
                LapkaToast.show(this, R.string.breed_status_pet_toast);
                vm.consumeUiEvent();
            } else if ("status-cleared".equals(event)) {
                LapkaToast.show(this, R.string.breed_status_cleared_toast);
                vm.consumeUiEvent();
            } else if (event.startsWith("error:")) {
                LapkaToast.show(this, event.substring(6));
                vm.consumeUiEvent();
            } else if ("encounter-saved".equals(event)) {
                vm.consumeUiEvent();
                LapkaToast.show(this, R.string.breed_saved_toast);
                NavOptions options = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setPopUpTo(R.id.breedsFragment, false, false)
                        .build();
                Navigation.findNavController(view).navigate(R.id.albumFragment, null, options);
            }
        });
    }

    private void askSaveWithDetails(MainViewModel vm, TextView textSaveMessage) {
        if (vm.getCurrentUser().getValue() == null) {
            textSaveMessage.setText(R.string.breed_guest_save);
            textSaveMessage.setVisibility(View.VISIBLE);
            return;
        }
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_encounter_details, null);
        EditText editPetName = dialogView.findViewById(R.id.editPetName);
        EditText editLocation = dialogView.findViewById(R.id.editLocation);
        EditText editImpression = dialogView.findViewById(R.id.editImpression);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.breed_save_dialog_title)
                .setView(dialogView)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.breed_save_confirm, (dialog, which) -> {
                    String petName = editPetName.getText() == null ? "" : editPetName.getText().toString();
                    String location = editLocation.getText() == null ? "" : editLocation.getText().toString();
                    String impression = editImpression.getText() == null ? "" : editImpression.getText().toString();
                    vm.saveCurrentEncounter(petName, location, impression);
                })
                .show();
    }

    private void renderAlternatives(MainViewModel vm,
                                    View layoutAlternatives,
                                    LinearLayout container,
                                    BreedDetailState state) {
        container.removeAllViews();
        if (!state.fromRecognition || state.alternatives.isEmpty()) {
            layoutAlternatives.setVisibility(View.GONE);
            return;
        }
        layoutAlternatives.setVisibility(View.VISIBLE);
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < state.alternatives.size(); i++) {
            RecognitionResult alt = state.alternatives.get(i);
            TextView chip = new TextView(requireContext());
            int percent = Math.round(alt.getConfidence() * 100f);
            chip.setText(String.format(Locale.getDefault(), "%s · %d%%", alt.getBreedName(), percent));
            chip.setBackgroundResource(R.drawable.bg_chip_outline);
            chip.setTextColor(requireContext().getColor(R.color.colorTextPrimary));
            chip.setTextSize(12f);
            chip.setPadding((int) (12 * density), (int) (6 * density),
                    (int) (12 * density), (int) (6 * density));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) params.setMarginStart((int) (8 * density));
            chip.setLayoutParams(params);
            chip.setOnClickListener(v -> vm.selectRecognitionAlternative(alt));
            container.addView(chip);
        }
    }

    private List<String> resolvePhotoCandidates(BreedDetailState state) {
        List<String> list = new ArrayList<>();
        String catalogUrl = state.catalogBreed != null ? state.catalogBreed.getImageUrl() : null;
        String wikiUrl = state.article != null ? state.article.getImageUrl() : null;
        String localPath = state.fromRecognition ? state.capturedPhotoPath : null;

        if (state.fromRecognition && localPath != null && !localPath.isEmpty()
                && new File(localPath).isFile()) {
            list.add("file:" + localPath);
        }
        if (catalogUrl != null && !catalogUrl.isEmpty()) {
            list.add("url:" + catalogUrl);
        }
        if (wikiUrl != null && !wikiUrl.isEmpty()) {
            list.add("url:" + wikiUrl);
        }
        if (!state.fromRecognition && localPath != null && !localPath.isEmpty()
                && new File(localPath).isFile()) {
            list.add("file:" + localPath);
        }
        return list;
    }

    private void showPhotoFromCandidates(ImageView photo, ImageView paw,
                                         List<String> candidates, int index) {
        if (index >= candidates.size()) {
            showPaw(photo, paw);
            return;
        }
        String source = candidates.get(index);
        RequestCreator request = source.startsWith("file:")
                ? Picasso.get().load(new File(source.substring(5)))
                : Picasso.get().load(source.substring(4));
        request.fit().centerCrop().into(photo, new Callback() {
            @Override
            public void onSuccess() {
                if (!isAdded()) return;
                photo.setVisibility(View.VISIBLE);
                paw.setVisibility(View.GONE);
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded()) return;
                showPhotoFromCandidates(photo, paw, candidates, index + 1);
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
