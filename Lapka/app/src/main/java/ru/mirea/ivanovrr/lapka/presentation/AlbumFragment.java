package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import ru.mirea.ivanovrr.lapka.R;

/** Альбом встреч: сетка из Room с живой сортировкой и переходом на детали встречи. */
public class AlbumFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_album, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.albumRoot));
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        View filled = view.findViewById(R.id.albumFilled);
        View empty = view.findViewById(R.id.albumEmpty);
        TextView count = view.findViewById(R.id.textCount);
        TextView buttonSort = view.findViewById(R.id.buttonSort);
        TextView textEmpty = view.findViewById(R.id.textEmptyAlbum);
        Button buttonEmptyAction = view.findViewById(R.id.buttonEmptyAction);

        EncounterAdapter adapter = new EncounterAdapter(encounter -> {
            Bundle args = new Bundle();
            args.putString(EncounterDetailsFragment.ARG_ENCOUNTER_ID, encounter.getId());
            Navigation.findNavController(view).navigate(R.id.encounterDetailsFragment, args);
        });
        RecyclerView recycler = view.findViewById(R.id.recyclerAlbum);
        recycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        recycler.setAdapter(adapter);

        buttonSort.setOnClickListener(v -> showSortDialog(vm));

        vm.getAlbumSort().observe(getViewLifecycleOwner(), sort -> {
            if (MainViewModel.SORT_OLDEST.equals(sort)) {
                buttonSort.setText(R.string.album_sort_oldest);
            } else if (MainViewModel.SORT_NAME.equals(sort)) {
                buttonSort.setText(R.string.album_sort_name);
            } else {
                buttonSort.setText(R.string.album_sort_newest);
            }
        });

        vm.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            boolean signedIn = user != null;
            textEmpty.setText(signedIn ? R.string.album_empty : R.string.album_empty_guest);
            buttonEmptyAction.setText(signedIn ? R.string.album_recognize : R.string.album_login);
        });

        vm.getSortedEncounters().observe(getViewLifecycleOwner(), encounters -> {
            boolean hasItems = encounters != null && !encounters.isEmpty();
            filled.setVisibility(hasItems ? View.VISIBLE : View.GONE);
            empty.setVisibility(hasItems ? View.GONE : View.VISIBLE);
            adapter.setItems(encounters);
            int size = encounters == null ? 0 : encounters.size();
            count.setText(getResources().getQuantityString(R.plurals.encounters_count, size, size));
        });

        buttonEmptyAction.setOnClickListener(v -> {
            if (vm.getCurrentUser().getValue() == null) {
                startActivity(new Intent(requireContext(), AuthActivity.class));
                requireActivity().finish();
                return;
            }
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openTab(R.id.recognizeFragment);
            }
        });

        vm.refreshLocalData();
    }

    private void showSortDialog(MainViewModel vm) {
        String[] labels = {
                getString(R.string.album_sort_newest),
                getString(R.string.album_sort_oldest),
                getString(R.string.album_sort_name)
        };
        String[] keys = {
                MainViewModel.SORT_NEWEST,
                MainViewModel.SORT_OLDEST,
                MainViewModel.SORT_NAME
        };
        String current = vm.getAlbumSort().getValue();
        int checked = 0;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(current)) {
                checked = i;
                break;
            }
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.album_sort_title)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    vm.setAlbumSort(keys[which]);
                    dialog.dismiss();
                })
                .show();
    }
}
