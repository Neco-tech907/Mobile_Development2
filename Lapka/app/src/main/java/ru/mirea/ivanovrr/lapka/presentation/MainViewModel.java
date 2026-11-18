package ru.mirea.ivanovrr.lapka.presentation;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import ru.mirea.ivanovrr.lapka.domain.models.AuthResult;
import ru.mirea.ivanovrr.lapka.domain.models.Breed;
import ru.mirea.ivanovrr.lapka.domain.models.BreedArticle;
import ru.mirea.ivanovrr.lapka.domain.models.BreedCollectionEntry;
import ru.mirea.ivanovrr.lapka.domain.models.DataException;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;
import ru.mirea.ivanovrr.lapka.domain.models.RecognitionResult;
import ru.mirea.ivanovrr.lapka.domain.models.User;
import ru.mirea.ivanovrr.lapka.domain.usecases.DeleteEncounterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetAllBreedsUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetBreedArticleUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetBreedCollectionUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetEncountersUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetProfileUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.LogoutUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.RecognizeBreedUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.SaveEncounterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.SetBreedStatusUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.UpdateEncounterDetailsUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.UpdateProfileNameUseCase;

/**
 * Общая ViewModel приложения.
 * Объединяет через MediatorLiveData живые данные из TheDogAPI/TheCatAPI + Википедии (Retrofit)
 * с локальной базой Room (альбом встреч и статусы пород).
 */
public class MainViewModel extends ViewModel {

    private static final String TAG = MainViewModel.class.getSimpleName();

    public static final String CATEGORY_ALL = "all";
    public static final String CATEGORY_DOG = "dog";
    public static final String CATEGORY_CAT = "cat";
    public static final String CATEGORY_COLLECTION = "collection";
    public static final String CATEGORY_WANT = "want";
    public static final String CATEGORY_PET = "pet";

    public static final String QUICK_NONE = "";
    public static final String QUICK_SMALL = "small";
    public static final String QUICK_LONGLIFE = "longlife";

    public static final String SORT_NEWEST = "newest";
    public static final String SORT_OLDEST = "oldest";
    public static final String SORT_NAME = "name";

    private final GetProfileUseCase getProfileUseCase;
    private final UpdateProfileNameUseCase updateProfileNameUseCase;
    private final LogoutUseCase logoutUseCase;
    private final RecognizeBreedUseCase recognizeBreedUseCase;
    private final GetAllBreedsUseCase getAllBreedsUseCase;
    private final GetBreedArticleUseCase getBreedArticleUseCase;
    private final SaveEncounterUseCase saveEncounterUseCase;
    private final UpdateEncounterDetailsUseCase updateEncounterDetailsUseCase;
    private final GetEncountersUseCase getEncountersUseCase;
    private final DeleteEncounterUseCase deleteEncounterUseCase;
    private final GetBreedCollectionUseCase getBreedCollectionUseCase;
    private final SetBreedStatusUseCase setBreedStatusUseCase;

    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private final AtomicInteger articleRequestSeq = new AtomicInteger(0);
    private final AtomicInteger recognitionRequestSeq = new AtomicInteger(0);

    // --- Пользователь ---
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loggedOut = new MutableLiveData<>(false);

    // --- Источники: сеть (TheDogAPI + TheCatAPI) и БД (Room) ---
    private final MutableLiveData<List<Breed>> breedsFromNetwork = new MutableLiveData<>();
    private final MutableLiveData<Boolean> catalogLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> catalogError = new MutableLiveData<>();
    private final MutableLiveData<String> catalogCategory = new MutableLiveData<>(CATEGORY_ALL);
    private final MutableLiveData<String> catalogQuickFilter = new MutableLiveData<>(QUICK_NONE);
    private final MutableLiveData<String> catalogQuery = new MutableLiveData<>("");

    private final MutableLiveData<List<BreedCollectionEntry>> collectionFromDb =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<Encounter>> encountersFromDb =
            new MutableLiveData<>(Collections.emptyList());

