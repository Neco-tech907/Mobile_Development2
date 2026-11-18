package ru.mirea.ivanovrr.lapka.data.storage.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Строка таблицы encounters (альбом встреч) в Room, привязанная к user_id. */
@Entity(tableName = "encounters")
public class EncounterEntity {

    @PrimaryKey
    @NonNull
    public String id = "";

    @NonNull
    @ColumnInfo(name = "user_id")
    public String userId = "";

    @ColumnInfo(name = "breed_name")
    public String breedName;

    @ColumnInfo(name = "photo_uri")
    public String photoUri;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "pet_name")
    public String petName;

    public String location;

    public String note;
}
