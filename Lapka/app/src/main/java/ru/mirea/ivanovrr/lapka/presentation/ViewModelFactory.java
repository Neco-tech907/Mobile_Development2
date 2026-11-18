package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import ru.mirea.ivanovrr.lapka.di.ServiceLocator;

/** Фабрика ViewModel'ей: собирает use case'ы из ServiceLocator без утечки Context во ViewModel. */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final ServiceLocator serviceLocator;

    public ViewModelFactory(Context context) {
        this.serviceLocator = ServiceLocator.getInstance(context);
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        ServiceLocator sl = serviceLocator;
        if (modelClass.isAssignableFrom(SplashViewModel.class)) {
            return (T) new SplashViewModel(sl.provideGetProfileUseCase());
        }
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            return (T) new AuthViewModel(
                    sl.provideLoginUseCase(),
                    sl.provideRegisterUseCase(),
                    sl.provideResetPasswordUseCase(),
                    sl.provideGetProfileUseCase());
        }
        if (modelClass.isAssignableFrom(MainViewModel.class)) {
            return (T) new MainViewModel(
                    sl.provideGetProfileUseCase(),
                    sl.provideUpdateProfileNameUseCase(),
                    sl.provideLogoutUseCase(),
                    sl.provideRecognizeBreedUseCase(),
                    sl.provideGetAllBreedsUseCase(),
                    sl.provideGetBreedArticleUseCase(),
                    sl.provideSaveEncounterUseCase(),
                    sl.provideUpdateEncounterDetailsUseCase(),
                    sl.provideGetEncountersUseCase(),
                    sl.provideDeleteEncounterUseCase(),
                    sl.provideGetBreedCollectionUseCase(),
                    sl.provideSetBreedStatusUseCase());
        }
        throw new IllegalArgumentException("Неизвестный класс ViewModel: " + modelClass.getName());
    }
}
