package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.di.ServiceLocator;
import ru.mirea.ivanovrr.lapka.domain.models.User;

/** Экран 01 «Заставка». Коротко показывает марку и открывает вход или главную. */
public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean opened;

    private final Runnable openNext = this::openNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_splash);
        findViewById(R.id.main).setOnClickListener(v -> openNext());
        handler.postDelayed(openNext, 1600);
    }

    private void openNext() {
        if (opened || isFinishing()) {
            return;
        }
        opened = true;
        handler.removeCallbacks(openNext);
        User user = ServiceLocator.getInstance(this).provideGetProfileUseCase().execute();
        Class<?> next = user == null ? AuthActivity.class : MainActivity.class;
        startActivity(new Intent(this, next));
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNext);
        super.onDestroy();
    }
}
