package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ru.mirea.ivanovrr.lapka.R;

/** Список приютов прошлого занятия. Данные приходят из MainViewModel. */
public class SheltersFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelters, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        MainActivity host = (MainActivity) requireActivity();
        MainViewModel vm = new ViewModelProvider(host, new ViewModelFactory(host)).get(MainViewModel.class);

        ShelterAdapter adapter = new ShelterAdapter();
        adapter.setOnShelterClickListener(shelter -> host.openFragment(ShelterDetailsFragment.newInstance(shelter)));
        RecyclerView recycler = view.findViewById(R.id.recyclerShelters);
        recycler.setLayoutManager(new LinearLayoutManager(host));
        recycler.setAdapter(adapter);

        vm.getShelters().observe(getViewLifecycleOwner(), adapter::setItems);
        vm.loadShelters();

        view.findViewById(R.id.buttonOpenPets).setOnClickListener(v -> host.openFragment(new PetsFragment()));
        view.findViewById(R.id.buttonOpenProfile).setOnClickListener(v -> host.openFragment(new ProfileFragment()));
        view.findViewById(R.id.buttonOpenLab).setOnClickListener(v -> host.openFragment(new LabFragment()));
    }
}
