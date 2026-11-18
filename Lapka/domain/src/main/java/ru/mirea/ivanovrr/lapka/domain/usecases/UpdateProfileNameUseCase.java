package ru.mirea.ivanovrr.lapka.domain.usecases;

import ru.mirea.ivanovrr.lapka.domain.models.AuthResult;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;

/** Меняет отображаемое имя авторизованного пользователя. */
public class UpdateProfileNameUseCase {
    private final AuthRepository authRepository;

    public UpdateProfileNameUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public AuthResult execute(String name) {
        if (authRepository.getCurrentUser() == null) {
            return AuthResult.failure("Сначала войдите в аккаунт");
        }
        if (name == null || name.trim().isEmpty()) {
            return AuthResult.failure("Введите имя");
        }
        return authRepository.updateDisplayName(name.trim());
    }
}
