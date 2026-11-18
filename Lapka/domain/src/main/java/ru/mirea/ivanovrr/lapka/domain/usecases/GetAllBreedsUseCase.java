package ru.mirea.ivanovrr.lapka.domain.usecases;

import java.util.List;

import ru.mirea.ivanovrr.lapka.domain.models.Breed;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedRepository;

/** Загружает справочник пород собак и кошек из внешнего JSON-сервиса. */
public class GetAllBreedsUseCase {
    private final BreedRepository breedRepository;

    public GetAllBreedsUseCase(BreedRepository breedRepository) {
        this.breedRepository = breedRepository;
    }

    public List<Breed> execute() {
        return breedRepository.getAllBreeds();
    }
}
