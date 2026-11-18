package ru.mirea.ivanovrr.lapka.di;

import android.content.Context;

import ru.mirea.ivanovrr.lapka.data.firebase.FirebaseAuthSource;
import ru.mirea.ivanovrr.lapka.data.network.NetworkApi;
import ru.mirea.ivanovrr.lapka.data.repository.AuthRepositoryImpl;
import ru.mirea.ivanovrr.lapka.data.repository.BreedCollectionRepositoryImpl;
import ru.mirea.ivanovrr.lapka.data.repository.BreedRecognitionRepositoryImpl;
import ru.mirea.ivanovrr.lapka.data.repository.BreedRepositoryImpl;
import ru.mirea.ivanovrr.lapka.data.repository.EncounterRepositoryImpl;
import ru.mirea.ivanovrr.lapka.data.repository.WikipediaBreedRepository;
import ru.mirea.ivanovrr.lapka.data.storage.room.RoomBreedCollectionStorage;
import ru.mirea.ivanovrr.lapka.data.storage.room.RoomEncounterStorage;
import ru.mirea.ivanovrr.lapka.data.storage.sharedprefs.SharedPrefUserStorage;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedArticleRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedCollectionRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedRecognitionRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedRepository;
import ru.mirea.ivanovrr.lapka.domain.repository.EncounterRepository;
import ru.mirea.ivanovrr.lapka.domain.usecases.DeleteEncounterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetAllBreedsUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetBreedArticleUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetBreedCollectionUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetBreedInfoUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetEncountersUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.GetProfileUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.LoginUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.LogoutUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.RecognizeBreedUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.RegisterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.ResetPasswordUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.SaveEncounterUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.SetBreedStatusUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.UpdateEncounterDetailsUseCase;
import ru.mirea.ivanovrr.lapka.domain.usecases.UpdateProfileNameUseCase;

/**
 * Ручной DI: единственное место, где presentation встречается с классами из data.
 */
public final class ServiceLocator {

    private static volatile ServiceLocator instance;

    private final AuthRepository authRepository;
    private final BreedRecognitionRepository recognitionRepository;
    private final BreedRepository breedRepository;
    private final BreedArticleRepository breedArticleRepository;
    private final EncounterRepository encounterRepository;
    private final BreedCollectionRepository collectionRepository;

    private ServiceLocator(Context appContext) {
        NetworkApi networkApi = new NetworkApi();

        authRepository = new AuthRepositoryImpl(
                new FirebaseAuthSource(),
                new SharedPrefUserStorage(appContext));
        recognitionRepository = new BreedRecognitionRepositoryImpl(appContext);
        breedRepository = new BreedRepositoryImpl(networkApi);
        breedArticleRepository = new WikipediaBreedRepository();
        encounterRepository = new EncounterRepositoryImpl(
                new RoomEncounterStorage(appContext), appContext);
        collectionRepository = new BreedCollectionRepositoryImpl(
                new RoomBreedCollectionStorage(appContext));
    }

    public static ServiceLocator getInstance(Context context) {
        if (instance == null) {
            synchronized (ServiceLocator.class) {
                if (instance == null) {
                    instance = new ServiceLocator(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    // --- авторизация и профиль ---
    public LoginUseCase provideLoginUseCase() { return new LoginUseCase(authRepository); }
    public RegisterUseCase provideRegisterUseCase() { return new RegisterUseCase(authRepository); }
    public ResetPasswordUseCase provideResetPasswordUseCase() { return new ResetPasswordUseCase(authRepository); }
    public UpdateProfileNameUseCase provideUpdateProfileNameUseCase() { return new UpdateProfileNameUseCase(authRepository); }
    public GetProfileUseCase provideGetProfileUseCase() { return new GetProfileUseCase(authRepository); }
    public LogoutUseCase provideLogoutUseCase() { return new LogoutUseCase(authRepository); }

    // --- распознавание и справочник пород ---
    public RecognizeBreedUseCase provideRecognizeBreedUseCase() { return new RecognizeBreedUseCase(recognitionRepository); }
    public GetAllBreedsUseCase provideGetAllBreedsUseCase() { return new GetAllBreedsUseCase(breedRepository); }
    public GetBreedInfoUseCase provideGetBreedInfoUseCase() { return new GetBreedInfoUseCase(breedRepository); }
    public GetBreedArticleUseCase provideGetBreedArticleUseCase() { return new GetBreedArticleUseCase(breedArticleRepository); }

    // --- альбом встреч и коллекция пород ---
    public SaveEncounterUseCase provideSaveEncounterUseCase() { return new SaveEncounterUseCase(encounterRepository, authRepository); }
    public UpdateEncounterDetailsUseCase provideUpdateEncounterDetailsUseCase() { return new UpdateEncounterDetailsUseCase(encounterRepository, authRepository); }
    public GetEncountersUseCase provideGetEncountersUseCase() { return new GetEncountersUseCase(encounterRepository, authRepository); }
    public DeleteEncounterUseCase provideDeleteEncounterUseCase() { return new DeleteEncounterUseCase(encounterRepository, authRepository); }
    public GetBreedCollectionUseCase provideGetBreedCollectionUseCase() { return new GetBreedCollectionUseCase(collectionRepository, authRepository); }
    public SetBreedStatusUseCase provideSetBreedStatusUseCase() { return new SetBreedStatusUseCase(collectionRepository, authRepository); }
}