    // --- Сравнение 2 пород ---
    private final MutableLiveData<Boolean> compareMode = new MutableLiveData<>(false);
    private final MutableLiveData<List<Breed>> compareSelected =
            new MutableLiveData<>(Collections.emptyList());
    private Breed compareFirst;
    private Breed compareSecond;

    // --- MediatorLiveData №1: каталог пород (API + Room + фильтры + режим сравнения) ---
    private final MediatorLiveData<List<BreedCatalogItem>> catalogItems = new MediatorLiveData<>();

    // --- Распознавание TFLite и карточка породы ---
    private volatile String photoPath = "";
    private final MutableLiveData<RecognitionResult> recognitionResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> recognitionFailed = new MutableLiveData<>(false);
    private final MutableLiveData<String> selectedBreedName = new MutableLiveData<>();
    private final MutableLiveData<Float> activeConfidence = new MutableLiveData<>(-1f);
    private final MutableLiveData<List<RecognitionResult>> activeAlternatives =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Boolean> fromRecognition = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> encounterSaved = new MutableLiveData<>(false);
    private final MutableLiveData<BreedArticle> breedArticle = new MutableLiveData<>();
    private final MutableLiveData<String> breedArticleStatus = new MutableLiveData<>("loading");

    // --- MediatorLiveData №2: карточка породы (API + Википедия + Room) ---
    private final MediatorLiveData<BreedDetailState> breedDetailState = new MediatorLiveData<>();

    // --- MediatorLiveData №3: отсортированный альбом ---
    private final MutableLiveData<String> albumSort = new MutableLiveData<>(SORT_NEWEST);
    private final MediatorLiveData<List<Encounter>> sortedEncounters = new MediatorLiveData<>();

    private final MutableLiveData<String> uiEvent = new MutableLiveData<>();

    public MainViewModel(GetProfileUseCase getProfileUseCase,
                         UpdateProfileNameUseCase updateProfileNameUseCase,
                         LogoutUseCase logoutUseCase,
                         RecognizeBreedUseCase recognizeBreedUseCase,
                         GetAllBreedsUseCase getAllBreedsUseCase,
                         GetBreedArticleUseCase getBreedArticleUseCase,
                         SaveEncounterUseCase saveEncounterUseCase,
                         UpdateEncounterDetailsUseCase updateEncounterDetailsUseCase,
                         GetEncountersUseCase getEncountersUseCase,
                         DeleteEncounterUseCase deleteEncounterUseCase,
                         GetBreedCollectionUseCase getBreedCollectionUseCase,
                         SetBreedStatusUseCase setBreedStatusUseCase) {
        Log.d(TAG, "MainViewModel created");
        this.getProfileUseCase = getProfileUseCase;
        this.updateProfileNameUseCase = updateProfileNameUseCase;
        this.logoutUseCase = logoutUseCase;
        this.recognizeBreedUseCase = recognizeBreedUseCase;
        this.getAllBreedsUseCase = getAllBreedsUseCase;
        this.getBreedArticleUseCase = getBreedArticleUseCase;
        this.saveEncounterUseCase = saveEncounterUseCase;
        this.updateEncounterDetailsUseCase = updateEncounterDetailsUseCase;
        this.getEncountersUseCase = getEncountersUseCase;
        this.deleteEncounterUseCase = deleteEncounterUseCase;
        this.getBreedCollectionUseCase = getBreedCollectionUseCase;
        this.setBreedStatusUseCase = setBreedStatusUseCase;

        // MediatorLiveData #1
        catalogItems.addSource(breedsFromNetwork, v -> combineCatalog());
        catalogItems.addSource(collectionFromDb, v -> combineCatalog());
        catalogItems.addSource(encountersFromDb, v -> combineCatalog());
        catalogItems.addSource(catalogCategory, v -> combineCatalog());
        catalogItems.addSource(catalogQuickFilter, v -> combineCatalog());
        catalogItems.addSource(catalogQuery, v -> combineCatalog());
        catalogItems.addSource(compareSelected, v -> combineCatalog());

        // MediatorLiveData #2
        breedDetailState.addSource(selectedBreedName, v -> combineBreedDetail());
        breedDetailState.addSource(breedsFromNetwork, v -> combineBreedDetail());
        breedDetailState.addSource(breedArticle, v -> combineBreedDetail());
        breedDetailState.addSource(breedArticleStatus, v -> combineBreedDetail());
        breedDetailState.addSource(activeConfidence, v -> combineBreedDetail());
        breedDetailState.addSource(activeAlternatives, v -> combineBreedDetail());
        breedDetailState.addSource(fromRecognition, v -> combineBreedDetail());
        breedDetailState.addSource(encounterSaved, v -> combineBreedDetail());
        breedDetailState.addSource(collectionFromDb, v -> combineBreedDetail());
        breedDetailState.addSource(encountersFromDb, v -> combineBreedDetail());

        // MediatorLiveData #3
        sortedEncounters.addSource(encountersFromDb, v -> combineEncounters());
        sortedEncounters.addSource(albumSort, v -> combineEncounters());

        currentUser.setValue(getProfileUseCase.execute());
        refreshLocalData();
        loadBreedsCatalog(false);
    }

