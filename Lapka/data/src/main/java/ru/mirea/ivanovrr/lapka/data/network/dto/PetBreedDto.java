package ru.mirea.ivanovrr.lapka.data.network.dto;

import com.google.gson.annotations.SerializedName;

/** Унифицированная модель породы из TheDogAPI и TheCatAPI. */
public class PetBreedDto {
    @SerializedName("id") public String id;
    @SerializedName("name") public String name;
    @SerializedName("life_span") public String lifeSpan;
    @SerializedName("temperament") public String temperament;
    @SerializedName("origin") public String origin;
    @SerializedName("breed_group") public String breedGroup;
    @SerializedName("description") public String description;
    @SerializedName("weight") public MetricRange weight;
    @SerializedName("height") public MetricRange height;
    @SerializedName("image") public PetImageDto image;

    public static class MetricRange {
        @SerializedName("imperial") public String imperial;
        @SerializedName("metric") public String metric;
    }
}
