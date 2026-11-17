package ru.mirea.ivanovrr.lapka.data.recognition;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Английские классы MobileNet (собаки и кошки ImageNet) и русские названия для экрана. */
public final class BreedNames {

    private static final Map<String, String> RUSSIAN;

    static {
        Map<String, String> map = new HashMap<>();
        map.put("Chihuahua", "Чихуахуа");
        map.put("Japanese spaniel", "Японский хин");
        map.put("Maltese dog", "Мальтийская болонка");
        map.put("Pekinese", "Пекинес");
        map.put("Shih-Tzu", "Ши-тцу");
        map.put("Blenheim spaniel", "Бленхеймский спаниель");
        map.put("papillon", "Папийон");
        map.put("toy terrier", "Той-терьер");
        map.put("Rhodesian ridgeback", "Родезийский риджбек");
        map.put("Afghan hound", "Афганская борзая");
        map.put("basset", "Бассет");
        map.put("beagle", "Бигль");
        map.put("bloodhound", "Бладхаунд");
        map.put("bluetick", "Блютик");
        map.put("black-and-tan coonhound", "Чёрно-подпалый кунхаунд");
        map.put("Walker hound", "Уокер-хаунд");
        map.put("English foxhound", "Английский фоксхаунд");
        map.put("redbone", "Редбон");
        map.put("borzoi", "Борзая");
        map.put("Irish wolfhound", "Ирландский волкодав");
        map.put("Italian greyhound", "Левретка");
        map.put("whippet", "Уиппет");
        map.put("Ibizan hound", "Ивисская борзая");
        map.put("Norwegian elkhound", "Норвежский элкхаунд");
        map.put("otterhound", "Оттерхаунд");
        map.put("Saluki", "Салюки");
        map.put("Scottish deerhound", "Дирхаунд");
        map.put("Weimaraner", "Веймаранер");
        map.put("Staffordshire bullterrier", "Стаффордширский бультерьер");
        map.put("American Staffordshire terrier", "Американский стаффордширский терьер");
        map.put("Bedlington terrier", "Бедлингтон-терьер");
        map.put("Border terrier", "Бордер-терьер");
        map.put("Kerry blue terrier", "Керри-блю-терьер");
        map.put("Irish terrier", "Ирландский терьер");
        map.put("Norfolk terrier", "Норфолк-терьер");
        map.put("Norwich terrier", "Норвич-терьер");
        map.put("Yorkshire terrier", "Йоркширский терьер");
        map.put("wire-haired fox terrier", "Жесткошёрстный фокстерьер");
        map.put("Lakeland terrier", "Лейкленд-терьер");
        map.put("Sealyham terrier", "Силихем-терьер");
        map.put("Airedale", "Эрдельтерьер");
        map.put("cairn", "Керн-терьер");
        map.put("Australian terrier", "Австралийский терьер");
        map.put("Dandie Dinmont", "Денди-динмонт-терьер");
        map.put("Boston bull", "Бостон-терьер");
        map.put("miniature schnauzer", "Цвергшнауцер");
        map.put("giant schnauzer", "Ризеншнауцер");
        map.put("standard schnauzer", "Миттельшнауцер");
        map.put("Scotch terrier", "Скотч-терьер");
        map.put("Tibetan terrier", "Тибетский терьер");
        map.put("silky terrier", "Силки-терьер");
        map.put("soft-coated wheaten terrier", "Ирландский мягкошёрстный пшеничный терьер");
        map.put("West Highland white terrier", "Вест-хайленд-уайт-терьер");
        map.put("Lhasa", "Лхаса апсо");
        map.put("flat-coated retriever", "Прямошёрстный ретривер");
        map.put("curly-coated retriever", "Курчавошёрстный ретривер");
        map.put("golden retriever", "Золотистый ретривер");
        map.put("Labrador retriever", "Лабрадор");
        map.put("Chesapeake Bay retriever", "Чесапик-бей-ретривер");
        map.put("German short-haired pointer", "Немецкий курцхаар");
        map.put("vizsla", "Выжла");
        map.put("English setter", "Английский сеттер");
        map.put("Irish setter", "Ирландский сеттер");
        map.put("Gordon setter", "Шотландский сеттер");
        map.put("Brittany spaniel", "Бретонский эпаньоль");
        map.put("clumber", "Кламбер-спаниель");
        map.put("English springer", "Английский спрингер-спаниель");
        map.put("Welsh springer spaniel", "Валлийский спрингер-спаниель");
        map.put("cocker spaniel", "Кокер-спаниель");
        map.put("Sussex spaniel", "Суссекс-спаниель");
        map.put("Irish water spaniel", "Ирландский водяной спаниель");
        map.put("kuvasz", "Кувас");
        map.put("schipperke", "Схипперке");
        map.put("groenendael", "Грюнендаль");
        map.put("malinois", "Малинуа");
        map.put("briard", "Бриар");
        map.put("kelpie", "Келпи");
        map.put("komondor", "Комондор");
        map.put("Old English sheepdog", "Бобтейл");
        map.put("Shetland sheepdog", "Шелти");
        map.put("collie", "Колли");
        map.put("Border collie", "Бордер-колли");
        map.put("Bouvier des Flandres", "Фландрский бувье");
        map.put("Rottweiler", "Ротвейлер");
        map.put("German shepherd", "Немецкая овчарка");
        map.put("Doberman", "Доберман");
        map.put("miniature pinscher", "Цвергпинчер");
        map.put("Greater Swiss Mountain dog", "Большой швейцарский зенненхунд");
        map.put("Bernese mountain dog", "Бернский зенненхунд");
        map.put("Appenzeller", "Аппенцеллер");
        map.put("EntleBucher", "Энтлебухер");
        map.put("boxer", "Боксёр");
        map.put("bull mastiff", "Бульмастиф");
        map.put("Tibetan mastiff", "Тибетский мастиф");
        map.put("French bulldog", "Французский бульдог");
        map.put("Great Dane", "Немецкий дог");
        map.put("Saint Bernard", "Сенбернар");
        map.put("Eskimo dog", "Эскимосская лайка");
        map.put("malamute", "Маламут");
        map.put("Siberian husky", "Сибирский хаски");
        map.put("dalmatian", "Далматин");
        map.put("affenpinscher", "Аффенпинчер");
        map.put("basenji", "Басенджи");
        map.put("pug", "Мопс");
        map.put("Leonberg", "Леонбергер");
        map.put("Newfoundland", "Ньюфаундленд");
        map.put("Great Pyrenees", "Пиренейская горная собака");
        map.put("Samoyed", "Самоед");
        map.put("Pomeranian", "Шпиц");
        map.put("chow", "Чау-чау");
        map.put("keeshond", "Кеесхонд");
        map.put("Brabancon griffon", "Брюссельский гриффон");
        map.put("Pembroke", "Пемброк-вельш-корги");
        map.put("Cardigan", "Кардиган-вельш-корги");
        map.put("toy poodle", "Той-пудель");
        map.put("miniature poodle", "Карликовый пудель");
        map.put("standard poodle", "Пудель");
        map.put("Mexican hairless", "Мексиканская голая собака");
        map.put("tabby", "Полосатая кошка");
        map.put("tiger cat", "Тигровая кошка");
        map.put("Persian cat", "Персидская кошка");
        map.put("Siamese cat", "Сиамская кошка");
        map.put("Egyptian cat", "Египетская кошка");
        RUSSIAN = Collections.unmodifiableMap(map);
    }

    private BreedNames() {
    }

    public static boolean isPet(String label) {
        return label != null && RUSSIAN.containsKey(label);
    }

    public static String russian(String label) {
        String name = RUSSIAN.get(label);
        return name == null ? label : name;
    }
}
