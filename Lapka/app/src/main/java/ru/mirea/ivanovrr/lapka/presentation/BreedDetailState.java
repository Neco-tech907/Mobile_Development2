package ru.mirea.ivanovrr.lapka.presentation;

import java.util.Collections;
import java.util.List;

import ru.mirea.ivanovrr.lapka.domain.models.Breed;
import ru.mirea.ivanovrr.lapka.domain.models.BreedArticle;
import ru.mirea.ivanovrr.lapka.domain.models.RecognitionResult;

/**
 * Состояние карточки породы, собранное MediatorLiveData из сети (TheDogAPI/TheCatAPI + Википедия)
 * и локальной БД Room (статус и число встреч).
 */
public final class BreedDetailState {
    public final String breedName;
    public final float confidence;
    public final List<RecognitionResult> alternatives;
    public final Breed catalogBreed;
    public final BreedArticle article;
    public final String articleStatus;
    public final String status;
    public final int encounterCount;
    public final boolean fromRecognition;
    public final boolean encounterSaved;
    public final String capturedPhotoPath;

    public BreedDetailState(String breedName,
                            float confidence,
                            List<RecognitionResult> alternatives,
                            Breed catalogBreed,
                            BreedArticle article,
                            String articleStatus,
                            String status,
                            int encounterCount,
                            boolean fromRecognition,
                            boolean encounterSaved,
                            String capturedPhotoPath) {
        this.breedName = breedName == null ? "" : breedName;
        this.confidence = confidence;
        this.alternatives = alternatives == null ? Collections.emptyList() : alternatives;
        this.catalogBreed = catalogBreed;
        this.article = article;
        this.articleStatus = articleStatus == null ? "loading" : articleStatus;
        this.status = status == null ? "" : status;
        this.encounterCount = encounterCount;
        this.fromRecognition = fromRecognition;
        this.encounterSaved = encounterSaved;
        this.capturedPhotoPath = capturedPhotoPath == null ? "" : capturedPhotoPath;
    }
}
