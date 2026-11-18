package ru.mirea.ivanovrr.lapka.data.network.dto;

import com.google.gson.annotations.SerializedName;

/** DTO фотографии породы из ответа TheDogAPI / TheCatAPI. */
public class PetImageDto {
    @SerializedName("id") public String id;
    @SerializedName("url") public String url;
}
