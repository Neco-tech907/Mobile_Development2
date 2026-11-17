package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import ru.mirea.ivanovrr.lapka.R;

/** Экран 07. Возвращает к камере. */
public class RecognizeFailFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recognize_fail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.failRoot));
        View.OnClickListener back = v -> Navigation.findNavController(v).popBackStack();
        view.findViewById(R.id.buttonBack).setOnClickListener(back);
        view.findViewById(R.id.buttonRetry).setOnClickListener(back);
    }
}
