package ru.mirea.ivanovrr.lapka.data.storage.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import ru.mirea.ivanovrr.lapka.data.storage.models.BreedCollectionEntity;
import ru.mirea.ivanovrr.lapka.data.storage.models.EncounterEntity;

/** База данных приложения: альбом встреч и личная коллекция пород (статусы). */
@Database(
        entities = {EncounterEntity.class, BreedCollectionEntity.class},
        version = 4,
        exportSchema = false
)
public abstract class LapkaDatabase extends RoomDatabase {

    private static final String DB_NAME = "lapka.db";
    private static volatile LapkaDatabase instance;

    public abstract EncounterDao encounterDao();

    public abstract BreedCollectionDao breedCollectionDao();

    public static LapkaDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (LapkaDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    LapkaDatabase.class, DB_NAME)
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return instance;
    }
}
