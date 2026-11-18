package ru.mirea.ivanovrr.lapka.data.network;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import ru.mirea.ivanovrr.lapka.data.BuildConfig;
import ru.mirea.ivanovrr.lapka.data.network.dto.PetBreedDto;

/**
 * Сетевой клиент на Retrofit + Gson для TheDogAPI и TheCatAPI.
 * Методы блокирующие (Call.execute) — вызываются только из фонового потока.
 */
public class NetworkApi {

    public static final String DOG_BASE_URL = "https://api.thedogapi.com/";
    public static final String CAT_BASE_URL = "https://api.thecatapi.com/";

    private final PetApiService dogApi;
    private final PetApiService catApi;

    public NetworkApi() {
        dogApi = buildService(DOG_BASE_URL, BuildConfig.THE_DOG_API_KEY);
        catApi = buildService(CAT_BASE_URL, BuildConfig.THE_CAT_API_KEY);
    }

    private PetApiService buildService(String baseUrl, String apiKey) {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request.Builder builder = chain.request().newBuilder()
                            .header("User-Agent", "Lapka/1.0")
                            .header("Accept", "application/json");
                    if (apiKey != null && !apiKey.isEmpty()) {
                        builder.header("x-api-key", apiKey);
                    }
                    return chain.proceed(builder.build());
                })
                .build();
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PetApiService.class);
    }

    public List<PetBreedDto> getDogBreeds() throws NetworkException {
        return execute(dogApi.getBreeds(), "TheDogAPI /breeds");
    }

    public List<PetBreedDto> getCatBreeds() throws NetworkException {
        return execute(catApi.getBreeds(), "TheCatAPI /breeds");
    }

    private <T> T execute(Call<T> call, String endpoint) throws NetworkException {
        Response<T> response;
        try {
            response = call.execute();
        } catch (IOException e) {
            throw new NetworkException("Нет подключения к интернету (" + endpoint + ")", e);
        } catch (RuntimeException e) {
            throw new NetworkException("Некорректный ответ сервера (" + endpoint + ")", e);
        }
        if (!response.isSuccessful()) {
            throw new NetworkException("Сервер ответил ошибкой " + response.code()
                    + " (" + endpoint + ")", null);
        }
        if (response.body() == null) {
            throw new NetworkException("Пустой ответ сервера (" + endpoint + ")", null);
        }
        return response.body();
    }
}
