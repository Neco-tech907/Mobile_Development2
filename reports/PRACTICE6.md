# Практическая работа № 6
### Фрагменты, ViewModel и Fragment Result API

Язык реализации — **Java**

| | |
|---|---|
| Студент | Иванов Раул Рашадович БСБО-09-23 |
| Учебные модули | [`Practice6/`](../Practice6/) |
| Пакет своего приложения | `ru.mirea.ivanovrr.lapka` |
| Номер по списку | 6 |

---

## Содержание

- [Что требовалось](#что-требовалось)
- [1. FragmentApp: список дел](#1-fragmentapp-список-дел)
- [2. FragmentManagerApp: список и справка](#2-fragmentmanagerapp-список-и-справка)
- [3. ResultApiFragmentApp](#3-resultapifragmentapp)
- [4. Lapka: экраны-фрагменты](#4-lapka-экраны-фрагменты)
- [Соответствие методичке](#соответствие-методичке)

---

## Что требовалось

| § | Задание | Где |
|---|---------|-----|
| 1 | Модуль `FragmentApp`: список дел. Номер по списку передаётся фрагменту через `Bundle`. У контейнера в разметке нет `android:name` | [`Practice6/FragmentApp`](../Practice6/FragmentApp) |
| 2 | Модуль `FragmentManagerApp`: список и справка по выбранному пункту, общая ViewModel активности | [`Practice6/FragmentManagerApp`](../Practice6/FragmentManagerApp) |
| 3 | Модуль `ResultApiFragmentApp`: текст уходит в другой фрагмент через Fragment Result API, приёмник — нижняя шторка | [`Practice6/ResultApiFragmentApp`](../Practice6/ResultApiFragmentApp) |
| Контрольное | Своё приложение: список, карточка, профиль и служебный экран — фрагменты, у карточки есть бэк-стек | [`Lapka/`](../Lapka/) |

Три учебных приложения вынесены в отдельный проект `Practice6`:

```
Practice6/
├── FragmentApp/
├── FragmentManagerApp/
└── ResultApiFragmentApp/
```

```kotlin
rootProject.name = "Practice6"
include(":FragmentApp")
include(":FragmentManagerApp")
include(":ResultApiFragmentApp")
```

---

## 1. FragmentApp: список дел

Пакет `ru.mirea.ivanovrr.fragmentapp`. Контейнер в `activity_main.xml` — это `FragmentContainerView` с id `fragment_container_view` и без `android:name`. Если имя класса прописать в разметке, фрагмент создастся без аргументов и `requireArguments()` упадёт.

Фрагмент добавляется один раз, только когда `savedInstanceState == null`. После поворота система восстанавливает его сама, вместе с аргументом.

```java
if (savedInstanceState == null) {
    Bundle bundle = new Bundle();
    bundle.putInt("my_number_student", 6);
    getSupportFragmentManager().beginTransaction()
            .setReorderingAllowed(true)
            .add(R.id.fragment_container_view, TodoFragment.class, bundle)
            .commit();
}
```

`TodoFragment` читает число в `onViewCreated` и пишет его над списком. Тот же номер уходит в лог.

```java
int numberStudent = requireArguments().getInt("my_number_student");
number.setText(getString(R.string.student_number, numberStudent));
```

Список — `RecyclerView`. Строка — `CheckBox`: подпись берётся из `Todo`, флажок пишет состояние обратно в модель. Перед `setChecked` слушатель снимается, чтобы повторная привязка не затирала значение.

<p align="center">
  <img src="docs/practice6/fragmentapp.png" alt="FragmentApp: номер 6 и список дел" width="260"/>
  <img src="docs/practice6/fragmentapp-checked.png" alt="Отмечен пункт Проверить Result API" width="260"/>
</p>

<p align="center">
  <sub>Слева — старт: «Номер по списку: 6», три дела уже отмечены. Справа — после нажатия отмечен пункт «Проверить Result API».</sub>
</p>

---

## 2. FragmentManagerApp: список и справка

Пакет `ru.mirea.ivanovrr.fragmentmanagerapp`. На экране два контейнера: `listContainer` и `detailsContainer`. Оба фрагмента добавляет активность, если экран создаётся впервые.

```java
if (savedInstanceState == null) {
    getSupportFragmentManager().beginTransaction()
            .setReorderingAllowed(true)
            .add(R.id.listContainer, new CountryFragment(), "list")
            .add(R.id.detailsContainer, new DetailsFragment(), "details")
            .commit();
}
```

Фрагменты не держат ссылок друг на друга. Общее состояние — `ShareViewModel` с областью видимости активности:

```java
public class ShareViewModel extends ViewModel {
    private final MutableLiveData<Country> selected = new MutableLiveData<>();

    public void select(Country country) {
        selected.setValue(country);
    }

    public LiveData<Country> getSelected() {
        return selected;
    }
}
```

`CountryFragment` кладёт в список 8 стран и по нажатию вызывает `viewModel.select`. `DetailsFragment` наблюдает `getSelected()`. Пока страна не выбрана, на карточке остаётся текст из разметки: «Выберите страну в списке». После выбора пишутся название, «Столица: …» и короткое описание. Новое нажатие заменяет справку, список не пересоздаётся.

<p align="center">
  <img src="docs/practice6/fragmentmanager.png" alt="Пустая справка" width="240"/>
  <img src="docs/practice6/fragmentmanager-russia.png" alt="Россия, столица Москва" width="240"/>
  <img src="docs/practice6/fragmentmanager-egypt.png" alt="Египет, столица Каир" width="240"/>
</p>

<p align="center">
  <sub>Сначала справка пустая. Нажатие на «Россия» показывает Москву. Нажатие на «Египет» заменяет справку на Каир.</sub>
</p>

---

## 3. ResultApiFragmentApp

Пакет `ru.mirea.ivanovrr.resultapifragmentapp`. `DataFragment` забирает строку из поля и кладёт её в результат под ключами `requestKey` / `key`. Пустое поле не отправляется: на экране остаётся «Сначала введите текст».

```java
static final String REQUEST_KEY = "requestKey";
static final String BUNDLE_KEY = "key";

Bundle bundle = new Bundle();
bundle.putString(BUNDLE_KEY, text);
getParentFragmentManager().setFragmentResult(REQUEST_KEY, bundle);
status.setText(getString(R.string.result_sent, text));
```

Кнопка «Открыть нижнюю панель» показывает `BottomSheetFragment`. Слушатель регистрируется в `onCreate` у того же `parentFragmentManager`, поэтому фрагменты не знают друг о друге. Если результат положили раньше, чем шторка открылась, FragmentManager хранит его до появления слушателя.

```java
getParentFragmentManager().setFragmentResultListener(
        DataFragment.REQUEST_KEY,
        this,
        (requestKey, bundle) -> {
            received = bundle.getString(DataFragment.BUNDLE_KEY, "");
            if (textResult != null) {
                textResult.setText(received);
            }
        });
```

<p align="center">
  <img src="docs/practice6/resultapi-sheet.png" alt="Шторка получила Practice6ok" width="260"/>
</p>

<p align="center">
  <sub>В поле введён Practice6ok, под кнопками статус «Отправлено: Practice6ok». Та же строка пришла в нижнюю шторку.</sub>
</p>

---

## 4. Lapka: экраны-фрагменты

Контрольное задание — открыть своё приложение и собрать навигацию из фрагментов. В «Лапке» это пять экранов одной активности:

| Фрагмент | Что показывает |
|----------|----------------|
| `SheltersFragment` | Список приютов из ViewModel |
| `ShelterDetailsFragment` | Карточка: имя, тип, адрес, телефон, часы, фото Picasso. Поля приходят аргументами |
| `PetsFragment` | Питомцы того же `MainViewModel` |
| `ProfileFragment` | Имя и почта текущего пользователя или экран гостя |
| `LabFragment` | Прежняя «Проверка слоёв» |

Карточка читает аргументы так же, как учебный фрагмент читает номер по списку:

```java
Bundle args = requireArguments();
((TextView) view.findViewById(R.id.textName)).setText(args.getString("name"));
((TextView) view.findViewById(R.id.textAddress)).setText(args.getString("address"));
```

Профиль берёт пользователя из `getCurrentUser()`. У вошедшего видны имя, почта и «Выйти из аккаунта». У гостя — «Гость» и кнопка входа.

В этой практике активность переключала фрагменты вручную: стартовый список добавлялся в контейнер, остальные экраны открывались через `replace` и попадали в бэк-стек.

```java
void openFragment(Fragment fragment) {
    getSupportFragmentManager().beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit();
}
```

Практика 7 заменила этот хост на Navigation Component и нижнее меню. Снимки ниже сделаны уже с этой навигацией: сами экраны те же. На карточке и на «Проверке слоёв» нижняя панель скрыта, «Назад» возвращает к списку приютов.

<p align="center">
  <img src="docs/practice6/lapka-shelters.png" alt="Список приютов" width="240"/>
  <img src="docs/practice6/lapka-details.png" alt="Карточка приюта Верный друг" width="240"/>
</p>

<p align="center">
  <sub>Слева — список. Справа — карточка «Верный друг»: фото Picasso, адрес, телефон и часы. Нижнего меню на карточке нет.</sub>
</p>

<p align="center">
  <img src="docs/practice6/lapka-profile.png" alt="Профиль вошедшего пользователя" width="240"/>
  <img src="docs/practice6/lapka-lab.png" alt="Проверка слоёв" width="240"/>
</p>

<p align="center">
  <sub>Профиль собран по сессии: test, test@lapka.ru. «Проверка слоёв» осталась отдельным фрагментом и по-прежнему показывает приюты и питомцев.</sub>
</p>

---

## Соответствие методичке

| Требование | Как сделано |
|------------|-------------|
| Модуль `FragmentApp` | `Practice6`, `include(":FragmentApp")` |
| Номер по списку через `Bundle`, ключ `my_number_student` | `MainActivity` кладёт `6`, `TodoFragment` читает `requireArguments()` |
| В разметке контейнера нет `android:name` | `activity_main.xml`, только `FragmentContainerView` |
| Фрагмент добавляется кодом и не дублируется после поворота | `if (savedInstanceState == null)` |
| Список дел и CheckBox | `Todo`, `TodoAdapter` |
| Два фрагмента: список и справка | `CountryFragment` и `DetailsFragment` |
| Общая ViewModel активности | `ShareViewModel`, `ViewModelProvider(requireActivity())` |
| Выбор пункта обновляет справку | `select` → `LiveData` → тексты карточки |
| Fragment Result API | ключи `requestKey` и `key` |
| Приёмник — нижняя шторка | `BottomSheetFragment` слушает результат в `onCreate` |
| Контрольное: экраны своего приложения — фрагменты | приюты, карточка, питомцы, профиль, проверка слоёв |
| У карточки есть возврат назад | в практике 6 — `addToBackStack`, в практике 7 тот же экран в графе навигации |
| Скрины приложены | `docs/practice6/*.png` |
