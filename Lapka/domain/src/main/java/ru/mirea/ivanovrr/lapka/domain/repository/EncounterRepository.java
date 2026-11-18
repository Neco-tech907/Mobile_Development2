package ru.mirea.ivanovrr.lapka.domain.repository;

import java.util.List;

import ru.mirea.ivanovrr.lapka.domain.models.Encounter;

public interface EncounterRepository {
    boolean saveEncounter(String userId, Encounter encounter);
    boolean updateEncounterDetails(String userId, String encounterId,
                                   String petName, String location, String note);
    List<Encounter> getEncounters(String userId);
    boolean deleteEncounter(String userId, String encounterId);
}
