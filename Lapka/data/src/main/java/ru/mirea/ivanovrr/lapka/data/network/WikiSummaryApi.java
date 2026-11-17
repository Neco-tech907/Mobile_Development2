package ru.mirea.ivanovrr.lapka.data.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

import ru.mirea.ivanovrr.lapka.data.network.dto.WikiSummary;

public interface WikiSummaryApi {
    @GET("page/summary/{title}")
    Call<WikiSummary> summary(@Path("title") String title);
}
