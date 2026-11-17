package ru.mirea.ivanovrr.lapka.domain.repository;

import ru.mirea.ivanovrr.lapka.domain.models.RecognitionResult;

/** Распознавание породы моделью TensorFlow Lite. null — фото не про собаку или кошку. */
public interface BreedRecognitionRepository {
    RecognitionResult recognize(String photoUri);
}
