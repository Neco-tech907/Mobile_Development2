package ru.mirea.ivanovrr.lapka.domain.models;

/** Краткое описание породы из Википедии. */
public class BreedArticle {
    private final String title;
    private final String extract;
    private final String imageUrl;

    public BreedArticle(String title, String extract, String imageUrl) {
        this.title = title;
        this.extract = extract;
        this.imageUrl = imageUrl == null ? "" : imageUrl;
    }

    public String getTitle() { return title; }
    public String getExtract() { return extract; }
    public String getImageUrl() { return imageUrl; }
}
