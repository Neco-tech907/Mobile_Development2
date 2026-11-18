package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;

/**
 * Детальный экран встречи из альбома: фото, дата, редактируемая заметка,
 * переход к карточке породы и удаление из Room.
 */
public class EncounterDetailsFragment extends Fragment {

    public static final String ARG_ENCOUNTER_ID = "encounterId";

    private String encounterId = "";
    private String currentBreedName = "";
    private boolean fieldsInitialized;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_encounter_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.marginTop(view.findViewById(R.id.buttonBack));
        view.findViewById(R.id.buttonBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        View detailsSheet = view.findViewById(R.id.detailsSheet);
        int baseBottom = detailsSheet.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(detailsSheet, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(),
                    baseBottom + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(detailsSheet);

        encounterId = getArguments() == null ? "" : getArguments().getString(ARG_ENCOUNTER_ID, "");
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        ImageView photo = view.findViewById(R.id.imageEncounter);
        ImageView paw = view.findViewById(R.id.imagePaw);
        TextView textBreed = view.findViewById(R.id.textBreedName);
        TextView textDate = view.findViewById(R.id.textDate);
        EditText editPetName = view.findViewById(R.id.editPetName);
        EditText editLocation = view.findViewById(R.id.editLocation);
        EditText editImpression = view.findViewById(R.id.editImpression);

        vm.getSortedEncounters().observe(getViewLifecycleOwner(), list -> {
            Encounter encounter = vm.findEncounterById(encounterId);
            if (encounter == null) {
                return;
            }
            currentBreedName = encounter.getBreedName();
            textBreed.setText(encounter.getBreedName());
            textDate.setText(LapkaFormat.fullDateTime(encounter.getDateMillis()));
            if (!fieldsInitialized) {
                fieldsInitialized = true;
                editPetName.setText(encounter.getPetName());
                editLocation.setText(encounter.getLocation());
                editImpression.setText(encounter.getNote());
            }
            loadPhoto(photo, paw, encounter.getPhotoUri());
        });

        view.findViewById(R.id.buttonSaveDetails).setOnClickListener(v -> {
            String petName = editPetName.getText() == null ? "" : editPetName.getText().toString();
            String location = editLocation.getText() == null ? "" : editLocation.getText().toString();
            String impression = editImpression.getText() == null ? "" : editImpression.getText().toString();
            vm.updateEncounterDetails(encounterId, petName, location, impression);
        });

        view.findViewById(R.id.buttonOpenBreed).setOnClickListener(v -> {
            if (!currentBreedName.isEmpty()) {
                vm.openBreedFromCatalog(currentBreedName);
                Navigation.findNavController(view).navigate(R.id.breedFragment);
            }
        });

        view.findViewById(R.id.buttonDelete).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.encounter_delete_title)
                        .setMessage(R.string.encounter_delete_message)
                        .setNegativeButton(R.string.dialog_cancel, null)
                        .setPositiveButton(R.string.encounter_delete_confirm,
                                (dialog, which) -> vm.deleteEncounter(encounterId))
                        .show());

        vm.getUiEvent().observe(getViewLifecycleOwner(), event -> {
            if ("note-saved".equals(event)) {
                vm.consumeUiEvent();
                LapkaToast.show(this, R.string.encounter_details_saved);
            } else if ("encounter-deleted".equals(event)) {
                vm.consumeUiEvent();
                LapkaToast.show(this, R.string.encounter_deleted_toast);
                Navigation.findNavController(view).popBackStack();
            }
        });
    }

    private void loadPhoto(ImageView photo, ImageView paw, String path) {
        if (path == null || path.isEmpty() || !new File(path).isFile()) {
            photo.setVisibility(View.GONE);
            paw.setVisibility(View.VISIBLE);
            return;
        }
        Picasso.get()
                .load(new File(path))
                .fit()
                .centerCrop()
                .into(photo, new Callback() {
                    @Override
                    public void onSuccess() {
                        if (!isAdded()) return;
                        photo.setVisibility(View.VISIBLE);
                        paw.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(Exception e) {
                        if (!isAdded()) return;
                        photo.setVisibility(View.GONE);
                        paw.setVisibility(View.VISIBLE);
                    }
                });
    }
}
