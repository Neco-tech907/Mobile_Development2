package ru.mirea.ivanovrr.lapka.domain.models;

/** Встреча: сохранённое пользователем распознавание животного с кличкой, местом и впечатлением. */
public class Encounter {
    private final String id;
    private final String breedName;
    private final String photoUri;
    private final long dateMillis;
    private final String petName;
    private final String location;
    private final String note;

    public Encounter(String id, String breedName, String photoUri, long dateMillis,
                     String petName, String location, String note) {
        this.id = id;
        this.breedName = breedName;
        this.photoUri = photoUri;
        this.dateMillis = dateMillis;
        this.petName = petName == null ? "" : petName;
        this.location = location == null ? "" : location;
        this.note = note == null ? "" : note;
    }

    public String getId() { return id; }
    public String getBreedName() { return breedName; }
    public String getPhotoUri() { return photoUri; }
    public long getDateMillis() { return dateMillis; }
    public String getPetName() { return petName; }
    public String getLocation() { return location; }
    public String getNote() { return note; }

    public boolean hasAnyDetails() {
        return !petName.trim().isEmpty()
                || !location.trim().isEmpty()
                || !note.trim().isEmpty();
    }
}
