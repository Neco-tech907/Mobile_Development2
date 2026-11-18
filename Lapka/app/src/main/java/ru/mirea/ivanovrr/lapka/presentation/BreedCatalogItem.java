package ru.mirea.ivanovrr.lapka.presentation;

import ru.mirea.ivanovrr.lapka.domain.models.Breed;

/**
 * Элемент справочника пород, собранный MediatorLiveData из двух источников:
 * порода из TheDogAPI / TheCatAPI (сеть) + статус и число встреч из Room (БД).
 */
public final class BreedCatalogItem {
    public final Breed breed;
    public final String status;
    public final int encounterCount;
    public final boolean selectedForCompare;

    public BreedCatalogItem(Breed breed,
                            String status,
                            int encounterCount,
                            boolean selectedForCompare) {
        this.breed = breed;
        this.status = status == null ? "" : status;
        this.encounterCount = encounterCount;
        this.selectedForCompare = selectedForCompare;
    }
}
