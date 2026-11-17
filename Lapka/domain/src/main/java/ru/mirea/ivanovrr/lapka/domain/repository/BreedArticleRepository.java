package ru.mirea.ivanovrr.lapka.domain.repository;

import ru.mirea.ivanovrr.lapka.domain.models.BreedArticle;

/** Описание породы из Википедии. null — отдельной статьи нет. */
public interface BreedArticleRepository {
    BreedArticle load(String breedName);
}
