package ru.mirea.ivanovrr.lapka.data.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

import ru.mirea.ivanovrr.lapka.data.network.dto.PetBreedDto;

/** Общий REST-интерфейс для TheDogAPI и TheCatAPI (/v1/breeds). */
public interface PetApiService {

    @GET("v1/breeds")
    Call<List<PetBreedDto>> getBreeds();
}
