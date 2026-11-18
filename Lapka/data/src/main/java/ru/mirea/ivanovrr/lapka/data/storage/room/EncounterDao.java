package ru.mirea.ivanovrr.lapka.data.storage.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import ru.mirea.ivanovrr.lapka.data.storage.models.EncounterEntity;

@Dao
public interface EncounterDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(EncounterEntity encounter);

    @Query("SELECT * FROM encounters WHERE user_id = :userId ORDER BY created_at DESC")
    List<EncounterEntity> getByUser(String userId);

    @Query("UPDATE encounters SET pet_name = :petName, location = :location, note = :note WHERE id = :id AND user_id = :userId")
    int updateDetails(String id, String userId, String petName, String location, String note);

    @Query("DELETE FROM encounters WHERE id = :id AND user_id = :userId")
    int deleteById(String id, String userId);
}
