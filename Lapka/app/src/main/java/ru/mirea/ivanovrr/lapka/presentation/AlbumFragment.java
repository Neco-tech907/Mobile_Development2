package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;

/** Экран 11. Пустой альбом или сетка встреч, сначала новые. */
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
        EncounterAdapter adapter = new EncounterAdapter();
        RecyclerView recycler = view.findViewById(R.id.recyclerAlbum);
        recycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        recycler.setAdapter(adapter);

        vm.getEncounters().observe(getViewLifecycleOwner(), encounters -> {
            boolean hasItems = encounters != null && !encounters.isEmpty();
            filled.setVisibility(hasItems ? View.VISIBLE : View.GONE);
            empty.setVisibility(hasItems ? View.GONE : View.VISIBLE);
            adapter.setItems(encounters);
            int size = encounters == null ? 0 : encounters.size();
            count.setText(getResources().getQuantityString(R.plurals.encounters_count, size, size));
        });
        view.findViewById(R.id.buttonRecognize).setOnClickListener(v -> {
            NavOptions options = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(R.id.recognizeFragment, false, true)
                    .build();
            Navigation.findNavController(v).navigate(R.id.recognizeFragment, null, options);
        });
        vm.loadEncounters();
    }
}
