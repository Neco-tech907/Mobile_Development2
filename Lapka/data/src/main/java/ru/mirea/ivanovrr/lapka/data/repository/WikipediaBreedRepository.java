package ru.mirea.ivanovrr.lapka.data.repository;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import ru.mirea.ivanovrr.lapka.data.network.NetworkException;
import ru.mirea.ivanovrr.lapka.data.network.WikiSearchApi;
import ru.mirea.ivanovrr.lapka.data.network.WikiSummaryApi;
import ru.mirea.ivanovrr.lapka.data.network.dto.WikiSearchResponse;
import ru.mirea.ivanovrr.lapka.data.network.dto.WikiSummary;
import ru.mirea.ivanovrr.lapka.domain.models.BreedArticle;
import ru.mirea.ivanovrr.lapka.domain.models.DataException;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedArticleRepository;

/**
 * Сначала статья по имени породы, если её нет — поиск «имя порода».
 * Свой текст остаётся на экране, когда Википедия не ответила.
 */
public class WikipediaBreedRepository implements BreedArticleRepository {

    private static final String AGENT = "Lapka/1.0 (ru.mirea.ivanovrr.lapka; MIREA coursework)";
    private static final String SUMMARY_URL = "https://ru.wikipedia.org/api/rest_v1/";
    private static final String SEARCH_URL = "https://ru.wikipedia.org/";

    private static final Map<String, String> TITLES = new HashMap<>();

    static {
        TITLES.put("шпиц", "Померанский шпиц");
        TITLES.put("лабрадор", "Лабрадор-ретривер");
    }

    private final WikiSummaryApi summaryApi;
    private final WikiSearchApi searchApi;

    public WikipediaBreedRepository() {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request request = chain.request().newBuilder()
                            .header("User-Agent", AGENT)
                            .header("Api-User-Agent", AGENT)
                            .build();
                    return chain.proceed(request);
                })
                .build();
        summaryApi = new Retrofit.Builder()
                .baseUrl(SUMMARY_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WikiSummaryApi.class);
        searchApi = new Retrofit.Builder()
                .baseUrl(SEARCH_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WikiSearchApi.class);
    }

    @Override
    public BreedArticle load(String breedName) {
        String name = breedName.trim();
        String preferred = TITLES.getOrDefault(name.toLowerCase(Locale.ROOT), name);
        try {
            BreedArticle direct = articleFromTitle(preferred);
            if (direct != null) {
                return direct;
            }
            if (!preferred.equals(name)) {
                BreedArticle bySpokenName = articleFromTitle(name);
                if (bySpokenName != null) {
                    return bySpokenName;
                }
            }
            String found = searchTitle(name + " порода");
            if (found == null) {
                return null;
            }
            return articleFromTitle(found);
        } catch (NetworkException error) {
            throw new DataException(error.getMessage(), error);
        }
    }

    private BreedArticle articleFromTitle(String title) throws NetworkException {
        Response<WikiSummary> response;
        try {
            response = summaryApi.summary(title.replace(' ', '_')).execute();
        } catch (IOException error) {
            throw new NetworkException("Нет подключения к Википедии", error);
        }
        if (response.code() == 404) {
            return null;
        }
        if (!response.isSuccessful() || response.body() == null) {
            throw new NetworkException("Википедия ответила ошибкой " + response.code(), null);
        }
        WikiSummary summary = response.body();
        if ("disambiguation".equals(summary.type)) {
            return null;
        }
        if (summary.extract == null || summary.extract.trim().isEmpty()) {
            return null;
        }
        String image = "";
        if (summary.thumbnail != null && summary.thumbnail.source != null) {
            image = summary.thumbnail.source;
        }
        String shown = summary.title == null || summary.title.isEmpty() ? title : summary.title;
        return new BreedArticle(shown, summary.extract.trim(), image);
    }

    private String searchTitle(String query) throws NetworkException {
        Response<WikiSearchResponse> response;
        try {
            response = searchApi.search("query", "search", query, "json", 1, 1).execute();
        } catch (IOException error) {
            throw new NetworkException("Нет подключения к Википедии", error);
        }
        if (!response.isSuccessful() || response.body() == null
                || response.body().query == null
                || response.body().query.search == null
                || response.body().query.search.isEmpty()) {
            return null;
        }
        return response.body().query.search.get(0).title;
    }
}
