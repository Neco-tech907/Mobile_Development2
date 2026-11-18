package ru.mirea.ivanovrr.lapka.domain.usecases;

import ru.mirea.ivanovrr.lapka.domain.models.User;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.EncounterRepository;

/** Удаляет встречу из альбома авторизованного пользователя. */
public class DeleteEncounterUseCase {
    private final EncounterRepository encounterRepository;
    private final AuthRepository authRepository;

    public DeleteEncounterUseCase(EncounterRepository encounterRepository,
                                  AuthRepository authRepository) {
        this.encounterRepository = encounterRepository;
        this.authRepository = authRepository;
    }

    public boolean execute(String encounterId) {
        User user = authRepository.getCurrentUser();
        if (user == null || encounterId == null || encounterId.trim().isEmpty()) {
            return false;
        }
        return encounterRepository.deleteEncounter(user.getId(), encounterId.trim());
    }
}
