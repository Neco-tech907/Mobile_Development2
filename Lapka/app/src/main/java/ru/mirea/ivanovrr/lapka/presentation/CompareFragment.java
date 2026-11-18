package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.squareup.picasso.Picasso;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Breed;

/** Экран сравнения двух пород из TheDogAPI / TheCatAPI лицом к лицу. */
public class CompareFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_compare, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.compareRoot));
        View.OnClickListener back = v -> Navigation.findNavController(v).popBackStack();
        view.findViewById(R.id.buttonBack).setOnClickListener(back);
        view.findViewById(R.id.buttonDoneCompare).setOnClickListener(back);

        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);
        Breed b1 = vm.getCompareFirst();
        Breed b2 = vm.getCompareSecond();
        if (b1 == null || b2 == null) {
            Navigation.findNavController(view).popBackStack();
            return;
        }

        bindHeader(view, vm, b1, R.id.cardFirst, R.id.tileFirst, R.id.imageFirst, R.id.nameFirst);
        bindHeader(view, vm, b2, R.id.cardSecond, R.id.tileSecond, R.id.imageSecond, R.id.nameSecond);

        LinearLayout table = view.findViewById(R.id.compareTable);
        table.removeAllViews();
        addRow(table, getString(R.string.compare_row_species), val(b1.getSpecies()), val(b2.getSpecies()), true);
        addRow(table, getString(R.string.compare_row_weight), val(b1.getWeightKg()), val(b2.getWeightKg()), true);
        addRow(table, getString(R.string.compare_row_height), val(b1.getHeightCm()), val(b2.getHeightCm()), true);
        addRow(table, getString(R.string.compare_row_life), val(b1.getLifeSpan()), val(b2.getLifeSpan()), true);
        addRow(table, getString(R.string.compare_row_group), val(b1.getBreedGroup()), val(b2.getBreedGroup()), true);
        addRow(table, getString(R.string.compare_row_origin), val(b1.getOrigin()), val(b2.getOrigin()), true);
        addRow(table, getString(R.string.compare_row_temperament), val(b1.getTemperament()), val(b2.getTemperament()), true);
        addRow(table, getString(R.string.compare_row_met),
                vm.getEncounterCountFor(b1.getName()) + " раз",
                vm.getEncounterCountFor(b2.getName()) + " раз",
                false);
    }

    private void bindHeader(View root, MainViewModel vm, Breed breed,
                            int cardId, int tileId, int imageId, int nameId) {
        root.findViewById(tileId).setClipToOutline(true);
        ((TextView) root.findViewById(nameId)).setText(breed.getName());
        ImageView img = root.findViewById(imageId);
        if (!breed.getImageUrl().isEmpty()) {
            Picasso.get()
                    .load(breed.getImageUrl())
                    .placeholder(R.drawable.ic_paw_dark)
                    .error(R.drawable.ic_paw_dark)
                    .fit()
                    .centerCrop()
                    .into(img);
        } else {
            img.setImageResource(R.drawable.ic_paw_dark);
        }
        root.findViewById(cardId).setOnClickListener(v -> {
            vm.openBreedFromCatalog(breed.getName());
            Navigation.findNavController(root).navigate(R.id.breedFragment);
        });
    }

    private void addRow(LinearLayout table, String label, String left, String right, boolean divider) {
        float d = getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (10 * d), 0, (int) (10 * d));

        row.addView(cell(left, R.color.colorTextPrimary, 13f, true, 1.1f));
        row.addView(cell(label, R.color.colorTextSecondary, 11f, false, 0.85f));
        row.addView(cell(right, R.color.colorTextPrimary, 13f, true, 1.1f));
        table.addView(row);

        if (divider) {
            View line = new View(requireContext());
            line.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, (int) d)));
            line.setBackgroundColor(requireContext().getColor(R.color.colorOutline));
            table.addView(line);
        }
    }

    private TextView cell(String text, int colorRes, float sizeSp, boolean bold, float weight) {
        TextView tv = new TextView(requireContext());
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(requireContext().getColor(colorRes));
        tv.setTextSize(sizeSp);
        if (bold) {
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static String val(String s) {
        return s == null || s.trim().isEmpty() ? "—" : s.trim();
    }
}
