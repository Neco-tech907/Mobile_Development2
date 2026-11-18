package ru.mirea.ivanovrr.lapka.domain.models;

/**
 * Запись о породе в личной коллекции пользователя (Room):
 * статус («Хочу завести» / «Мой питомец»).
 */
public class BreedCollectionEntry {
    public static final String STATUS_NONE = "";
    public static final String STATUS_WANT = "want";
    public static final String STATUS_PET = "pet";

    private final String breedName;
    private final String status;
    private final long updatedAt;

    public BreedCollectionEntry(String breedName, String status, long updatedAt) {
        this.breedName = breedName == null ? "" : breedName;
        this.status = status == null ? STATUS_NONE : status;
        this.updatedAt = updatedAt;
    }

    public String getBreedName() { return breedName; }
    public String getStatus() { return status; }
    public long getUpdatedAt() { return updatedAt; }

    public boolean isEmpty() {
        return status.isEmpty();
    }
}
