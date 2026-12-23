# Noda

Noda — Android-приложение для заметок. Заметки и коллекции хранятся локально на устройстве. AI может отвечать на вопросы по заметкам и помогать искать их по смыслу, но не меняет содержимое без действия пользователя.

## Что уже работает

- Создание, просмотр, редактирование и удаление заметок с заголовком, текстом и изображениями.
- Связанные заметки и добавление заметки в несколько коллекций.
- Создание, просмотр, редактирование и удаление коллекций; для коллекций можно выбрать цвет и узор.
- Обычный поиск по заголовкам и тексту, фильтры по коллекциям, изображениям и датам.
- Экран AI-чата с ответами по контексту заметок через Cloud.ru Foundation Models.
- Переключатель поиска с AI: при выключении используется обычный поиск по тексту.
- Настройки внешнего вида, включая светлую и тёмную темы.
- Локальное сохранение заметок, коллекций и части настроек через SharedPreferences.

История AI-чатов пока демонстрационная: сообщения чатов не сохраняются как постоянные диалоги между запусками. Аккаунт и синхронизация между устройствами не реализованы.

## Технологии и требования

- Android, Kotlin и Jetpack Compose.
- Android Gradle Plugin 9.1.1 и Gradle 9.3.1 (версия Gradle закреплена wrapper-файлом).
- JDK 17 или новее; удобнее выбрать встроенный JBR из Android Studio.
- Android SDK Platform 36.1. Устройство или эмулятор должен работать на Android 8.0 (API 26) или новее.
- Для AI-функций нужны интернет и API-ключ Cloud.ru. Без ключа приложение можно собрать и открыть, но запросы к AI не заработают.

## Запуск в Android Studio

1. Установите Android Studio и Android SDK Platform 36.1 через **Tools → SDK Manager → SDK Platforms**. В разделе **SDK Tools** оставьте установленными Android SDK Build-Tools и Android SDK Platform-Tools.
2. Склонируйте репозиторий и откройте в Android Studio папку проекта, в которой лежат `settings.gradle.kts` и `gradlew.bat`. Например, в PowerShell:

   ```powershell
   git clone https://github.com/linearaggression/Noda.git
   cd Noda
   ```

3. Дождитесь Gradle Sync. Если Android Studio спросит, выберите JDK из **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**; подходит встроенный JBR Android Studio (JDK 17+).
4. Для AI добавьте ключ в корневой `local.properties` — файл находится рядом с `settings.gradle.kts`. Android Studio обычно создаёт его сама при настройке SDK. Сохраните существующую строку `sdk.dir` и добавьте отдельной строкой:

   ```properties
   cloudRuApiKey=ВАШ_API_КЛЮЧ
   ```

   Не добавляйте ключ в Git и не публикуйте APK, собранный с личным ключом. `local.properties` игнорируется Git. Если AI не нужен, этот шаг можно пропустить.
5. Создайте или запустите Android-эмулятор с API 26+ либо подключите устройство с включённой USB-отладкой.
6. Выберите конфигурацию `app` и устройство в верхней панели Android Studio, затем нажмите **Run**.

## Сборка из PowerShell

Откройте PowerShell в корневой папке репозитория. При необходимости задайте JDK из Android Studio (путь может отличаться):

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Собрать debug APK:

```powershell
.\gradlew.bat :app:assembleDebug
```

APK появится в `app\build\outputs\apk\debug\app-debug.apk`.

Установить на запущенный эмулятор или подключённое устройство:

```powershell
.\gradlew.bat :app:installDebug
```

При первой сборке Gradle скачает нужную версию Gradle и зависимости. Если SDK установлен не в стандартном месте, укажите путь к нему в `sdk.dir` в корневом `local.properties` либо откройте проект в Android Studio и настройте SDK там.

## Проверка AI

Для AI-чата и поиска по смыслу необходимы `cloudRuApiKey` в `local.properties` и доступ к `foundation-models.api.cloud.ru` с эмулятора или устройства. Если обычные заметки работают, а AI сообщает об ошибке сети, проверьте интернет именно на устройстве и доступность API из его сети. Ключ хранится локально для разработки; включение его в клиентский APK не подходит для публичного production-релиза.

## Структура проекта

- `app/src/main/java/com/noda/notes/NotesScreen.kt` — Compose-экраны, навигация, состояние и локальное хранение.
- `app/src/main/java/com/noda/notes/AiChatRepository.kt` — запросы AI-чата к Cloud.ru.
- `app/src/main/java/com/noda/notes/NoteSearchRepository.kt` — поиск заметок с помощью AI.
- `app/src/main/res/` — ресурсы Android-приложения.
- `design/` — макеты и референсы экранов. Эта папка не включается в коммиты.

## Правила разработки

Правила коммитов и работы Codex описаны в [`AGENTS.md`](AGENTS.md).
