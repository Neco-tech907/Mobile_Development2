package ru.mirea.ivanovrr.lapka.presentation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Подписи карточек в том виде, в каком они стоят в макете. */
final class LapkaFormat {

    private LapkaFormat() {
    }

    static String shortName(String name) {
        if (name == null) {
            return "";
        }
        int open = name.indexOf('«');
        int close = name.indexOf('»');
        if (open >= 0 && close > open) {
            return name.substring(open + 1, close);
        }
        return name;
    }

    static String distance(String shelterId) {
        if ("s1".equals(shelterId)) {
            return "2,4 км";
        }
        if ("s2".equals(shelterId)) {
            return "5,1 км";
        }
        if ("s3".equals(shelterId)) {
            return "7,8 км";
        }
        return "";
    }

    static String age(int months) {
        int n = Math.abs(months) % 100;
        int n1 = n % 10;
        String word;
        if (n > 10 && n < 20) {
            word = "месяцев";
        } else if (n1 == 1) {
            word = "месяц";
        } else if (n1 >= 2 && n1 <= 4) {
            word = "месяца";
        } else {
            word = "месяцев";
        }
        return months + " " + word;
    }

    static String dayMonth(long millis) {
        return new SimpleDateFormat("d MMMM", Locale.forLanguageTag("ru")).format(new Date(millis));
    }
}
