package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

import ru.mirea.ivanovrr.lapka.R;

/** Промежуточный экран: показывает анализируемое фото, пока TFLite определяет породу. */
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

        View previewFrame = view.findViewById(R.id.previewFrame);
        previewFrame.setClipToOutline(true);
        ImageView preview = view.findViewById(R.id.imagePreview);
        ImageView paw = view.findViewById(R.id.imagePaw);

        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        String path = vm.getPhotoPath();
        if (path != null && !path.isEmpty() && new File(path).isFile()) {
            Picasso.get()
                    .load(new File(path))
                    .fit()
                    .centerCrop()
                    .into(preview, new Callback() {
                        @Override
                        public void onSuccess() {
                            if (!isAdded()) return;
                            preview.setVisibility(View.VISIBLE);
                            paw.setVisibility(View.GONE);
                        }

                        @Override
                        public void onError(Exception e) {
                            // оставляем лапку
                        }
                    });
        }

        if (savedInstanceState == null) {
            vm.startRecognition();
        }

        vm.getRecognitionFailed().observe(getViewLifecycleOwner(), failed -> {
            if (Boolean.TRUE.equals(failed)) {
                open(R.id.recognizeFailFragment);
            }
        });
        vm.getRecognitionResult().observe(getViewLifecycleOwner(), result -> {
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
