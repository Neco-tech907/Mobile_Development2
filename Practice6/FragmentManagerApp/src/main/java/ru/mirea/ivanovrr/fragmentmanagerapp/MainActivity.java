package ru.mirea.ivanovrr.fragmentmanagerapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Два контейнера: список стран и подробности.
 * Оба фрагмента добавляет FragmentManager, если экран создаётся впервые.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.listContainer, new CountryFragment(), "list")
                    .add(R.id.detailsContainer, new DetailsFragment(), "details")
                    .commit();
        }
    }
}
