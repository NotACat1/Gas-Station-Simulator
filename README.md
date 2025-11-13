# ⛽ Gas Station Simulator — симулятор АЗС на Jetpack Compose

> 💡 _Образовательное Android-приложение, моделирующее работу автозаправочной станции. Управляй сменами, добавляй топливо, создавай заказы и анализируй выручку — всё в современном стиле Material 3._

---

## 🌟 Основные возможности

- ✅ **Управление топливом** — добавляй, редактируй и удаляй виды топлива прямо в настройках
- 🧾 **Создание заказов** — выбирай топливо, указывай количество и формируй заказ
- 💸 **Автоматический расчёт стоимости** — мгновенно подсчитывается итоговая сумма
- 📊 **Учёт смен** — начинай и завершай смены, просматривай историю и общую выручку
- 🛠️ **Редактирование заказов** — изменяй и удаляй заказы прямо во время активной смены
- 🧮 **Отчёты по сменам** — анализируй суммарную выручку и объём реализованного топлива
- 🎨 **Современный дизайн** — Material 3 с поддержкой тёмной и светлой тем, адаптивная цветовая палитра
- 💡 **Чистая архитектура (MVVM)** — чёткое разделение логики и интерфейса, реактивное обновление состояния

---

## ⚙️ Используемые технологии

<div align="center">

| 💻 Технология                                                                                                                   | 🧩 Назначение                                         |
| :------------------------------------------------------------------------------------------------------------------------------ | :---------------------------------------------------- |
| ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white&style=for-the-badge)                           | Основной язык разработки                              |
| ![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white&style=for-the-badge) | Декларативный UI                                      |
| ![Material 3](https://img.shields.io/badge/Material_Design_3-6200EE?logo=materialdesign&logoColor=white&style=for-the-badge)    | Современные компоненты интерфейса                     |
| ![Room](https://img.shields.io/badge/Room_Database-4CAF50?logo=android&logoColor=white&style=for-the-badge)                     | Локальное хранение данных                             |
| ![Hilt](https://img.shields.io/badge/Hilt_DI-673AB7?logo=dagger&logoColor=white&style=for-the-badge)                            | Внедрение зависимостей                                |
| ![Navigation Compose](https://img.shields.io/badge/Navigation-FF9800?logo=android&logoColor=white&style=for-the-badge)          | Навигация между экранами                              |
| ![ViewModel](https://img.shields.io/badge/ViewModel-009688?logo=android&logoColor=white&style=for-the-badge)                    | Управление состоянием                                 |
| ![Dynamic Color](https://img.shields.io/badge/Dynamic_Color-03A9F4?logo=android&logoColor=white&style=for-the-badge)            | Поддержка динамической цветовой палитры (Android 12+) |

</div>

---

## 📱 Скриншоты

|                            Управление сменами                            |                          Активная смена                          |                         Настройки топлива                          |
| :----------------------------------------------------------------------: | :--------------------------------------------------------------: | :----------------------------------------------------------------: |
| ![Shift Management](https://github.com/user-attachments/assets/15743294-4069-4238-93c5-b36e17ac777a) | ![Active Shift](https://github.com/user-attachments/assets/b076792c-c5c1-4a15-9c3c-5cf0169e65fc) | ![Fuel Settings](https://github.com/user-attachments/assets/357bafff-4a80-448e-b7db-76e7d2cd6387) |

> _Современный интерфейс, чистая архитектура и плавная работа — всё, как на настоящей АЗС._

---

## 🧩 Архитектура проекта

```plaintext
app/
 ├─ data/
 │   ├─ db/
 │   │   ├─ entities/      # Таблицы Room (FuelType, Sale, Shift)
 │   │   └─ dao/           # DAO-интерфейсы для запросов
 │   └─ repository/        # Репозитории для работы с данными
 ├─ ui/
 │   └─ screens/
 │       ├─ shift_management/  # Экран управления сменами
 │       ├─ active_shift/      # Экран активной смены и заказов
 │       └─ settings/          # Экран настройки топлива
 ├─ viewmodel/                 # ViewModel для экранов
 └─ utils/                     # Утилиты и форматирование данных
```

> Основано на **MVVM** + **Jetpack Compose Navigation**
> Чистая логика, реактивный UI и хранение данных через **Room + Hilt**

---

## 🚀 Запуск проекта

```bash
# 1. Клонируй репозиторий
git clone https://github.com/NotACat1/Gas-Station-Simulator.git

# 2. Открой проект в Android Studio (Arctic Fox или выше)

# 3. Собери и запусти на устройстве или эмуляторе
```

> Требуется **Android SDK 33+** и **Kotlin 1.9+**

---

## 🧠 Образовательная цель

Проект разработан для демонстрации:

- работы с **Jetpack Compose** и **Material 3**
- принципов архитектуры **MVVM**
- применения **Room** и **Hilt**
- реактивного управления состоянием (`StateFlow`, `collectAsState`)
- построения удобного интерфейса без использования фрагментов
