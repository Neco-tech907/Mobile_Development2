package ru.mirea.ivanovrr.lapka;

import android.app.Application;

import com.squareup.picasso.OkHttp3Downloader;
import com.squareup.picasso.Picasso;

import okhttp3.OkHttpClient;
import okhttp3.Request;

/**
 * Настраивает Picasso с корректным User-Agent, чтобы Wikimedia/Wikipedia
 * отдавали иллюстрации пород без ошибки 403.
 */
public class LapkaApplication extends Application {

    private static final String USER_AGENT =
            "Lapka/1.0 (ru.mirea.ivanovrr.lapka; MIREA coursework)";

    @Override
    public void onCreate() {
        super.onCreate();
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request request = chain.request().newBuilder()
                            .header("User-Agent", USER_AGENT)
                            .build();
                    return chain.proceed(request);
                })
                .build();
        Picasso picasso = new Picasso.Builder(this)
                .downloader(new OkHttp3Downloader(client))
                .build();
        try {
            Picasso.setSingletonInstance(picasso);
        } catch (IllegalStateException ignored) {
            // уже инициализирован
        }
    }
}
