package ru.mirea.ivanovrr.lapka.domain.usecases;

import ru.mirea.ivanovrr.lapka.domain.models.User;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.EncounterRepository;

/** Обновляет кличку, место и впечатление встречи в альбоме авторизованного пользователя. */
public class UpdateEncounterDetailsUseCase {
    private final EncounterRepository encounterRepository;
    private final AuthRepository authRepository;

    public UpdateEncounterDetailsUseCase(EncounterRepository encounterRepository,
                                         AuthRepository authRepository) {
        this.encounterRepository = encounterRepository;
        this.authRepository = authRepository;
    }

    public boolean execute(String encounterId, String petName, String location, String note) {
        User user = authRepository.getCurrentUser();
        if (user == null || encounterId == null || encounterId.trim().isEmpty()) {
            return false;
        }
        return encounterRepository.updateEncounterDetails(
                user.getId(),
                encounterId.trim(),
                petName == null ? "" : petName.trim(),
                location == null ? "" : location.trim(),
                note == null ? "" : note.trim());
    }
}
