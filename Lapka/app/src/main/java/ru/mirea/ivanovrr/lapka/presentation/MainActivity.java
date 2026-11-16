package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.mirea.ivanovrr.lapka.R;

/**
 * Хост Navigation Component. Нижнее меню переключает приюты, питомцев и профиль.
 * Карточка приюта и проверка слоёв открываются поверх и закрываются «Назад».
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = MainActivity.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "MainActivity created");

        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);
        InkHeader.applyInsets(findViewById(R.id.main), findViewById(R.id.header));

        MainViewModel vm = new ViewModelProvider(this, new ViewModelFactory(this)).get(MainViewModel.class);
        vm.getLoggedOut().observe(this, loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                startActivity(new Intent(this, AuthActivity.class));
                finish();
            }
        });

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host);
        NavController navController = host.getNavController();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        NavigationUI.setupWithNavController(bottomNav, navController);
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            boolean topLevel = id == R.id.sheltersFragment
                    || id == R.id.petsFragment
                    || id == R.id.profileFragment;
            bottomNav.setVisibility(topLevel ? View.VISIBLE : View.GONE);
        });
    }
}
