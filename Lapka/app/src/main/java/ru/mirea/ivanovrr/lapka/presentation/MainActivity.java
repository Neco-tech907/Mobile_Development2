package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import ru.mirea.ivanovrr.lapka.R;

/**
 * Хост экранов с Navigation Component.
 * Нижняя панель: Породы, Распознать, Альбом, Профиль.
 * Вложенные карточки (порода, распознавание, детали встречи) скрывают нижнее меню.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = MainActivity.class.getSimpleName();
    public static final String EXTRA_WELCOME_MESSAGE = "extra_welcome_message";

    private NavController navController;
    private TextView toastBanner;
    private final Handler toastHandler = new Handler(Looper.getMainLooper());
    private Runnable hideToastRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "MainActivity created");

        EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_main);

        MainViewModel vm = new ViewModelProvider(this, new ViewModelFactory(this)).get(MainViewModel.class);
        vm.getLoggedOut().observe(this, loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                startActivity(new Intent(this, AuthActivity.class));
                finish();
            }
        });

        View bottomWrap = findViewById(R.id.bottomNavWrap);
        int baseBottom = bottomWrap.getPaddingBottom();
        toastBanner = findViewById(R.id.toastBanner);
        int baseBannerBottom = ((ViewGroup.MarginLayoutParams) toastBanner.getLayoutParams()).bottomMargin;

        ViewCompat.setOnApplyWindowInsetsListener(bottomWrap, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(),
                    baseBottom + bars.bottom);
            ViewGroup.MarginLayoutParams lp =
                    (ViewGroup.MarginLayoutParams) toastBanner.getLayoutParams();
            lp.bottomMargin = baseBannerBottom + bars.bottom;
            toastBanner.setLayoutParams(lp);
            return insets;
        });

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host);
        navController = host.getNavController();
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            boolean topLevel = id == R.id.breedsFragment
                    || id == R.id.recognizeFragment
                    || id == R.id.albumFragment
                    || id == R.id.profileFragment;
            bottomWrap.setVisibility(topLevel ? View.VISIBLE : View.GONE);
            selectTab(id);
            boolean darkTop = id == R.id.breedFragment || id == R.id.encounterDetailsFragment;
            setLightStatusBar(!darkTop);
        });

        findViewById(R.id.navBreeds).setOnClickListener(v -> openTab(R.id.breedsFragment));
        findViewById(R.id.navRecognize).setOnClickListener(v -> openTab(R.id.recognizeFragment));
        findViewById(R.id.navAlbum).setOnClickListener(v -> openTab(R.id.albumFragment));
        findViewById(R.id.navProfile).setOnClickListener(v -> openTab(R.id.profileFragment));

        String welcome = getIntent().getStringExtra(EXTRA_WELCOME_MESSAGE);
        if (welcome != null && !welcome.isEmpty()) {
            showMessage(welcome);
        }
    }

    public void showMessage(CharSequence message) {
        if (toastBanner == null || message == null || message.length() == 0) {
            return;
        }
        if (hideToastRunnable != null) {
            toastHandler.removeCallbacks(hideToastRunnable);
        }
        toastBanner.animate().cancel();
        toastBanner.setText(message);
        if (toastBanner.getVisibility() != View.VISIBLE) {
            toastBanner.setAlpha(0f);
            toastBanner.setTranslationY(24f);
            toastBanner.setVisibility(View.VISIBLE);
        }
        toastBanner.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .start();
        hideToastRunnable = () -> toastBanner.animate()
                .alpha(0f)
                .translationY(16f)
                .setDuration(200)
                .withEndAction(() -> toastBanner.setVisibility(View.GONE))
                .start();
        toastHandler.postDelayed(hideToastRunnable, 2200);
    }

    @Override
    protected void onDestroy() {
        if (hideToastRunnable != null) {
            toastHandler.removeCallbacks(hideToastRunnable);
        }
        super.onDestroy();
    }

    void setLightStatusBar(boolean lightBackground) {
        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(
                getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(lightBackground);
    }

    void openTab(int destinationId) {
        NavOptions.Builder options = new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(R.id.breedsFragment, false, true);
        if (destinationId != R.id.recognizeFragment) {
            options.setRestoreState(true);
        }
        navController.navigate(destinationId, null, options.build());
    }

    private void selectTab(int destinationId) {
        styleTab(R.id.navBreedsBg, R.id.navBreedsIcon, R.id.navBreedsLabel,
                destinationId == R.id.breedsFragment);
        styleTab(R.id.navRecognizeBg, R.id.navRecognizeIcon, R.id.navRecognizeLabel,
                destinationId == R.id.recognizeFragment);
        styleTab(R.id.navAlbumBg, R.id.navAlbumIcon, R.id.navAlbumLabel,
                destinationId == R.id.albumFragment);
        styleTab(R.id.navProfileBg, R.id.navProfileIcon, R.id.navProfileLabel,
                destinationId == R.id.profileFragment);
    }

    private void styleTab(int backgroundId, int iconId, int labelId, boolean selected) {
        View background = findViewById(backgroundId);
        ImageView icon = findViewById(iconId);
        TextView label = findViewById(labelId);
        background.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        int color = getColor(selected ? R.color.colorTextPrimary : R.color.colorTextSecondary);
        icon.setColorFilter(color);
        label.setTextColor(color);
        label.setTypeface(label.getTypeface(),
                selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }
}
