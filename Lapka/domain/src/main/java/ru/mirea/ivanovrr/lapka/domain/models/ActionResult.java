package ru.mirea.ivanovrr.lapka.domain.models;

/** Результат действия без возврата пользователя (например, сброс пароля). */
public class ActionResult {
    private final boolean success;
    private final String message;

    private ActionResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static ActionResult success(String message) {
        return new ActionResult(true, message);
    }

    public static ActionResult failure(String message) {
        return new ActionResult(false, message);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
