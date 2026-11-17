package ru.mirea.ivanovrr.lapka.data.network.dto;

/** Ответ https://ru.wikipedia.org/api/rest_v1/page/summary/ */
public class WikiSummary {
    public String type;
    public String title;
    public String extract;
    public Thumbnail thumbnail;

    public static class Thumbnail {
        public String source;
    }
}
