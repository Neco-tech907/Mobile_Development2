# Практическая работа № 7
### Navigation Component, Bottom Navigation и Navigation Drawer

Язык реализации — **Java**

| | |
|---|---|
| Студент | Иванов Раул Рашадович БСБО-09-23 |
| Учебные модули | [`Practice7/`](../Practice7/) |
| Пакет своего приложения | `ru.mirea.ivanovrr.lapka` |

---

## Содержание

- [Что требовалось](#что-требовалось)
- [1. BottomNavigationApp: городские маршруты](#1-bottomnavigationapp-городские-маршруты)
- [2. NavigationDrawerApp: читальня](#2-navigationdrawerapp-читальня)
- [3. Lapka: граф и нижнее меню](#3-lapka-граф-и-нижнее-меню)
- [Соответствие методичке](#соответствие-методичке)

---

## Что требовалось

| § | Задание | Где |
|---|---------|-----|
| 1 | Модуль `BottomNavigationApp`: своя концепция, нижнее меню, иконки, своя палитра | [`Practice7/BottomNavigationApp`](../Practice7/BottomNavigationApp) |
| 2 | Модуль `NavigationDrawerApp`: своя концепция, боковая шторка, своя палитра, закрытие шторки кнопкой Back | [`Practice7/NavigationDrawerApp`](../Practice7/NavigationDrawerApp) |
| Контрольное | Своё приложение: Navigation Component и Bottom Navigation или Navigation Drawer | [`Lapka/`](../Lapka/) |

Два учебных приложения вынесены в отдельный проект `Practice7`:

```
Practice7/
├── BottomNavigationApp/
└── NavigationDrawerApp/
```

```kotlin
rootProject.name = "Practice7"
include(":BottomNavigationApp")
include(":NavigationDrawerApp")
```

Оба модуля и «Лапка» подключают Navigation 2.8.9:

```kotlin
// gradle/libs.versions.toml
navigation = "2.8.9"
navigation-fragment = { group = "androidx.navigation", name = "navigation-fragment", version.ref = "navigation" }
navigation-ui = { group = "androidx.navigation", name = "navigation-ui", version.ref = "navigation" }

implementation(libs.navigation.fragment)
implementation(libs.navigation.ui)
```

Идентификаторы пунктов меню совпадают с id назначений в графе. Иначе `NavigationUI.setupWithNavController` не переключает вкладки.

---

## 1. BottomNavigationApp: городские маршруты

Пакет `ru.mirea.ivanovrr.bottomnavigationapp`. Концепция — прогулки по району. Три раздела: «Маршруты», «Карта», «Профиль». Карта учебная: четыре цветных квартала, без Google Maps. Палитра отдельно от «Лапки»: синий `#1B3A4B`, янтарь `#E8A838`, фон `#F4F7FB`.

Хост — `NavHostFragment` с графом `nav_graph`. Стартовое назначение — `routesFragment`.

```xml
<navigation app:startDestination="@id/routesFragment">
    <fragment
        android:id="@+id/routesFragment"
        android:name="ru.mirea.ivanovrr.bottomnavigationapp.RoutesFragment"
        android:label="@string/nav_routes" />
    <fragment
        android:id="@+id/mapFragment"
        android:name="ru.mirea.ivanovrr.bottomnavigationapp.MapFragment"
        android:label="@string/nav_map" />
    <fragment
        android:id="@+id/profileFragment"
        android:name="ru.mirea.ivanovrr.bottomnavigationapp.ProfileFragment"
        android:label="@string/nav_profile" />
</navigation>
```

Все три раздела верхнего уровня. Если в `AppBarConfiguration` оставить только старт, на «Карте» и «Профиле» появляется стрелка «вверх». Поэтому в конфигурацию входят все три id, и панель только меняет заголовок.

```java
AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
        R.id.routesFragment, R.id.mapFragment, R.id.profileFragment)
        .build();
NavigationUI.setupWithNavController(toolbar, navController, appBarConfiguration);
NavigationUI.setupWithNavController(bottomNav, navController);
```

Иконки — свои vector drawable: маршрут, метка, человек. Цвет выбранного пункта берётся из `res/color/bottom_nav.xml`.

<p align="center">
  <img src="docs/practice7/routes.png" alt="Вкладка Маршруты" width="240"/>
  <img src="docs/practice7/map.png" alt="Вкладка Карта" width="240"/>
  <img src="docs/practice7/profile.png" alt="Вкладка Профиль" width="240"/>
</p>

<p align="center">
  <sub>Нижнее меню переключает три назначения одного графа. Жёлтым на схеме отмечен маршрут «Набережная». На профиле — Иванов Раул, БСБО-09-23.</sub>
</p>

---

## 2. NavigationDrawerApp: читальня

Пакет `ru.mirea.ivanovrr.navigationdrawerapp`. Концепция — домашняя библиотека. Шторка слева: «Полки», «Авторы», «О приложении». Палитра коричневая: `#3D2B1F` и терракота `#C45C26`, фон `#F7F1E8`.

Корень разметки — `DrawerLayout`. Слева основной экран с `Toolbar` и `NavHostFragment`, справа `NavigationView` с шапкой и меню. Шапка: «Читальня», «Домашняя библиотека», «Иванов Раул · БСБО-09-23».

`AppBarConfiguration` получает открываемый layout и три верхних назначения. Тогда в панели вместо стрелки остаётся кнопка меню, а `NavigationUI` связывает пункты шторки с графом.

```java
appBarConfiguration = new AppBarConfiguration.Builder(
        R.id.shelvesFragment, R.id.authorsFragment, R.id.aboutFragment)
        .setOpenableLayout(drawer)
        .build();
NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
NavigationUI.setupWithNavController(navView, navController);
```

Кнопка Back закрывает шторку и не уходит с экрана. Слушатель включён только пока шторка открыта. Когда она закрыта, жест «Назад» обрабатывает навигация.

```java
OnBackPressedCallback closeDrawer = new OnBackPressedCallback(false) {
    @Override
    public void handleOnBackPressed() {
        drawer.closeDrawer(GravityCompat.START);
    }
};
drawer.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
    @Override
    public void onDrawerOpened(@NonNull View drawerView) {
        closeDrawer.setEnabled(true);
    }

    @Override
    public void onDrawerClosed(@NonNull View drawerView) {
        closeDrawer.setEnabled(false);
    }
});
getOnBackPressedDispatcher().addCallback(this, closeDrawer);
```

`onSupportNavigateUp` отдаёт нажатие кнопки меню в `NavigationUI.navigateUp`. На открытой шторке это тоже её закрывает.

Проверка на эмуляторе: шторка открыта, в иерархии есть пункт «О приложении». После Back этого пункта на экране нет, полки остаются на месте.

<p align="center">
  <img src="docs/practice7/shelves.png" alt="Полки" width="240"/>
  <img src="docs/practice7/drawer.png" alt="Открытая шторка" width="240"/>
</p>

<p align="center">
  <sub>Слева — стартовый раздел. Справа — шторка: шапка с именем и группой, выбран пункт «Полки».</sub>
</p>

<p align="center">
  <img src="docs/practice7/authors.png" alt="Авторы" width="240"/>
  <img src="docs/practice7/about.png" alt="О приложении" width="240"/>
</p>

<p align="center">
  <sub>Пункты шторки открывают другие назначения того же графа. Кнопка меню на панели остаётся: это верхний уровень, не вложенный экран.</sub>
</p>

---

## 3. Lapka: граф и нижнее меню

Контрольное задание — Navigation Component в своём приложении. Ручные `replace` и `addToBackStack` из практики 6 заменены графом `res/navigation/nav_graph.xml`.

Верхний уровень, он же пункты `menu/bottom_nav.xml`:

| Пункт | Назначение | Фрагмент |
|-------|------------|----------|
| Приюты | `sheltersFragment` | `SheltersFragment` |
| Питомцы | `petsFragment` | `PetsFragment` |
| Профиль | `profileFragment` | `ProfileFragment` |

Карточка и проверка слоёв в меню не входят. На них ведут действия внутри списка: нажатие на приют и кнопка «Проверка слоёв».

```java
Navigation.findNavController(view).navigate(R.id.shelterDetailsFragment, detailsArgs(shelter));
Navigation.findNavController(view).navigate(R.id.labFragment);
```

Аргументы карточки — строки `name`, `type`, `address`, `phone`, `hours`, `image`. Пустая строка подставляется вместо `null`, чтобы обязательный аргумент не пропал из `Bundle`.

Активность больше не выбирает фрагмент сама. Она находит `NavHostFragment`, связывает нижнее меню с контроллером и прячет меню вне трёх верхних экранов.

```java
NavigationUI.setupWithNavController(bottomNav, navController);
navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
    int id = destination.getId();
    boolean topLevel = id == R.id.sheltersFragment
            || id == R.id.petsFragment
            || id == R.id.profileFragment;
    bottomNav.setVisibility(topLevel ? View.VISIBLE : View.GONE);
});
```

«Назад» с карточки и с проверки слоёв снимает назначение со стека графа и возвращает список. Выход из аккаунта по-прежнему слушается в активности: `getLoggedOut()` открывает `AuthActivity` и закрывает текущую.

<p align="center">
  <img src="docs/practice7/lapka-shelters.png" alt="Лапка: приюты и нижнее меню" width="240"/>
  <img src="docs/practice7/lapka-pets.png" alt="Лапка: питомцы" width="240"/>
</p>

<p align="center">
  <sub>Нижнее меню переключает приюты и питомцев. Оба списка — назначения одного графа, фото по-прежнему грузит Picasso.</sub>
</p>

<p align="center">
  <img src="docs/practice7/lapka-profile.png" alt="Лапка: профиль" width="240"/>
  <img src="docs/practice7/lapka-details.png" alt="Лапка: карточка без нижнего меню" width="240"/>
</p>

<p align="center">
  <sub>Профиль — третья вкладка, на ней сессия test@lapka.ru. Карточка открыта поверх списка: нижнее меню скрыто, «Назад» возвращает к приютам.</sub>
</p>

---

## Соответствие методичке

| Требование | Как сделано |
|------------|-------------|
| Модуль `BottomNavigationApp` | `Practice7`, `include(":BottomNavigationApp")` |
| Своя концепция и палитра нижнего меню | «Городские маршруты», синий и янтарь |
| Иконки | `ic_nav_routes`, `ic_nav_map`, `ic_nav_profile` |
| Нижнее меню связано с графом | `NavigationUI.setupWithNavController`, id пунктов = id назначений |
| Три вкладки без стрелки «вверх» | все три id в `AppBarConfiguration` |
| Модуль `NavigationDrawerApp` | `include(":NavigationDrawerApp")` |
| Своя концепция и палитра шторки | «Читальня», коричневый и терракота |
| `DrawerLayout` + `NavigationView` | `activity_main.xml`, шапка `nav_header` |
| Закрытие шторки кнопкой Back | `OnBackPressedCallback` включён только при открытой шторке |
| Контрольное: Navigation Component | `Lapka` `nav_graph.xml`, `NavHostFragment` |
| Контрольное: Bottom Navigation | меню «Приюты / Питомцы / Профиль» |
| Вложенные экраны закрываются «Назад» | карточка и «Проверка слоёв» не в нижнем меню, панель на них скрыта |
| Скрины приложены | `docs/practice7/*.png` |
