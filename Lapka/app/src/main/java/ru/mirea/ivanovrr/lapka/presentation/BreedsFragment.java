package ru.mirea.ivanovrr.lapka.presentation;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ru.mirea.ivanovrr.lapka.R;

/**
 * Справочник пород из TheDogAPI и TheCatAPI (Retrofit + Picasso).
 * MediatorLiveData объединяет живой каталог с личной коллекцией и альбомом из Room.
 */
public class BreedsFragment extends Fragment {

    private TextView chipAll;
    private TextView chipDogs;
    private TextView chipCats;
    private TextView chipCollection;
    private TextView chipQuickSmall;
    private TextView chipQuickLong;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_breeds, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.breedsRoot));
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        EditText search = view.findViewById(R.id.editSearch);
        View clearSearch = view.findViewById(R.id.buttonClearSearch);
        TextView buttonCompare = view.findViewById(R.id.buttonCompare);
        TextView textCompareHint = view.findViewById(R.id.textCompareHint);
        TextView textTotalFound = view.findViewById(R.id.textTotalFound);

        chipAll = view.findViewById(R.id.chipAll);
        chipDogs = view.findViewById(R.id.chipDogs);
        chipCats = view.findViewById(R.id.chipCats);
        chipCollection = view.findViewById(R.id.chipCollection);
        chipQuickSmall = view.findViewById(R.id.chipQuickSmall);
        chipQuickLong = view.findViewById(R.id.chipQuickLong);

        RecyclerView recycler = view.findViewById(R.id.recyclerBreeds);
        View progress = view.findViewById(R.id.progressBreeds);
        View layoutError = view.findViewById(R.id.layoutError);
        TextView textError = view.findViewById(R.id.textError);
        View layoutEmpty = view.findViewById(R.id.layoutEmpty);
        TextView textEmpty = view.findViewById(R.id.textEmpty);

        BreedCatalogAdapter adapter = new BreedCatalogAdapter(item -> {
            if (Boolean.TRUE.equals(vm.getCompareMode().getValue())) {
                if (vm.pickForCompare(item.breed)) {
                    Navigation.findNavController(view).navigate(R.id.compareFragment);
                }
                return;
            }
            vm.openBreedFromCatalog(item.breed.getName());
            Navigation.findNavController(view).navigate(R.id.breedFragment);
        });
        recycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        recycler.setAdapter(adapter);

        buttonCompare.setOnClickListener(v -> vm.toggleCompareMode());

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String text = s == null ? "" : s.toString();
                clearSearch.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
                vm.setCatalogQuery(text);
            }
        });
        clearSearch.setOnClickListener(v -> search.setText(""));

        chipAll.setOnClickListener(v -> vm.setCatalogCategory(MainViewModel.CATEGORY_ALL));
        chipDogs.setOnClickListener(v -> vm.setCatalogCategory(MainViewModel.CATEGORY_DOG));
        chipCats.setOnClickListener(v -> vm.setCatalogCategory(MainViewModel.CATEGORY_CAT));
        chipCollection.setOnClickListener(v -> vm.setCatalogCategory(MainViewModel.CATEGORY_COLLECTION));

        chipQuickSmall.setOnClickListener(v -> vm.toggleQuickFilter(MainViewModel.QUICK_SMALL));
        chipQuickLong.setOnClickListener(v -> vm.toggleQuickFilter(MainViewModel.QUICK_LONGLIFE));

        view.findViewById(R.id.buttonRetry).setOnClickListener(v -> vm.loadBreedsCatalog(true));
        view.findViewById(R.id.buttonResetFilter).setOnClickListener(v -> {
            search.setText("");
            vm.setCatalogCategory(MainViewModel.CATEGORY_ALL);
            if (!MainViewModel.QUICK_NONE.equals(vm.getCatalogQuickFilter().getValue())) {
                vm.toggleQuickFilter(vm.getCatalogQuickFilter().getValue());
            }
        });

        vm.getCompareMode().observe(getViewLifecycleOwner(), active ->
                updateCompareBanner(vm, buttonCompare, textCompareHint));
        vm.getCompareSelected().observe(getViewLifecycleOwner(), list ->
                updateCompareBanner(vm, buttonCompare, textCompareHint));

        vm.getCatalogCategory().observe(getViewLifecycleOwner(), this::styleCategoryChips);
        vm.getCatalogQuickFilter().observe(getViewLifecycleOwner(), this::styleQuickChips);

        vm.getCatalogLoading().observe(getViewLifecycleOwner(), loading ->
                updateVisibility(vm, progress, recycler, layoutError, textError, layoutEmpty, textEmpty));
        vm.getCatalogError().observe(getViewLifecycleOwner(), error ->
                updateVisibility(vm, progress, recycler, layoutError, textError, layoutEmpty, textEmpty));
        vm.getCatalogItems().observe(getViewLifecycleOwner(), items -> {
            adapter.setItems(items);
            int count = items == null ? 0 : items.size();
            textTotalFound.setText(count > 0 ? getString(R.string.breeds_found_count, count) : "");
            updateVisibility(vm, progress, recycler, layoutError, textError, layoutEmpty, textEmpty);
        });

        vm.refreshLocalData();
        vm.loadBreedsCatalog(false);
    }

    private void updateCompareBanner(MainViewModel vm, TextView buttonCompare, TextView hint) {
        boolean active = Boolean.TRUE.equals(vm.getCompareMode().getValue());
        int count = vm.getCompareSelected().getValue() == null ? 0 : vm.getCompareSelected().getValue().size();
        if (active) {
            buttonCompare.setText(getString(R.string.breeds_compare_cancel, count));
            buttonCompare.setBackgroundResource(R.drawable.bg_chip_accent);
            hint.setText(getString(R.string.breeds_compare_hint, count));
            hint.setVisibility(View.VISIBLE);
        } else {
            buttonCompare.setText(R.string.breeds_compare);
            buttonCompare.setBackgroundResource(R.drawable.bg_chip_outline);
            hint.setVisibility(View.GONE);
        }
    }

    private void updateVisibility(MainViewModel vm,
                                  View progress,
                                  RecyclerView recycler,
                                  View layoutError,
                                  TextView textError,
                                  View layoutEmpty,
                                  TextView textEmpty) {
        boolean loading = Boolean.TRUE.equals(vm.getCatalogLoading().getValue());
        String error = vm.getCatalogError().getValue();
        List<BreedCatalogItem> items = vm.getCatalogItems().getValue();
        String category = vm.getCatalogCategory().getValue();
        boolean hasItems = items != null && !items.isEmpty();

        if (loading && !hasItems) {
            progress.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
            layoutError.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.GONE);
            return;
        }
        progress.setVisibility(View.GONE);

        boolean personal = MainViewModel.CATEGORY_COLLECTION.equals(category)
                || MainViewModel.CATEGORY_WANT.equals(category)
                || MainViewModel.CATEGORY_PET.equals(category);
        if (error != null && !error.isEmpty() && !hasItems && !personal) {
            recycler.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.GONE);
            textError.setText(error);
            layoutError.setVisibility(View.VISIBLE);
            return;
        }
        layoutError.setVisibility(View.GONE);

        if (!hasItems) {
            recycler.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
            if (personal) {
                boolean guest = vm.getCurrentUser().getValue() == null;
                textEmpty.setText(guest
                        ? R.string.breeds_collection_guest
                        : R.string.breeds_collection_empty);
            } else {
                textEmpty.setText(R.string.breeds_empty_search);
            }
            return;
        }
        layoutEmpty.setVisibility(View.GONE);
        recycler.setVisibility(View.VISIBLE);
    }

    private void styleCategoryChips(String active) {
        styleChip(chipAll, MainViewModel.CATEGORY_ALL.equals(active));
        styleChip(chipDogs, MainViewModel.CATEGORY_DOG.equals(active));
        styleChip(chipCats, MainViewModel.CATEGORY_CAT.equals(active));
        boolean col = MainViewModel.CATEGORY_COLLECTION.equals(active)
                || MainViewModel.CATEGORY_WANT.equals(active)
                || MainViewModel.CATEGORY_PET.equals(active);
        styleChip(chipCollection, col);
    }

    private void styleQuickChips(String quick) {
        boolean small = MainViewModel.QUICK_SMALL.equals(quick);
        boolean longLife = MainViewModel.QUICK_LONGLIFE.equals(quick);
        chipQuickSmall.setBackgroundResource(small ? R.drawable.bg_chip_accent : R.drawable.bg_chip_outline);
        chipQuickLong.setBackgroundResource(longLife ? R.drawable.bg_chip_accent : R.drawable.bg_chip_outline);
    }

    private void styleChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_outline);
        chip.setTextColor(requireContext().getColor(selected ? R.color.white : R.color.colorTextPrimary));
    }
}
