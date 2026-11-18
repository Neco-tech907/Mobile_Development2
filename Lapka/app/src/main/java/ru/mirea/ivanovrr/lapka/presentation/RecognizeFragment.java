package ru.mirea.ivanovrr.lapka.presentation;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import ru.mirea.ivanovrr.lapka.R;

/**
 * Экран распознавания: полноразмерное фото через FileProvider или выбор из галереи,
 * затем переход к TFLite-классификации.
 */
public class RecognizeFragment extends Fragment {

    private File pendingCameraFile;

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), saved -> {
                if (Boolean.TRUE.equals(saved) && pendingCameraFile != null
                        && pendingCameraFile.isFile() && pendingCameraFile.length() > 0) {
                    openRecognizing(pendingCameraFile);
                }
            });

    private final ActivityResultLauncher<String> cameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (Boolean.TRUE.equals(granted)) {
                    launchFullResCamera();
                } else {
                    LapkaToast.show(this, R.string.recognize_permission_denied);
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

    private void launchFullResCamera() {
        if (getContext() == null) {
            return;
        }
        pendingCameraFile = photoFile();
        if (pendingCameraFile == null) {
            return;
        }
        String authority = requireContext().getPackageName() + ".fileprovider";
        Uri photoUri = FileProvider.getUriForFile(requireContext(), authority, pendingCameraFile);
        try {
            takePicture.launch(photoUri);
        } catch (ActivityNotFoundException e) {
            LapkaToast.show(this, R.string.recognize_camera_unavailable);
        }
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
        return new File(requireContext().getCacheDir(),
                "lapka-" + System.currentTimeMillis() + ".jpg");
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
