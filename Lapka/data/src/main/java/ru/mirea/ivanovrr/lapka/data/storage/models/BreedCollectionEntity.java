package ru.mirea.ivanovrr.lapka.data.storage.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

/** Строка таблицы breed_collection: статус породы («Хочу завести» / «Мой питомец»). */
@Entity(tableName = "breed_collection", primaryKeys = {"user_id", "breed_name"})
public class BreedCollectionEntity {

    @NonNull
    @ColumnInfo(name = "user_id")
    public String userId = "";

    @NonNull
    @ColumnInfo(name = "breed_name")
    public String breedName = "";

    @NonNull
    public String status = "";

    @ColumnInfo(name = "updated_at")
    public long updatedAt;
}
