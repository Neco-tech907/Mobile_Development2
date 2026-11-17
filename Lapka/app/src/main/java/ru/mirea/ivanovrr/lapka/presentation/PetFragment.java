package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import ru.mirea.ivanovrr.lapka.R;

/** Экран 10. Карточка питомца. */
public class PetFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.buttonBack));
        view.findViewById(R.id.buttonBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        ((TextView) view.findViewById(R.id.textName)).setText(args.getString("name", ""));
        ((TextView) view.findViewById(R.id.textMeta)).setText(args.getString("meta", ""));
        ((TextView) view.findViewById(R.id.textDescription)).setText(args.getString("description", ""));
        ((TextView) view.findViewById(R.id.textShelter)).setText(args.getString("shelterTitle", ""));
        ((TextView) view.findViewById(R.id.textShelterLine)).setText(args.getString("shelterLine", ""));
        String phone = args.getString("phone", "");
        view.findViewById(R.id.buttonContact).setOnClickListener(v -> {
            if (phone.isEmpty()) {
                return;
            }
            String digits = phone.replace(" ", "").replace("–", "").replace("-", "");
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + digits)));
        });
    }
}
