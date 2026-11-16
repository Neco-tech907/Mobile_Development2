package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Shelter;

/** Список приютов. Пункт открывает карточку через граф навигации. */
public class SheltersFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelters, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        ShelterAdapter adapter = new ShelterAdapter();
        adapter.setOnShelterClickListener(shelter ->
                Navigation.findNavController(view).navigate(R.id.shelterDetailsFragment, detailsArgs(shelter)));
        RecyclerView recycler = view.findViewById(R.id.recyclerShelters);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        vm.getShelters().observe(getViewLifecycleOwner(), adapter::setItems);
        vm.loadShelters();

        view.findViewById(R.id.buttonOpenLab).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.labFragment));
    }

    private static Bundle detailsArgs(Shelter shelter) {
        Bundle args = new Bundle();
        put(args, "name", shelter.getName());
        put(args, "type", shelter.getType());
        put(args, "address", shelter.getAddress());
        put(args, "phone", shelter.getPhone());
        put(args, "hours", shelter.getWorkingHours());
        put(args, "image", shelter.getImageUrl());
        return args;
    }

    private static void put(Bundle args, String key, String value) {
        args.putString(key, value == null ? "" : value);
    }
}
