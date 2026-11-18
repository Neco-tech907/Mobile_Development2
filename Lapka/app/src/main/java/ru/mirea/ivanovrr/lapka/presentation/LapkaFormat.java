package ru.mirea.ivanovrr.lapka.presentation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Форматирование дат для карточек альбома. */
final class LapkaFormat {

    private LapkaFormat() {
    }

    static String dayMonth(long millis) {
        return new SimpleDateFormat("d MMMM", Locale.forLanguageTag("ru")).format(new Date(millis));
    }

    static String fullDateTime(long millis) {
        return new SimpleDateFormat("d MMMM yyyy, HH:mm", Locale.forLanguageTag("ru"))
                .format(new Date(millis));
    }
}
