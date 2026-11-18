package ru.mirea.ivanovrr.lapka.domain.repository;

import java.util.List;

import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;

/** Личная коллекция пород пользователя (статусы и оценки в Room с привязкой к uid). */
public interface BreedCollectionRepository {
    List<BreedCollectionEntry> getEntries(String userId);
    BreedCollectionEntry getEntry(String userId, String breedName);
    boolean saveEntry(String userId, BreedCollectionEntry entry);
    boolean deleteEntry(String userId, String breedName);
}
