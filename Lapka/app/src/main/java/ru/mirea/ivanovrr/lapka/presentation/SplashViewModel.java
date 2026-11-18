package ru.mirea.ivanovrr.lapka.presentation;

import androidx.lifecycle.ViewModel;

import ru.mirea.ivanovrr.lapka.domain.usecases.GetProfileUseCase;

/** ViewModel заставки: проверяет наличие сохранённой сессии без обращения Activity к DI. */
public class SplashViewModel extends ViewModel {

    private final GetProfileUseCase getProfileUseCase;

    public SplashViewModel(GetProfileUseCase getProfileUseCase) {
        this.getProfileUseCase = getProfileUseCase;
    }

    public boolean isSignedIn() {
        return getProfileUseCase.execute() != null;
    }
}
