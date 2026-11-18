package ru.mirea.ivanovrr.lapka.domain.usecases;

import java.util.Collections;
import java.util.List;

import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;
import ru.mirea.ivanovrr.lapka.domain.models.User;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedCollectionRepository;

/** Возвращает все статусы и оценки пород авторизованного пользователя (у гостя список пуст). */
public class GetBreedCollectionUseCase {
    private final BreedCollectionRepository collectionRepository;
    private final AuthRepository authRepository;

    public GetBreedCollectionUseCase(BreedCollectionRepository collectionRepository,
                                     AuthRepository authRepository) {
        this.collectionRepository = collectionRepository;
        this.authRepository = authRepository;
    }

    public List<BreedCollectionEntry> execute() {
        User user = authRepository.getCurrentUser();
        if (user == null) {
            return Collections.emptyList();
        }
        return collectionRepository.getEntries(user.getId());
    }
}
