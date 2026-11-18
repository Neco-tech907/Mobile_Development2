package ru.mirea.ivanovrr.lapka.data.repository;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.data.storage.BreedCollectionStorage;
import ru.mirea.ivanovrr.lapka.data.storage.models.BreedCollectionEntity;
import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedCollectionRepository;

/** Личная коллекция пород: доменная модель BreedCollectionEntry <-> BreedCollectionEntity в Room. */
public class BreedCollectionRepositoryImpl implements BreedCollectionRepository {

    private final BreedCollectionStorage storage;

    public BreedCollectionRepositoryImpl(BreedCollectionStorage storage) {
        this.storage = storage;
    }

    @Override
    public List<BreedCollectionEntry> getEntries(String userId) {
        List<BreedCollectionEntry> result = new ArrayList<>();
        for (BreedCollectionEntity e : storage.getByUser(userId)) {
            result.add(new BreedCollectionEntry(e.breedName, e.status, e.updatedAt));
        }
        return result;
    }

    @Override
    public BreedCollectionEntry getEntry(String userId, String breedName) {
        BreedCollectionEntity e = storage.getOne(userId, breedName);
        if (e == null) return null;
        return new BreedCollectionEntry(e.breedName, e.status, e.updatedAt);
    }

    @Override
    public boolean saveEntry(String userId, BreedCollectionEntry entry) {
        BreedCollectionEntity e = new BreedCollectionEntity();
        e.userId = userId == null ? "" : userId;
        e.breedName = entry.getBreedName();
        e.status = entry.getStatus();
        e.updatedAt = entry.getUpdatedAt();
        return storage.save(e);
    }

    @Override
    public boolean deleteEntry(String userId, String breedName) {
        return storage.delete(userId, breedName);
    }
}
