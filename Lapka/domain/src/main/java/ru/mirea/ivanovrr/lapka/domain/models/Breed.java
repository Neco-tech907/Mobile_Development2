package ru.mirea.ivanovrr.lapka.domain.models;

/** Порода животного с параметрами из TheDogAPI / TheCatAPI. */
public class Breed {
    private final String id;
    private final String apiId;
    private final String name;
    private final String englishName;
    private final String species;
    private final String imageUrl;
    private final String weightKg;
    private final double weightMaxKg;
    private final String heightCm;
    private final String lifeSpan;
    private final int lifeMaxYears;
    private final String breedGroup;
    private final String origin;
    private final String temperament;
    private final String description;
    private final boolean popular;

    public Breed(String id,
                 String apiId,
                 String name,
                 String englishName,
                 String species,
                 String imageUrl,
                 String weightKg,
                 double weightMaxKg,
                 String heightCm,
                 String lifeSpan,
                 int lifeMaxYears,
                 String breedGroup,
                 String origin,
                 String temperament,
                 String description,
                 boolean popular) {
        this.id = id == null ? "" : id;
        this.apiId = apiId == null ? "" : apiId;
        this.name = name == null ? "" : name;
        this.englishName = englishName == null ? "" : englishName;
        this.species = species == null ? "" : species;
        this.imageUrl = imageUrl == null ? "" : imageUrl;
        this.weightKg = weightKg == null ? "" : weightKg;
        this.weightMaxKg = weightMaxKg;
        this.heightCm = heightCm == null ? "" : heightCm;
        this.lifeSpan = lifeSpan == null ? "" : lifeSpan;
        this.lifeMaxYears = lifeMaxYears;
        this.breedGroup = breedGroup == null ? "" : breedGroup;
        this.origin = origin == null ? "" : origin;
        this.temperament = temperament == null ? "" : temperament;
        this.description = description == null ? "" : description;
        this.popular = popular;
    }

    public String getId() { return id; }
    public String getApiId() { return apiId; }
    public String getName() { return name; }
    public String getEnglishName() { return englishName; }
    public String getSpecies() { return species; }
    public String getImageUrl() { return imageUrl; }
    public String getWeightKg() { return weightKg; }
    public double getWeightMaxKg() { return weightMaxKg; }
    public String getHeightCm() { return heightCm; }
    public String getLifeSpan() { return lifeSpan; }
    public int getLifeMaxYears() { return lifeMaxYears; }
    public String getBreedGroup() { return breedGroup; }
    public String getOrigin() { return origin; }
    public String getTemperament() { return temperament; }
    public String getDescription() { return description; }
    public boolean isPopular() { return popular; }
}
