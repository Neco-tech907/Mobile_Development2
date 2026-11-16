package ru.mirea.ivanovrr.fragmentmanagerapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

public class CountryFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_countries, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ShareViewModel viewModel = new ViewModelProvider(requireActivity()).get(ShareViewModel.class);
        RecyclerView recycler = view.findViewById(R.id.recyclerCountries);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(new CountryAdapter(countries(), viewModel::select));
    }

    private static List<Country> countries() {
        return Arrays.asList(
                new Country("Россия", "Москва", "Самое большое государство мира, столица стоит на Москве-реке."),
                new Country("Франция", "Париж", "Столица известна Лувром, Сеной и Эйфелевой башней."),
                new Country("Япония", "Токио", "Островное государство, столица — крупнейшая агломерация мира."),
                new Country("Италия", "Рим", "Столица стоит на Тибре, здесь Колизей и Ватикан."),
                new Country("Египет", "Каир", "Столица стоит на Ниле, рядом плато Гиза с пирамидами."),
                new Country("Бразилия", "Бразилиа", "Столицу построили в глубине страны в XX веке."),
                new Country("Кения", "Найроби", "Столица стоит рядом с национальным парком Найроби."),
                new Country("Австралия", "Канберра", "Столицу выбрали как компромисс между Сиднеем и Мельбурном.")
        );
    }
}
