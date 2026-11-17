package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import ru.mirea.ivanovrr.lapka.R;

/** Экран 05. Держится на экране, пока модель не назовёт породу. */
public class RecognizingFragment extends Fragment {

    private boolean left;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recognizing, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.recognizingRoot));
        view.findViewById(R.id.buttonBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);
        vm.startRecognition();
        vm.getRecognitionFailed().observe(getViewLifecycleOwner(), failed -> {
            if (Boolean.TRUE.equals(failed)) {
                open(R.id.recognizeFailFragment);
            }
        });
        vm.getRecognition().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                open(R.id.breedFragment);
            }
        });
    }

    private void open(int destination) {
        if (left || getView() == null) {
            return;
        }
        left = true;
        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.recognizingFragment, true)
                .build();
        Navigation.findNavController(requireView()).navigate(destination, null, options);
    }
}
