package ru.mirea.ivanovrr.lapka.data.storage;

import java.util.List;

import ru.mirea.ivanovrr.lapka.data.storage.models.EncounterEntity;

public interface EncounterStorage {
    boolean save(EncounterEntity encounter);
    boolean updateDetails(String id, String userId, String petName, String location, String note);
    List<EncounterEntity> getByUser(String userId);
    boolean delete(String id, String userId);
}
