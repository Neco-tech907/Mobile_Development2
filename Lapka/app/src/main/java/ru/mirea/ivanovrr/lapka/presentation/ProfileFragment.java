package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;
import ru.mirea.ivanovrr.lapka.domain.models.User;

/** Профиль: гость видит приглашение войти, пользователь — коллекцию, статусы, настройки и выход. */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);
        View guest = view.findViewById(R.id.profileGuest);
        View userBlock = view.findViewById(R.id.profileUser);
        TextView name = view.findViewById(R.id.textName);
        TextView email = view.findViewById(R.id.textEmail);
        TextView encounters = view.findViewById(R.id.textEncounters);
        TextView wantCount = view.findViewById(R.id.textWantCount);
        TextView petCount = view.findViewById(R.id.textPetCount);
        TextView create = view.findViewById(R.id.textCreate);

        InkHeader.padTop(guest);
        InkHeader.padTop(userBlock);

        String prefix = getString(R.string.profile_no_account) + " ";
        String action = getString(R.string.profile_create);
        SpannableString link = new SpannableString(prefix + action);
        int start = prefix.length();
        link.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), start, link.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        link.setSpan(new ForegroundColorSpan(requireContext().getColor(R.color.colorTextPrimary)),
                start, link.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        create.setText(link);

        view.findViewById(R.id.buttonLogin).setOnClickListener(v -> openAuth(false));
        create.setOnClickListener(v -> openAuth(true));
        view.findViewById(R.id.buttonLogout).setOnClickListener(v -> vm.logout());

        view.findViewById(R.id.cardWant).setOnClickListener(v -> {
            vm.setCatalogCategory(MainViewModel.CATEGORY_WANT);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openTab(R.id.breedsFragment);
            }
        });
        view.findViewById(R.id.cardPets).setOnClickListener(v -> {
            vm.setCatalogCategory(MainViewModel.CATEGORY_PET);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openTab(R.id.breedsFragment);
            }
        });
        view.findViewById(R.id.cardSettings).setOnClickListener(v -> showSettingsDialog(vm));

        vm.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            boolean signedIn = user != null;
            guest.setVisibility(signedIn ? View.GONE : View.VISIBLE);
            userBlock.setVisibility(signedIn ? View.VISIBLE : View.GONE);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).setLightStatusBar(true);
            }
            if (user != null) {
                name.setText(user.getName());
                email.setText(user.getEmail());
            }
        });

        vm.getSortedEncounters().observe(getViewLifecycleOwner(), list ->
                encounters.setText(formatStats(list)));

        vm.getCollection().observe(getViewLifecycleOwner(), list -> {
            int want = 0;
            int pets = 0;
            if (list != null) {
                for (BreedCollectionEntry e : list) {
                    if (BreedCollectionEntry.STATUS_WANT.equals(e.getStatus())) want++;
                    else if (BreedCollectionEntry.STATUS_PET.equals(e.getStatus())) pets++;
                }
            }
            wantCount.setText(String.valueOf(want));
            petCount.setText(String.valueOf(pets));
        });

        vm.getUiEvent().observe(getViewLifecycleOwner(), event -> {
            if ("profile-updated".equals(event)) {
                vm.consumeUiEvent();
                LapkaToast.show(this, R.string.settings_rename_done);
            } else if (event != null && event.startsWith("error:")) {
                vm.consumeUiEvent();
                LapkaToast.show(this, event.substring(6));
            }
        });

        vm.refreshLocalData();
    }

    private void showSettingsDialog(MainViewModel vm) {
        String[] options = {
                getString(R.string.settings_rename),
                getString(R.string.settings_clear_cache),
                getString(R.string.settings_about)
        };
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showRenameDialog(vm);
                    } else if (which == 1) {
                        int removed = clearTempPhotos();
                        LapkaToast.show(this, getString(R.string.settings_cache_cleared, removed));
                    } else {
                        new MaterialAlertDialogBuilder(requireContext())
                                .setTitle(R.string.settings_about)
                                .setMessage(R.string.settings_about_text)
                                .setPositiveButton(R.string.dialog_ok, null)
                                .show();
                    }
                })
                .show();
    }

    private void showRenameDialog(MainViewModel vm) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_input, null);
        TextInputLayout inputLayout = dialogView.findViewById(R.id.inputLayout);
        TextInputEditText editInput = dialogView.findViewById(R.id.editInput);
        inputLayout.setHint(getString(R.string.auth_name_hint));
        User current = vm.getCurrentUser().getValue();
        if (current != null && current.getName() != null) {
            editInput.setText(current.getName());
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_rename_title)
                .setView(dialogView)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.breed_save_confirm, (dialog, which) -> {
                    String newName = editInput.getText() == null ? "" : editInput.getText().toString();
                    vm.updateProfileName(newName);
                })
                .show();
    }

    private int clearTempPhotos() {
        File cacheDir = requireContext().getCacheDir();
        File[] files = cacheDir.listFiles();
        if (files == null) return 0;
        int removed = 0;
        for (File file : files) {
            if (file.isFile() && file.getName().startsWith("lapka-")
                    && file.getName().endsWith(".jpg") && file.delete()) {
                removed++;
            }
        }
        return removed;
    }

    private String formatStats(List<Encounter> list) {
        int total = list == null ? 0 : list.size();
        int unique = MainViewModel.countUniqueBreeds(list);
        String encLabel = getResources().getQuantityString(R.plurals.encounters_count, total, total);
        String breedLabel = getResources().getQuantityString(R.plurals.breeds_opened_count, unique, unique);
        return getString(R.string.profile_stats, encLabel, breedLabel);
    }

    private void openAuth(boolean register) {
        Intent intent = new Intent(requireContext(), AuthActivity.class);
        intent.putExtra(AuthActivity.EXTRA_REGISTER, register);
        startActivity(intent);
        requireActivity().finish();
    }
}
