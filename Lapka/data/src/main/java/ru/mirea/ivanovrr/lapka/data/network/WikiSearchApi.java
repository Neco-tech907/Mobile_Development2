package ru.mirea.ivanovrr.lapka.data.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

import ru.mirea.ivanovrr.lapka.data.network.dto.WikiSearchResponse;

public interface WikiSearchApi {
    @GET("w/api.php")
    Call<WikiSearchResponse> search(
            @Query("action") String action,
            @Query("list") String list,
            @Query("srsearch") String query,
            @Query("format") String format,
            @Query("utf8") int utf8,
            @Query("srlimit") int limit
    );
}
