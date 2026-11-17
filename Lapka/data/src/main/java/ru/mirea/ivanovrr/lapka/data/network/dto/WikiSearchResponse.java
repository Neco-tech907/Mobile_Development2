package ru.mirea.ivanovrr.lapka.data.network.dto;

import java.util.List;

/** Ответ MediaWiki API list=search. */
public class WikiSearchResponse {
    public Query query;

    public static class Query {
        public List<Hit> search;
    }

    public static class Hit {
        public String title;
    }
}
