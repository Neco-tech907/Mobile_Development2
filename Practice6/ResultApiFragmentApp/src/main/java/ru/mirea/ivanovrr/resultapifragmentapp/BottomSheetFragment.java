package ru.mirea.ivanovrr.resultapifragmentapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/** Принимает результат DataFragment по тому же requestKey. */
public class BottomSheetFragment extends BottomSheetDialogFragment {

    private String received = "";
    private TextView textResult;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getParentFragmentManager().setFragmentResultListener(
                DataFragment.REQUEST_KEY,
                this,
                (requestKey, bundle) -> {
                    received = bundle.getString(DataFragment.BUNDLE_KEY, "");
                    Log.d(BottomSheetFragment.class.getSimpleName(), "Get text " + received);
                    if (textResult != null) {
                        textResult.setText(received);
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        textResult = view.findViewById(R.id.textResult);
        if (!received.isEmpty()) {
            textResult.setText(received);
        }
    }
}
