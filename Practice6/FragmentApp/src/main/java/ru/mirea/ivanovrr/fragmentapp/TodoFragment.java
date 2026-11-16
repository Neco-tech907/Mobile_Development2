package ru.mirea.ivanovrr.fragmentapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Список дел. Номер по списку приходит аргументом из Activity. */
public class TodoFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_todo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        int numberStudent = requireArguments().getInt("my_number_student");
        Log.d(TodoFragment.class.getSimpleName(), String.valueOf(numberStudent));

        TextView number = view.findViewById(R.id.textNumber);
        number.setText(getString(R.string.student_number, numberStudent));

        RecyclerView recycler = view.findViewById(R.id.recyclerTodos);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(new TodoAdapter(sampleTodos()));
    }

    private static List<Todo> sampleTodos() {
        List<Todo> items = new ArrayList<>();
        items.add(new Todo("Прочитать главу про фрагменты", true));
        items.add(new Todo("Собрать FragmentApp", true));
        items.add(new Todo("Передать номер по списку во фрагмент", true));
        items.add(new Todo("Открыть FragmentManagerApp", false));
        items.add(new Todo("Проверить Result API", false));
        items.add(new Todo("Сдать отчёт по практике 6", false));
        return items;
    }
}
