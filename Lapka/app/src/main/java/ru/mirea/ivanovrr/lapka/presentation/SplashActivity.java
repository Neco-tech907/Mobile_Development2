package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ru.mirea.ivanovrr.lapka.R;

/** Заставка. Проверяет сессию через SplashViewModel и открывает вход или главную. */
public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SplashViewModel vm;
    private boolean opened;

    private final Runnable openNext = this::openNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_splash);
        vm = new ViewModelProvider(this, new ViewModelFactory(this)).get(SplashViewModel.class);
        findViewById(R.id.main).setOnClickListener(v -> openNext());
        handler.postDelayed(openNext, 1400);
    }

    private void openNext() {
        if (opened || isFinishing()) {
            return;
        }
        opened = true;
        handler.removeCallbacks(openNext);
        Class<?> next = vm.isSignedIn() ? MainActivity.class : AuthActivity.class;
        startActivity(new Intent(this, next));
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNext);
        super.onDestroy();
    }
}
