package ru.mirea.ivanovrr.lapka.data.storage.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import ru.mirea.ivanovrr.lapka.data.storage.models.BreedCollectionEntity;

@Dao
public interface BreedCollectionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(BreedCollectionEntity entity);

    @Query("SELECT * FROM breed_collection WHERE user_id = :userId ORDER BY updated_at DESC")
    List<BreedCollectionEntity> getByUser(String userId);

    @Query("SELECT * FROM breed_collection WHERE user_id = :userId AND LOWER(breed_name) = LOWER(:breedName) LIMIT 1")
    BreedCollectionEntity getOne(String userId, String breedName);

    @Query("DELETE FROM breed_collection WHERE user_id = :userId AND LOWER(breed_name) = LOWER(:breedName)")
    int delete(String userId, String breedName);
}
