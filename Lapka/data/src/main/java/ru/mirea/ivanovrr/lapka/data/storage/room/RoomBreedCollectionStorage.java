package ru.mirea.ivanovrr.lapka.data.storage.room;

import android.content.Context;

import java.util.List;

import ru.mirea.ivanovrr.lapka.data.storage.BreedCollectionStorage;
import ru.mirea.ivanovrr.lapka.data.storage.models.BreedCollectionEntity;

/** Личная коллекция пород в Room (статусы и оценки). Вызывается из фонового потока. */
public class RoomBreedCollectionStorage implements BreedCollectionStorage {

    private final BreedCollectionDao dao;

    public RoomBreedCollectionStorage(Context context) {
        this.dao = LapkaDatabase.getInstance(context).breedCollectionDao();
    }

    @Override
    public List<BreedCollectionEntity> getByUser(String userId) {
        return dao.getByUser(userId);
    }

    @Override
    public BreedCollectionEntity getOne(String userId, String breedName) {
        return dao.getOne(userId, breedName);
    }

    @Override
    public boolean save(BreedCollectionEntity entity) {
        return dao.insert(entity) != -1;
    }

    @Override
    public boolean delete(String userId, String breedName) {
        return dao.delete(userId, breedName) > 0;
    }
}
