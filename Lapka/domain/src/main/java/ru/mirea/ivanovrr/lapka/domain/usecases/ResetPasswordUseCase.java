package ru.mirea.ivanovrr.lapka.domain.usecases;

import ru.mirea.ivanovrr.lapka.domain.models.ActionResult;
import ru.mirea.ivanovrr.lapka.domain.repository.AuthRepository;

/** Отправляет письмо для сброса пароля после базовой проверки адреса. */
public class ResetPasswordUseCase {
    private final AuthRepository authRepository;

    public ResetPasswordUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public ActionResult execute(String email) {
        if (email == null || !email.trim().contains("@")) {
            return ActionResult.failure("Введите корректную почту");
        }
        return authRepository.resetPassword(email.trim());
    }
}
