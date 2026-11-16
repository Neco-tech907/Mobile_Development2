package ru.mirea.ivanovrr.resultapifragmentapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/** Отправляет строку другому фрагменту через Fragment Result API. */
public class DataFragment extends Fragment {

    static final String REQUEST_KEY = "requestKey";
    static final String BUNDLE_KEY = "key";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_data, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EditText editText = view.findViewById(R.id.editTextMessage);
        TextView status = view.findViewById(R.id.textStatus);
        view.findViewById(R.id.buttonSend).setOnClickListener(v -> {
            String text = editText.getText().toString().trim();
            if (text.isEmpty()) {
                status.setText(R.string.result_empty);
                return;
            }
            Bundle bundle = new Bundle();
            bundle.putString(BUNDLE_KEY, text);
            getParentFragmentManager().setFragmentResult(REQUEST_KEY, bundle);
            status.setText(getString(R.string.result_sent, text));
        });
        view.findViewById(R.id.buttonOpenSheet).setOnClickListener(v ->
                new BottomSheetFragment().show(getParentFragmentManager(), "sheet"));
    }
}
