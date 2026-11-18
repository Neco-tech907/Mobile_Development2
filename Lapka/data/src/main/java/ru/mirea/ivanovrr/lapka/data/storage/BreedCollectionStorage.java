package ru.mirea.ivanovrr.lapka.data.storage;

import java.util.List;

import ru.mirea.ivanovrr.lapka.data.storage.models.BreedCollectionEntity;

public interface BreedCollectionStorage {
    List<BreedCollectionEntity> getByUser(String userId);
    BreedCollectionEntity getOne(String userId, String breedName);
    boolean save(BreedCollectionEntity entity);
    boolean delete(String userId, String breedName);
}
