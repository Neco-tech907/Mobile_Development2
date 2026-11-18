package ru.mirea.ivanovrr.lapka.domain.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Результат работы модели TensorFlow Lite: основная порода, уверенность и похожие варианты. */
public class RecognitionResult {
    private final String breedName;
    private final float confidence;
    private final List<RecognitionResult> alternatives;

    public RecognitionResult(String breedName, float confidence) {
        this(breedName, confidence, Collections.emptyList());
    }

    public RecognitionResult(String breedName, float confidence, List<RecognitionResult> alternatives) {
        this.breedName = breedName;
        this.confidence = confidence;
        this.alternatives = alternatives == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(alternatives));
    }

    public String getBreedName() { return breedName; }
    public float getConfidence() { return confidence; }
    public List<RecognitionResult> getAlternatives() { return alternatives; }
}
