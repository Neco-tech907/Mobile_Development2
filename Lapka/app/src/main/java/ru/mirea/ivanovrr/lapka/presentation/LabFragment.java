package ru.mirea.ivanovrr.lapka.presentation;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ru.mirea.ivanovrr.lapka.R;

/** Прежний экран проверки слоёв. Открывается поверх списка и закрывается «Назад». */
public class LabFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_lab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        TextView log = view.findViewById(R.id.textViewLog);
        TextView textViewUser = view.findViewById(R.id.textViewUser);
        TextView textViewShelter = view.findViewById(R.id.textViewShelter);
        Button buttonAccount = view.findViewById(R.id.buttonAccount);

        ShelterAdapter shelterAdapter = new ShelterAdapter();
        RecyclerView recyclerShelters = view.findViewById(R.id.recyclerShelters);
        recyclerShelters.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerShelters.setAdapter(shelterAdapter);

        PetAdapter petAdapter = new PetAdapter();
        RecyclerView recyclerPets = view.findViewById(R.id.recyclerPets);
        recyclerPets.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerPets.setAdapter(petAdapter);

        vm.getLog().observe(getViewLifecycleOwner(), text -> {
            if (text != null) {
                log.setText(text);
            }
        });
        vm.getShelterDetails().observe(getViewLifecycleOwner(), textViewShelter::setText);
        vm.getShelters().observe(getViewLifecycleOwner(), shelterAdapter::setItems);
        vm.getPets().observe(getViewLifecycleOwner(), petAdapter::setItems);
        vm.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                textViewUser.setText(R.string.main_guest);
                buttonAccount.setText(R.string.main_login);
            } else {
                textViewUser.setText(getString(R.string.main_user, user.getName(), user.getEmail()));
                buttonAccount.setText(R.string.main_logout);
            }
        });

        view.findViewById(R.id.buttonRecognize).setOnClickListener(v -> vm.recognize());
        view.findViewById(R.id.buttonShelters).setOnClickListener(v -> vm.loadShelters());
        view.findViewById(R.id.buttonPets).setOnClickListener(v -> vm.loadPets());
        view.findViewById(R.id.buttonShelterDetails).setOnClickListener(v -> vm.loadShelterDetails());
        view.findViewById(R.id.buttonSaveEncounter).setOnClickListener(v -> vm.saveEncounter());
        view.findViewById(R.id.buttonAlbum).setOnClickListener(v -> vm.loadAlbum());
        view.findViewById(R.id.buttonAddReview).setOnClickListener(v -> vm.addReview());
        view.findViewById(R.id.buttonReviews).setOnClickListener(v -> vm.loadReviews());
        view.findViewById(R.id.buttonProfile).setOnClickListener(v -> vm.loadProfile());
        buttonAccount.setOnClickListener(v -> vm.logout());
    }
}
