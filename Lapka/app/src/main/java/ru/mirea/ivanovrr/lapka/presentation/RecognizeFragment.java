package ru.mirea.ivanovrr.lapka.presentation;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import ru.mirea.ivanovrr.lapka.R;

/** Экран 04: камера, снимок или галерея, затем распознавание. */
public class RecognizeFragment extends Fragment {

    private final ActivityResultLauncher<Void> takePreview =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    saveCamera(bitmap);
                }
            });

    private final ActivityResultLauncher<String> cameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    takePreview.launch(null);
                }
            });

    private final ActivityResultLauncher<String> pickGallery =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    saveGallery(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recognize, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.recognizeRoot));
        view.findViewById(R.id.buttonTakePhoto).setOnClickListener(v ->
                cameraPermission.launch(android.Manifest.permission.CAMERA));
        view.findViewById(R.id.buttonGallery).setOnClickListener(v -> pickGallery.launch("image/*"));
    }

    private void saveCamera(Bitmap bitmap) {
        File file = photoFile();
        if (file == null) {
            return;
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)) {
                return;
            }
        } catch (IOException e) {
            return;
        }
        openRecognizing(file);
    }

    private void saveGallery(Uri uri) {
        File file = photoFile();
        if (file == null || getContext() == null) {
            return;
        }
        try (InputStream in = requireContext().getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(file)) {
            if (in == null) {
                return;
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) >= 0) {
                out.write(buffer, 0, read);
            }
        } catch (IOException e) {
            return;
        }
        openRecognizing(file);
    }

    private File photoFile() {
        if (getContext() == null) {
            return null;
        }
        return new File(requireContext().getCacheDir(), "lapka-" + System.currentTimeMillis() + ".jpg");
    }

    private void openRecognizing(File file) {
        View view = getView();
        if (view == null) {
            return;
        }
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);
        vm.setPhotoPath(file.getAbsolutePath());
        Navigation.findNavController(view).navigate(R.id.recognizingFragment);
    }
}
