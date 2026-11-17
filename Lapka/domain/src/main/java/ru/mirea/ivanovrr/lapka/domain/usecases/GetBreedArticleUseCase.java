package ru.mirea.ivanovrr.lapka.domain.usecases;

import ru.mirea.ivanovrr.lapka.domain.models.BreedArticle;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedArticleRepository;

public class GetBreedArticleUseCase {
    private final BreedArticleRepository repository;

    public GetBreedArticleUseCase(BreedArticleRepository repository) {
        this.repository = repository;
    }

    public BreedArticle execute(String breedName) {
        if (breedName == null || breedName.trim().isEmpty()) {
            return null;
        }
        return repository.load(breedName.trim());
    }
}
