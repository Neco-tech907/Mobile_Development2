package ru.mirea.ivanovrr.lapka.data.network;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Переводит популярные названия пород, группы, страны и теги темперамента
 * из TheDogAPI / TheCatAPI на русский язык и разбирает числовые диапазоны веса и срока жизни.
 */
public final class PetBreedTranslator {

    private static final Pattern NUMBER = Pattern.compile("\\d+(?:\\.\\d+)?");

    private static final Map<String, String> BREED_RU = new HashMap<>();
    private static final Map<String, String> GROUP_RU = new HashMap<>();
    private static final Map<String, String> TRAIT_RU = new HashMap<>();
    private static final Map<String, String> ORIGIN_RU = new HashMap<>();

    static {
        // Популярные породы собак (совпадают с русскими именами из BreedNames для TFLite)
        BREED_RU.put("pomeranian", "Шпиц");
        BREED_RU.put("siberian husky", "Сибирский хаски");
        BREED_RU.put("pembroke welsh corgi", "Пемброк-вельш-корги");
        BREED_RU.put("cardigan welsh corgi", "Кардиган-вельш-корги");
        BREED_RU.put("labrador retriever", "Лабрадор");
        BREED_RU.put("golden retriever", "Золотистый ретривер");
        BREED_RU.put("pug", "Мопс");
        BREED_RU.put("beagle", "Бигль");
        BREED_RU.put("german shepherd", "Немецкая овчарка");
        BREED_RU.put("german shepherd dog", "Немецкая овчарка");
        BREED_RU.put("french bulldog", "Французский бульдог");
        BREED_RU.put("chihuahua", "Чихуахуа");
        BREED_RU.put("samoyed", "Самоед");
        BREED_RU.put("dalmatian", "Далматин");
        BREED_RU.put("doberman pinscher", "Доберман");
        BREED_RU.put("doberman", "Доберман");
        BREED_RU.put("rottweiler", "Ротвейлер");
        BREED_RU.put("yorkshire terrier", "Йоркширский терьер");
        BREED_RU.put("poodle (standard)", "Пудель");
        BREED_RU.put("standard poodle", "Пудель");
        BREED_RU.put("poodle (miniature)", "Карликовый пудель");
        BREED_RU.put("poodle (toy)", "Той-пудель");
        BREED_RU.put("border collie", "Бордер-колли");
        BREED_RU.put("alaskan malamute", "Маламут");
        BREED_RU.put("shiba inu", "Сиба-ину");
        BREED_RU.put("akita", "Акита-ину");
        BREED_RU.put("dachshund", "Такса");
        BREED_RU.put("boxer", "Боксёр");
        BREED_RU.put("chow chow", "Чау-чау");
        BREED_RU.put("shih tzu", "Ши-тцу");
        BREED_RU.put("maltese", "Мальтийская болонка");
        BREED_RU.put("pekinese", "Пекинес");
        BREED_RU.put("pekingese", "Пекинес");
        BREED_RU.put("papillon", "Папийон");
        BREED_RU.put("saint bernard", "Сенбернар");
        BREED_RU.put("great dane", "Немецкий дог");
        BREED_RU.put("bernese mountain dog", "Бернский зенненхунд");
        BREED_RU.put("basset hound", "Бассет");
        BREED_RU.put("cocker spaniel", "Кокер-спаниель");
        BREED_RU.put("english cocker spaniel", "Кокер-спаниель");
        BREED_RU.put("newfoundland", "Ньюфаундленд");
        BREED_RU.put("bull terrier", "Бультерьер");
        BREED_RU.put("american staffordshire terrier", "Американский стаффордширский терьер");
        BREED_RU.put("staffordshire bull terrier", "Стаффордширский бультерьер");
        BREED_RU.put("jack russell terrier", "Джек-рассел-терьер");
        BREED_RU.put("west highland white terrier", "Вест-хайленд-уайт-терьер");
        BREED_RU.put("miniature schnauzer", "Цвергшнауцер");
        BREED_RU.put("giant schnauzer", "Ризеншнауцер");
        BREED_RU.put("standard schnauzer", "Миттельшнауцер");
        BREED_RU.put("miniature pinscher", "Цвергпинчер");
        BREED_RU.put("shetland sheepdog", "Шелти");
        BREED_RU.put("collie", "Колли");
        BREED_RU.put("basenji", "Басенджи");
        BREED_RU.put("weimaraner", "Веймаранер");
        BREED_RU.put("vizsla", "Выжла");
        BREED_RU.put("borzoi", "Борзая");
        BREED_RU.put("whippet", "Уиппет");
        BREED_RU.put("italian greyhound", "Левретка");
        BREED_RU.put("afghan hound", "Афганская борзая");
        BREED_RU.put("australian shepherd", "Австралийская овчарка");
        BREED_RU.put("belgian malinois", "Малинуа");
        BREED_RU.put("boston terrier", "Бостон-терьер");
        BREED_RU.put("cavalier king charles spaniel", "Кавалер-кинг-чарльз-спаниель");
        BREED_RU.put("bichon frise", "Бишон фризе");
        BREED_RU.put("english bulldog", "Английский бульдог");
        BREED_RU.put("bulldog", "Английский бульдог");
        BREED_RU.put("affenpinscher", "Аффенпинчер");

        // Популярные породы кошек
        BREED_RU.put("maine coon", "Мейн-кун");
        BREED_RU.put("siamese", "Сиамская кошка");
        BREED_RU.put("persian", "Персидская кошка");
        BREED_RU.put("egyptian mau", "Египетская кошка");
        BREED_RU.put("bengal", "Бенгальская кошка");
        BREED_RU.put("abyssinian", "Абиссинская кошка");
        BREED_RU.put("british shorthair", "Британская короткошёрстная");
        BREED_RU.put("british longhair", "Британская длинношёрстная");
        BREED_RU.put("scottish fold", "Шотландская вислоухая");
        BREED_RU.put("sphynx", "Сфинкс");
        BREED_RU.put("ragdoll", "Рэгдолл");
        BREED_RU.put("russian blue", "Русская голубая");
        BREED_RU.put("siberian", "Сибирская кошка");
        BREED_RU.put("norwegian forest cat", "Норвежская лесная");
        BREED_RU.put("burmese", "Бурманская кошка");
        BREED_RU.put("birman", "Бирманская кошка");
        BREED_RU.put("bombay", "Бомбейская кошка");
        BREED_RU.put("oriental", "Ориентальная кошка");
        BREED_RU.put("devon rex", "Девон-рекс");
        BREED_RU.put("cornish rex", "Корниш-рекс");
        BREED_RU.put("exotic shorthair", "Экзотическая короткошёрстная");
        BREED_RU.put("savannah", "Саванна");
        BREED_RU.put("munchkin", "Манчкин");
        BREED_RU.put("american shorthair", "Американская короткошёрстная");
        BREED_RU.put("turkish angora", "Турецкая ангора");
        BREED_RU.put("turkish van", "Турецкий ван");
        BREED_RU.put("chartreux", "Шартрез");
        BREED_RU.put("tonkinese", "Тонкинская кошка");
        BREED_RU.put("balinese", "Балинезийская кошка");
        BREED_RU.put("ocicat", "Оцикет");
        BREED_RU.put("ragamuffin", "Рагамаффин");
        BREED_RU.put("somali", "Сомалийская кошка");

        // Группы пород
        GROUP_RU.put("toy", "Декоративные");
        GROUP_RU.put("working", "Рабочие");
        GROUP_RU.put("herding", "Пастушьи");
        GROUP_RU.put("pastoral/herding", "Пастушьи");
        GROUP_RU.put("sporting", "Охотничьи");
        GROUP_RU.put("hound", "Гончие");
        GROUP_RU.put("terrier", "Терьеры");
        GROUP_RU.put("non-sporting", "Компаньоны");
        GROUP_RU.put("companion", "Компаньоны");
        GROUP_RU.put("guardian", "Охранные");
        GROUP_RU.put("northern", "Северные");
        GROUP_RU.put("mixed", "Метисы");
        GROUP_RU.put("mixed breed", "Метисы");
        GROUP_RU.put("short-haired", "Короткошёрстные");
        GROUP_RU.put("long-haired", "Длинношёрстные");
        GROUP_RU.put("semi-longhair", "Полудлинношёрстные");
        GROUP_RU.put("medium-hair", "Среднешёрстные");
        GROUP_RU.put("hairless", "Бесшёрстные");
        GROUP_RU.put("rex", "Рексы");
        GROUP_RU.put("hybrid", "Гибридные");

        // Теги характера
        TRAIT_RU.put("playful", "Игривый");
        TRAIT_RU.put("loyal", "Преданный");
        TRAIT_RU.put("friendly", "Дружелюбный");
        TRAIT_RU.put("intelligent", "Умный");
        TRAIT_RU.put("smart", "Смышлёный");
        TRAIT_RU.put("gentle", "Нежный");
        TRAIT_RU.put("active", "Активный");
        TRAIT_RU.put("energetic", "Энергичный");
        TRAIT_RU.put("affectionate", "Ласковый");
        TRAIT_RU.put("calm", "Спокойный");
        TRAIT_RU.put("curious", "Любопытный");
        TRAIT_RU.put("alert", "Бдительный");
        TRAIT_RU.put("independent", "Независимый");
        TRAIT_RU.put("confident", "Уверенный");
        TRAIT_RU.put("social", "Общительный");
        TRAIT_RU.put("sociable", "Общительный");
        TRAIT_RU.put("courageous", "Смелый");
        TRAIT_RU.put("brave", "Храбрый");
        TRAIT_RU.put("quiet", "Тихий");
        TRAIT_RU.put("devoted", "Верный");
        TRAIT_RU.put("sweet", "Милый");
        TRAIT_RU.put("docile", "Послушный");
        TRAIT_RU.put("protective", "Защитник");
        TRAIT_RU.put("outgoing", "Открытый");
        TRAIT_RU.put("lively", "Живой");
        TRAIT_RU.put("patient", "Терпеливый");
        TRAIT_RU.put("trainable", "Обучаемый");
        TRAIT_RU.put("eager to please", "Старательный");
        TRAIT_RU.put("adaptable", "Адаптивный");
        TRAIT_RU.put("loving", "Любящий");
        TRAIT_RU.put("vocal", "Разговорчивый");
        TRAIT_RU.put("agile", "Ловкий");
        TRAIT_RU.put("cheerful", "Весёлый");
        TRAIT_RU.put("charming", "Обаятельный");
        TRAIT_RU.put("stubborn", "Упрямый");
        TRAIT_RU.put("easy going", "Покладистый");
        TRAIT_RU.put("easy-going", "Покладистый");
        TRAIT_RU.put("sensitive", "Чувствительный");
        TRAIT_RU.put("interactive", "Контактный");
        TRAIT_RU.put("athletic", "Атлетичный");
        TRAIT_RU.put("dignified", "Благородный");
        TRAIT_RU.put("aloof", "Сдержанный");
        TRAIT_RU.put("reserved", "Сдержанный");
        TRAIT_RU.put("work-focused", "Трудолюбивый");
        TRAIT_RU.put("hardworking", "Трудолюбивый");
        TRAIT_RU.put("clownish", "Озорной");
        TRAIT_RU.put("happy", "Жизнерадостный");
        TRAIT_RU.put("faithful", "Верный");
        TRAIT_RU.put("watchful", "Бдительный");
        TRAIT_RU.put("fearless", "Бесстрашный");
        TRAIT_RU.put("obedient", "Послушный");
        TRAIT_RU.put("dutiful", "Исполнительный");
        TRAIT_RU.put("steady", "Уравновешенный");
        TRAIT_RU.put("even tempered", "Уравновешенный");
        TRAIT_RU.put("bold", "Смелый");
        TRAIT_RU.put("proud", "Гордый");
        TRAIT_RU.put("kind", "Добрый");
        TRAIT_RU.put("reliable", "Надёжный");
        TRAIT_RU.put("trustworthy", "Надёжный");
        TRAIT_RU.put("responsive", "Отзывчивый");
        TRAIT_RU.put("keen", "Сообразительный");
        TRAIT_RU.put("swift", "Быстрый");
        TRAIT_RU.put("fun-loving", "Весёлый");
        TRAIT_RU.put("spirited", "Энергичный");
        TRAIT_RU.put("sweet-tempered", "Ласковый");
        TRAIT_RU.put("good-natured", "Добродушный");
        TRAIT_RU.put("good-tempered", "Покладистый");
        TRAIT_RU.put("companionable", "Общительный");
        TRAIT_RU.put("tenacious", "Упорный");
        TRAIT_RU.put("feisty", "Бойкий");
        TRAIT_RU.put("self-assured", "Уверенный");
        TRAIT_RU.put("territorial", "Территориальный");
        TRAIT_RU.put("assertive", "Решительный");
        TRAIT_RU.put("willful", "Своенравный");

        // Страны
        ORIGIN_RU.put("germany", "Германия");
        ORIGIN_RU.put("russia", "Россия");
        ORIGIN_RU.put("united states", "США");
        ORIGIN_RU.put("usa", "США");
        ORIGIN_RU.put("united kingdom", "Великобритания");
        ORIGIN_RU.put("england", "Англия");
        ORIGIN_RU.put("scotland", "Шотландия");
        ORIGIN_RU.put("wales", "Уэльс");
        ORIGIN_RU.put("france", "Франция");
        ORIGIN_RU.put("china", "Китай");
        ORIGIN_RU.put("japan", "Япония");
        ORIGIN_RU.put("egypt", "Египет");
        ORIGIN_RU.put("thailand", "Таиланд");
        ORIGIN_RU.put("canada", "Канада");
        ORIGIN_RU.put("italy", "Италия");
        ORIGIN_RU.put("spain", "Испания");
        ORIGIN_RU.put("switzerland", "Швейцария");
        ORIGIN_RU.put("belgium", "Бельгия");
        ORIGIN_RU.put("mexico", "Мексика");
        ORIGIN_RU.put("australia", "Австралия");
        ORIGIN_RU.put("turkey", "Турция");
        ORIGIN_RU.put("norway", "Норвегия");
        ORIGIN_RU.put("iran (persia)", "Иран");
        ORIGIN_RU.put("ireland", "Ирландия");
        ORIGIN_RU.put("hungary", "Венгрия");
        ORIGIN_RU.put("poland", "Польша");
        ORIGIN_RU.put("netherlands", "Нидерланды");
        ORIGIN_RU.put("greece", "Греция");
        ORIGIN_RU.put("central africa", "Центральная Африка");
        ORIGIN_RU.put("africa", "Африка");
        ORIGIN_RU.put("siberia", "Сибирь");
        ORIGIN_RU.put("western united states", "США");
        ORIGIN_RU.put("europe", "Европа");
        ORIGIN_RU.put("asia", "Азия");
        ORIGIN_RU.put("middle east", "Ближний Восток");
        ORIGIN_RU.put("afghanistan", "Афганистан");
        ORIGIN_RU.put("great britain", "Великобритания");
        ORIGIN_RU.put("united states of america", "США");
        ORIGIN_RU.put("austria", "Австрия");
        ORIGIN_RU.put("portugal", "Португалия");
        ORIGIN_RU.put("sweden", "Швеция");
        ORIGIN_RU.put("finland", "Финляндия");
        ORIGIN_RU.put("denmark", "Дания");
        ORIGIN_RU.put("czech republic", "Чехия");
        ORIGIN_RU.put("croatia", "Хорватия");
        ORIGIN_RU.put("tibet", "Тибет");
        ORIGIN_RU.put("india", "Индия");
        ORIGIN_RU.put("brazil", "Бразилия");
        ORIGIN_RU.put("argentina", "Аргентина");
        ORIGIN_RU.put("south africa", "ЮАР");
        ORIGIN_RU.put("ethiopia", "Эфиопия");
        ORIGIN_RU.put("cyprus", "Кипр");
        ORIGIN_RU.put("malta", "Мальта");
    }

