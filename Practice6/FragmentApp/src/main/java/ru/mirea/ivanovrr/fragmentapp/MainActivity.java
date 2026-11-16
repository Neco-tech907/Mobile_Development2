package ru.mirea.ivanovrr.fragmentapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Хост списка дел. Фрагмент добавляется кодом, без android:name в разметке,
 * иначе аргумент с номером по списку не дойдёт.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (savedInstanceState == null) {
            Bundle bundle = new Bundle();
            bundle.putInt("my_number_student", 6);
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_container_view, TodoFragment.class, bundle)
                    .commit();
        }
    }
}