    // ---------- Getters ----------

    public LiveData<User> getCurrentUser() { return currentUser; }
    public LiveData<Boolean> getLoggedOut() { return loggedOut; }

    public LiveData<List<Breed>> getAllNetworkBreeds() { return breedsFromNetwork; }
    public LiveData<List<BreedCatalogItem>> getCatalogItems() { return catalogItems; }
    public LiveData<Boolean> getCatalogLoading() { return catalogLoading; }
    public LiveData<String> getCatalogError() { return catalogError; }
    public LiveData<String> getCatalogCategory() { return catalogCategory; }
    public LiveData<String> getCatalogQuickFilter() { return catalogQuickFilter; }

    public LiveData<Boolean> getCompareMode() { return compareMode; }
    public LiveData<List<Breed>> getCompareSelected() { return compareSelected; }
    public Breed getCompareFirst() { return compareFirst; }
    public Breed getCompareSecond() { return compareSecond; }

    public LiveData<RecognitionResult> getRecognitionResult() { return recognitionResult; }
    public LiveData<Boolean> getRecognitionFailed() { return recognitionFailed; }
    public LiveData<BreedDetailState> getBreedDetailState() { return breedDetailState; }

    public LiveData<List<Encounter>> getSortedEncounters() { return sortedEncounters; }
    public LiveData<String> getAlbumSort() { return albumSort; }
    public LiveData<List<BreedCollectionEntry>> getCollection() { return collectionFromDb; }
    public LiveData<String> getUiEvent() { return uiEvent; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String path) { photoPath = path == null ? "" : path; }
    public void consumeUiEvent() { uiEvent.setValue(null); }

    // ---------- Справочник пород (TheDogAPI + TheCatAPI + Room MediatorLiveData) ----------

    public void loadBreedsCatalog(boolean force) {
        if (!force && breedsFromNetwork.getValue() != null && !breedsFromNetwork.getValue().isEmpty()) {
            return;
        }
        catalogLoading.setValue(true);
        catalogError.setValue(null);
        executor.execute(() -> {
            try {
                List<Breed> loaded = getAllBreedsUseCase.execute();
                breedsFromNetwork.postValue(loaded);
                catalogLoading.postValue(false);
                catalogError.postValue(null);
            } catch (DataException e) {
                catalogLoading.postValue(false);
                catalogError.postValue(e.getMessage());
            }
        });
    }

    public void setCatalogCategory(String category) {
        catalogCategory.setValue(category == null ? CATEGORY_ALL : category);
    }

    public void toggleQuickFilter(String filter) {
        String current = catalogQuickFilter.getValue();
        catalogQuickFilter.setValue(filter.equals(current) ? QUICK_NONE : filter);
    }