    private PetBreedTranslator() {}

    public static boolean isPopular(String englishName) {
        return englishName != null && BREED_RU.containsKey(englishName.trim().toLowerCase(Locale.ROOT));
    }

    public static String translateBreedName(String englishName) {
        if (englishName == null) return "";
        String ru = BREED_RU.get(englishName.trim().toLowerCase(Locale.ROOT));
        return ru != null ? ru : englishName.trim();
    }

    public static String translateGroup(String group) {
        if (group == null || group.trim().isEmpty()) return "";
        String ru = GROUP_RU.get(group.trim().toLowerCase(Locale.ROOT));
        return ru != null ? ru : group.trim();
    }

    public static String translateOrigin(String origin) {
        if (origin == null || origin.trim().isEmpty()) return "";
        String[] parts = origin.split(",");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String trimmed = p.trim();
            if (trimmed.isEmpty()) continue;
            String ru = ORIGIN_RU.get(trimmed.toLowerCase(Locale.ROOT));
            out.add(ru != null ? ru : trimmed);
        }
        return String.join(", ", out);
    }

    public static String translateTemperament(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        String[] parts = raw.split(",");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String trimmed = p.trim();
            if (trimmed.isEmpty()) continue;
            String ru = TRAIT_RU.get(trimmed.toLowerCase(Locale.ROOT));
            out.add(ru != null ? ru : trimmed);
            if (out.size() >= 5) break;
        }
        return String.join(", ", out);
    }

    public static String formatRange(String raw, String unit) {
        if (raw == null || raw.trim().isEmpty()) return "";
        Matcher m = NUMBER.matcher(raw);
        double min = Double.MAX_VALUE;
        double max = -1;
        while (m.find()) {
            try {
                double val = Double.parseDouble(m.group());
                if (val <= 0) continue;
                if (val < min) min = val;
                if (val > max) max = val;
            } catch (NumberFormatException ignored) {}
        }
        if (max <= 0) return "";
        String sMin = formatNum(min);
        String sMax = formatNum(max);
        return sMin.equals(sMax) ? sMax + " " + unit : sMin + "–" + sMax + " " + unit;
    }

    private static String formatNum(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.05) {
            return String.valueOf((int) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

    public static double parseMaxDouble(String raw) {
        if (raw == null || raw.isEmpty()) return 0;
        Matcher m = NUMBER.matcher(raw);
        double max = 0;
        while (m.find()) {
            try {
                double val = Double.parseDouble(m.group());
                if (val > max) max = val;
            } catch (NumberFormatException ignored) {}
        }
        return max;
    }

    public static int parseMaxInt(String raw) {
        return (int) Math.round(parseMaxDouble(raw));
    }
}
