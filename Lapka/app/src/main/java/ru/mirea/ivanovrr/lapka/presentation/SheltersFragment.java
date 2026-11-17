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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Shelter;

/** Экран 08. Список приютов и магазинов с чипом породы. */
public class SheltersFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelters, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.sheltersRoot));
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        TextView chip = view.findViewById(R.id.textBreedChip);
        TextView places = view.findViewById(R.id.textPlaces);
        chip.setText(vm.getLastBreed());

        ShelterAdapter adapter = new ShelterAdapter();
        adapter.setOnShelterClickListener(shelter -> {
        });
        RecyclerView recycler = view.findViewById(R.id.recyclerShelters);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        vm.getShelters().observe(getViewLifecycleOwner(), shelters -> {
            adapter.setItems(shelters);
            int count = shelters == null ? 0 : shelters.size();
            places.setText(getResources().getQuantityString(R.plurals.places_nearby, count, count));
        });
        vm.loadCatalog();
    }
}