    public void setCatalogQuery(String query) {
        catalogQuery.setValue(query == null ? "" : query);
    }

    // ---------- Режим сравнения 2 пород ----------

    public void toggleCompareMode() {
        boolean next = !Boolean.TRUE.equals(compareMode.getValue());
        compareMode.setValue(next);
        compareSelected.setValue(Collections.emptyList());
    }

    public void cancelCompareMode() {
        compareMode.setValue(false);
        compareSelected.setValue(Collections.emptyList());
    }

    public void startCompareWith(Breed first) {
        if (first == null) return;
        compareMode.setValue(true);
        compareSelected.setValue(Collections.singletonList(first));
    }

    /** Возвращает true, если набрались 2 породы и пора открывать экран сравнения. */
    public boolean pickForCompare(Breed breed) {
        List<Breed> cur = compareSelected.getValue();
        List<Breed> list = cur == null ? new ArrayList<>() : new ArrayList<>(cur);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(breed.getId())) {
                list.remove(i);
                compareSelected.setValue(list);
                return false;
            }
        }
        list.add(breed);
        if (list.size() >= 2) {
            compareFirst = list.get(0);
            compareSecond = list.get(1);
            compareMode.setValue(false);
            compareSelected.setValue(Collections.emptyList());
            return true;
        }
        compareSelected.setValue(list);
        return false;
    }

    public int getEncounterCountFor(String breedName) {
        return countEncountersByBreed(encountersFromDb.getValue())
                .getOrDefault(normalize(breedName), 0);
    }

    private void combineCatalog() {
        List<Breed> network = breedsFromNetwork.getValue();
        List<BreedCollectionEntry> entries = collectionFromDb.getValue();
        List<Encounter> encounters = encountersFromDb.getValue();
        String category = catalogCategory.getValue();
        String quick = catalogQuickFilter.getValue();
        String rawQuery = catalogQuery.getValue();
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);

        Map<String, BreedCollectionEntry> entryMap = new HashMap<>();
        if (entries != null) {
            for (BreedCollectionEntry e : entries) {
                entryMap.put(normalize(e.getBreedName()), e);
            }
        }
        Map<String, Integer> encounterCounts = countEncountersByBreed(encounters);

        Set<String> compareIds = new HashSet<>();
        List<Breed> selectedList = compareSelected.getValue();
        if (selectedList != null) {
            for (Breed b : selectedList) {
                compareIds.add(b.getId());
            }
        }

        List<Breed> source = new ArrayList<>();
        Set<String> knownNames = new HashSet<>();
        if (network != null) {
            for (Breed breed : network) {
                source.add(breed);
                knownNames.add(normalize(breed.getName()));
            }
        }
        // Если в коллекции есть порода вне сетевого каталога — тоже показываем в личных вкладках
        boolean personalCategory = CATEGORY_COLLECTION.equals(category)
                || CATEGORY_WANT.equals(category)
                || CATEGORY_PET.equals(category);
        if (personalCategory && entries != null) {
            for (BreedCollectionEntry e : entries) {
                String key = normalize(e.getBreedName());
                if (!knownNames.contains(key)) {
                    source.add(new Breed("local-" + key, "", e.getBreedName(), e.getBreedName(),
                            "Питомец", "", "", 0, "", "", 0, "", "", "", "", false));
                    knownNames.add(key);
                }
            }
        }

        List<BreedCatalogItem> result = new ArrayList<>();
        for (Breed breed : source) {
            String key = normalize(breed.getName());
            BreedCollectionEntry entry = entryMap.get(key);
            String status = entry == null ? "" : entry.getStatus();
            int count = encounterCounts.getOrDefault(key, 0);

            if (!matchesCategory(breed, status, count, category)) {
                continue;
            }
            if (QUICK_SMALL.equals(quick) && (breed.getWeightMaxKg() <= 0 || breed.getWeightMaxKg() > 10.0)) {
                continue;
            }
            if (QUICK_LONGLIFE.equals(quick) && breed.getLifeMaxYears() < 15) {
                continue;
            }
            if (!query.isEmpty() && !matchesQuery(breed, query)) {
                continue;
            }
            result.add(new BreedCatalogItem(breed, status, count,
                    compareIds.contains(breed.getId())));
        }
        catalogItems.setValue(result);
    }

    private boolean matchesCategory(Breed breed, String status, int count, String category) {
        if (category == null || CATEGORY_ALL.equals(category)) {
            return true;
        }
        if (CATEGORY_COLLECTION.equals(category)) {
            return !status.isEmpty() || count > 0;
        }
        if (CATEGORY_WANT.equals(category)) {
            return BreedCollectionEntry.STATUS_WANT.equals(status);
        }
        if (CATEGORY_PET.equals(category)) {
            return BreedCollectionEntry.STATUS_PET.equals(status);
        }
        String species = breed.getSpecies().toLowerCase(Locale.ROOT);
        if (CATEGORY_DOG.equals(category)) {
            return species.contains("собак");
        }
        if (CATEGORY_CAT.equals(category)) {
            return species.contains("кош");
        }
        return true;
    }

    private boolean matchesQuery(Breed breed, String query) {
        return breed.getName().toLowerCase(Locale.ROOT).contains(query)
                || breed.getEnglishName().toLowerCase(Locale.ROOT).contains(query)
                || breed.getTemperament().toLowerCase(Locale.ROOT).contains(query)
                || breed.getBreedGroup().toLowerCase(Locale.ROOT).contains(query);
    }

    // ---------- Распознавание TFLite + Карточка породы ----------

    public void startRecognition() {
        int reqId = recognitionRequestSeq.incrementAndGet();
        encounterSaved.setValue(false);
        recognitionResult.setValue(null);
        recognitionFailed.setValue(false);
        fromRecognition.setValue(true);
        activeConfidence.setValue(-1f);
        activeAlternatives.setValue(Collections.emptyList());
        breedArticle.setValue(null);
        breedArticleStatus.setValue("loading");

        String path = photoPath;
        executor.execute(() -> {
            RecognitionResult result = recognizeBreedUseCase.execute(path);
            if (reqId != recognitionRequestSeq.get()) {
                return;
            }
            if (result == null || result.getBreedName() == null || result.getBreedName().isEmpty()) {
                recognitionFailed.postValue(true);
                return;
            }
            selectedBreedName.postValue(result.getBreedName());
            activeConfidence.postValue(result.getConfidence());
            activeAlternatives.postValue(result.getAlternatives());
            recognitionResult.postValue(result);
            recognitionFailed.postValue(false);
            loadWikipediaArticle(result.getBreedName());
        });
    }

    public void openBreedFromCatalog(String breedName) {
        if (breedName == null || breedName.trim().isEmpty()) {
            return;
        }
        fromRecognition.setValue(false);
        encounterSaved.setValue(false);
        activeConfidence.setValue(-1f);
        activeAlternatives.setValue(Collections.emptyList());
        selectedBreedName.setValue(breedName.trim());
        breedArticle.setValue(null);
        breedArticleStatus.setValue("loading");
        loadWikipediaArticle(breedName.trim());
    }

    public void selectRecognitionAlternative(RecognitionResult chosen) {
        if (chosen == null || chosen.getBreedName() == null || chosen.getBreedName().isEmpty()) {
            return;
        }
        RecognitionResult primary = recognitionResult.getValue();
        List<RecognitionResult> newAlts = new ArrayList<>();
        if (primary != null) {
            if (!primary.getBreedName().equalsIgnoreCase(chosen.getBreedName())) {
                newAlts.add(new RecognitionResult(primary.getBreedName(), primary.getConfidence()));
            }
            for (RecognitionResult alt : primary.getAlternatives()) {
                if (!alt.getBreedName().equalsIgnoreCase(chosen.getBreedName())) {
                    newAlts.add(alt);
                }
            }
        }
        encounterSaved.setValue(false);
        selectedBreedName.setValue(chosen.getBreedName());
        activeConfidence.setValue(chosen.getConfidence());
        activeAlternatives.setValue(newAlts);
        breedArticle.setValue(null);
        breedArticleStatus.setValue("loading");
        loadWikipediaArticle(chosen.getBreedName());
    }

    private void loadWikipediaArticle(String breedName) {
        int reqId = articleRequestSeq.incrementAndGet();
        executor.execute(() -> {
            try {
                BreedArticle article = getBreedArticleUseCase.execute(breedName);
                if (reqId != articleRequestSeq.get()) return;
                breedArticle.postValue(article);
                breedArticleStatus.postValue(article == null ? "missing" : "ready");
            } catch (DataException e) {
                if (reqId != articleRequestSeq.get()) return;
                breedArticle.postValue(null);
                breedArticleStatus.postValue("offline");
            }
        });
    }

    private void combineBreedDetail() {
        String name = selectedBreedName.getValue();
        if (name == null || name.isEmpty()) {
            return;
        }
        String key = normalize(name);
        Breed matched = null;
        List<Breed> network = breedsFromNetwork.getValue();
        if (network != null) {
            for (Breed b : network) {
                if (normalize(b.getName()).equals(key) || normalize(b.getEnglishName()).equals(key)) {
                    matched = b;
                    break;
                }
            }
        }
        String status = "";
        List<BreedCollectionEntry> entries = collectionFromDb.getValue();
        if (entries != null) {
            for (BreedCollectionEntry e : entries) {
                if (normalize(e.getBreedName()).equals(key)) {
                    status = e.getStatus();
                    break;
                }
            }
        }
        int count = countEncountersByBreed(encountersFromDb.getValue()).getOrDefault(key, 0);
        Float conf = activeConfidence.getValue();
        breedDetailState.setValue(new BreedDetailState(
                name,
                conf == null ? -1f : conf,
                activeAlternatives.getValue(),
                matched,
                breedArticle.getValue(),
                breedArticleStatus.getValue(),
                status,
                count,
                Boolean.TRUE.equals(fromRecognition.getValue()),
                Boolean.TRUE.equals(encounterSaved.getValue()),
                photoPath));
    }

    // ---------- Статусы в Room ----------

    public void setBreedStatus(String breedName, String targetStatus) {
        if (breedName == null || breedName.trim().isEmpty()) return;
        executor.execute(() -> {
            String next = setBreedStatusUseCase.execute(breedName, targetStatus);
            if (next == null) {
                uiEvent.postValue("guest-collection");
                return;
            }
            collectionFromDb.postValue(getBreedCollectionUseCase.execute());
            if (BreedCollectionEntry.STATUS_WANT.equals(next)) {
                uiEvent.postValue("status-want");
            } else if (BreedCollectionEntry.STATUS_PET.equals(next)) {
                uiEvent.postValue("status-pet");
            } else {
                uiEvent.postValue("status-cleared");
            }
        });
    }

    // ---------- Альбом встреч (Room) ----------

    public void setAlbumSort(String sort) {
        albumSort.setValue(sort == null ? SORT_NEWEST : sort);
    }

    public void refreshLocalData() {
        executor.execute(() -> {
            User user = getProfileUseCase.execute();
            currentUser.postValue(user);
            encountersFromDb.postValue(getEncountersUseCase.execute());
            collectionFromDb.postValue(getBreedCollectionUseCase.execute());
        });
    }

    public void saveCurrentEncounter(String petName, String location, String note) {
        if (Boolean.TRUE.equals(encounterSaved.getValue())) {
            uiEvent.postValue("encounter-saved");
            return;
        }
        String breedName = selectedBreedName.getValue();
        String path = photoPath;
        if (breedName == null || breedName.isEmpty()) return;
        encounterSaved.setValue(true);
        executor.execute(() -> {
            Encounter encounter = new Encounter(
                    UUID.randomUUID().toString(),
                    breedName,
                    path == null ? "" : path,
                    System.currentTimeMillis(),
                    petName == null ? "" : petName.trim(),
                    location == null ? "" : location.trim(),
                    note == null ? "" : note.trim());
            if (!saveEncounterUseCase.execute(encounter)) {
                encounterSaved.postValue(false);
                uiEvent.postValue("guest-save");
                return;
            }
            encountersFromDb.postValue(getEncountersUseCase.execute());
            uiEvent.postValue("encounter-saved");
        });
    }

    public void updateEncounterDetails(String encounterId, String petName, String location, String note) {
        executor.execute(() -> {
            if (updateEncounterDetailsUseCase.execute(encounterId, petName, location, note)) {
                encountersFromDb.postValue(getEncountersUseCase.execute());
                uiEvent.postValue("note-saved");
            }
        });
    }

    public void deleteEncounter(String encounterId) {
        executor.execute(() -> {
            if (deleteEncounterUseCase.execute(encounterId)) {
                encountersFromDb.postValue(getEncountersUseCase.execute());
                uiEvent.postValue("encounter-deleted");
            }
        });
    }

    public Encounter findEncounterById(String encounterId) {
        List<Encounter> list = encountersFromDb.getValue();
        if (list == null || encounterId == null) return null;
        for (Encounter e : list) {
            if (encounterId.equals(e.getId())) return e;
        }
        return null;
    }

    private void combineEncounters() {
        List<Encounter> raw = encountersFromDb.getValue();
        List<Encounter> copy = raw == null ? new ArrayList<>() : new ArrayList<>(raw);
        String sort = albumSort.getValue();
        if (SORT_OLDEST.equals(sort)) {
            copy.sort(Comparator.comparingLong(Encounter::getDateMillis));
        } else if (SORT_NAME.equals(sort)) {
            copy.sort((a, b) -> {
                String n1 = a.getBreedName() == null ? "" : a.getBreedName();
                String n2 = b.getBreedName() == null ? "" : b.getBreedName();
                return n1.compareToIgnoreCase(n2);
            });
        } else {
            copy.sort((a, b) -> Long.compare(b.getDateMillis(), a.getDateMillis()));
        }
        sortedEncounters.setValue(copy);
    }

    // ---------- Профиль ----------

    public void updateProfileName(String newName) {
        executor.execute(() -> {
            AuthResult result = updateProfileNameUseCase.execute(newName);
            if (result.isSuccess()) {
                currentUser.postValue(result.getUser());
                uiEvent.postValue("profile-updated");
            } else {
                uiEvent.postValue("error:" + result.getErrorMessage());
            }
        });
    }

    public void logout() {
        logoutUseCase.execute();
        currentUser.setValue(null);
        encountersFromDb.setValue(Collections.emptyList());
        collectionFromDb.setValue(Collections.emptyList());
        loggedOut.setValue(true);
    }

    public static int countUniqueBreeds(List<Encounter> encounters) {
        if (encounters == null || encounters.isEmpty()) return 0;
        Set<String> unique = new HashSet<>();
        for (Encounter e : encounters) {
            if (e.getBreedName() != null && !e.getBreedName().trim().isEmpty()) {
                unique.add(normalize(e.getBreedName()));
            }
        }
        return unique.size();
    }

    private static Map<String, Integer> countEncountersByBreed(List<Encounter> encounters) {
        Map<String, Integer> counts = new HashMap<>();
        if (encounters == null) return counts;
        for (Encounter e : encounters) {
            String key = normalize(e.getBreedName());
            if (!key.isEmpty()) {
                counts.put(key, counts.getOrDefault(key, 0) + 1);
            }
        }
        return counts;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    protected void onCleared() {
        Log.d(TAG, "MainViewModel cleared");
        executor.shutdownNow();
        super.onCleared();
    }
}
