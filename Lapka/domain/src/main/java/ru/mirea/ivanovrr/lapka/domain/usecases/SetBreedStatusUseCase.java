package ru.mirea.ivanovrr.lapka.domain.usecases;

import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;
import ru.mirea.ivanovrr.lapka.domain.models.User;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedCollectionRepository;

/**
 * Устанавливает или снимает статус породы («Хочу завести» / «Мой питомец»).
 * Повторное нажатие на тот же статус снимает его. Для гостя возвращает null.
 */
public class SetBreedStatusUseCase {
    private final BreedCollectionRepository collectionRepository;
    private final AuthRepository authRepository;

    public SetBreedStatusUseCase(BreedCollectionRepository collectionRepository,
                                 AuthRepository authRepository) {
        this.collectionRepository = collectionRepository;
        this.authRepository = authRepository;
    }

    public String execute(String breedName, String targetStatus) {
        User user = authRepository.getCurrentUser();
        if (user == null || breedName == null || breedName.trim().isEmpty()) {
            return null;
        }
        String normalized = breedName.trim();
        BreedCollectionEntry existing = collectionRepository.getEntry(user.getId(), normalized);
        String currentStatus = existing == null ? BreedCollectionEntry.STATUS_NONE : existing.getStatus();

        String nextStatus = targetStatus == null ? BreedCollectionEntry.STATUS_NONE : targetStatus;
        if (nextStatus.equals(currentStatus)) {
            nextStatus = BreedCollectionEntry.STATUS_NONE;
        }
        BreedCollectionEntry updated = new BreedCollectionEntry(
                normalized, nextStatus, System.currentTimeMillis());
        if (updated.isEmpty()) {
            collectionRepository.deleteEntry(user.getId(), normalized);
        } else {
            collectionRepository.saveEntry(user.getId(), updated);
        }
        return nextStatus;
    }
}
