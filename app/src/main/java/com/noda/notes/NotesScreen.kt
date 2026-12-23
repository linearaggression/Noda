package com.noda.notes

import android.content.res.Configuration
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import android.widget.Toast
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import kotlin.random.Random
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

private val Paper get() = if (NodaThemeState.darkMode) Color(0xFF1B1816) else Color(0xFFF4E9DD)
private val Ink get() = if (NodaThemeState.darkMode) Color(0xFFF0E6DD) else Color(0xFF332F2E)
private val MutedInk get() = if (NodaThemeState.darkMode) Color(0xFFB5A69A) else Color(0xFF82736A)
private val Accent get() = NodaThemeState.accentColor()
private val SoftTerracotta get() = NodaThemeState.softAccentColor()
private val AccentStrong get() = NodaThemeState.strongAccentColor()
private val CardBorder get() = if (NodaThemeState.darkMode) Color(0xFF4D443D) else Color(0xFFE2D3C5)

private object NodaThemeState {
    var darkMode by mutableStateOf(false)
    var accentChoice by mutableStateOf("Терракотовый")

    fun accentColor(): Color = when (accentChoice) {
        "Оливковый" -> Color(0xFF6B8E5B)
        "Синий" -> Color(0xFF4A78A8)
        else -> Color(0xFFE95B52)
    }

    fun softAccentColor(): Color = when (accentChoice) {
        "Оливковый" -> Color(0xFF7D9A6D)
        "Синий" -> Color(0xFF6C92B8)
        else -> Color(0xFFC98778)
    }

    fun strongAccentColor(): Color = when (accentChoice) {
        "Оливковый" -> if (darkMode) Color(0xFF93B381) else Color(0xFF5D7A4E)
        "Синий" -> if (darkMode) Color(0xFF84AAD1) else Color(0xFF4C7299)
        else -> if (darkMode) Color(0xFFD68272) else Color(0xFFB96859)
    }

    fun resolve(color: Color): Color {
        if (!darkMode) return color
        val max = maxOf(color.red, color.green, color.blue)
        val min = minOf(color.red, color.green, color.blue)
        val saturation = if (max == 0f) 0f else (max - min) / max
        val luminance = color.red * 0.2126f + color.green * 0.7152f + color.blue * 0.0722f
        val isTranslucentScrim = color.alpha < 0.95f && luminance < 0.12f
        if (isTranslucentScrim) return color
        val resolved = if (saturation > 0.2f) {
            when {
                luminance > 0.8f -> Color(0xFF6D554B)
                luminance < 0.2f -> Color(0xFFB99A8B)
                else -> color
            }
        } else {
            when {
                luminance > 0.955f -> Color(0xFF2B2623)
                luminance > 0.86f -> Color(0xFF1E1B18)
                luminance > 0.72f -> Color(0xFF3E3731)
                luminance > 0.45f -> Color(0xFF9E8F84)
                luminance > 0.2f -> Color(0xFFB8A99D)
                else -> Color(0xFFF0E6DD)
            }
        }
        return resolved.copy(alpha = color.alpha)
    }
}

internal data class NotePreview(
    val collection: String,
    val title: String,
    val excerpt: String,
    val date: String,
    val hasImage: Boolean = false,
    val daysAgo: Int = 0,
    val relatedTitles: Set<String> = emptySet(),
    val imageUri: String? = null,
    val collectionNames: Set<String> = setOf(collection),
    val id: String = java.util.UUID.randomUUID().toString()
)

private fun pluralRu(count: Int, one: String, few: String, many: String): String {
    val mod100 = kotlin.math.abs(count) % 100
    val mod10 = mod100 % 10
    return when {
        mod100 in 11..19 -> many
        mod10 == 1 -> one
        mod10 in 2..4 -> few
        else -> many
    }
}

private const val NODA_LOCAL_PREFS = "noda_local_data"
private const val PREF_USER_NOTES = "user_notes"
private const val PREF_SEARCH_DEMO_SEEDED = "search_demo_seeded_v1"
private const val PREF_CREATED_COLLECTIONS = "created_collections"
private const val PREF_REPLACED_PREVIEWS = "replaced_preview_titles"
private const val PREF_DELETED_COLLECTIONS = "deleted_collection_names"
private const val PREF_NOTES_COLUMNS = "notes_columns"
private const val PREF_THEME_CHOICE = "theme_choice"
private const val PREF_TEXT_SCALE = "text_scale"
private const val PREF_ACCENT_CHOICE = "accent_choice"
private const val PREF_PROFILE_NAME = "profile_name"
private const val PREF_AI_CHATS = "ai_chats_v1"
private const val PREF_AI_CHATS_SEEDED = "ai_chats_seeded_v1"

private fun NotePreview.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("collection", collection)
    put("title", title)
    put("excerpt", excerpt)
    put("date", date)
    put("hasImage", hasImage)
    put("daysAgo", daysAgo)
    put("relatedTitles", JSONArray(relatedTitles.toList()))
    put("imageUri", imageUri ?: JSONObject.NULL)
    put("collectionNames", JSONArray(collectionNames.toList()))
}

private fun noteFromJson(json: JSONObject): NotePreview = NotePreview(
    collection = json.optString("collection", "Личное"),
    title = json.optString("title", "Без названия"),
    excerpt = json.optString("excerpt"),
    date = json.optString("date", "сегодня"),
    hasImage = json.optBoolean("hasImage"),
    daysAgo = json.optInt("daysAgo"),
    relatedTitles = json.optJSONArray("relatedTitles").toStringSet(),
    imageUri = json.optString("imageUri").takeUnless { it.isBlank() || it == "null" },
    collectionNames = json.optJSONArray("collectionNames").toStringSet().ifEmpty {
        setOf(json.optString("collection", "Личное"))
    },
    id = json.optString("id").ifBlank { java.util.UUID.randomUUID().toString() }
)

private fun JSONArray?.toStringSet(): Set<String> = buildSet {
    if (this@toStringSet == null) return@buildSet
    for (index in 0 until length()) add(optString(index))
}

private fun loadUserNotes(prefs: SharedPreferences): List<NotePreview> = runCatching {
    val array = JSONArray(prefs.getString(PREF_USER_NOTES, "[]"))
    List(array.length()) { index -> noteFromJson(array.getJSONObject(index)) }
}.getOrDefault(emptyList())

private fun loadInitialNotes(prefs: SharedPreferences): List<NotePreview> {
    val savedNotes = loadUserNotes(prefs)
    if (savedNotes.isNotEmpty() || prefs.getBoolean(PREF_SEARCH_DEMO_SEEDED, false)) return savedNotes
    prefs.edit().putBoolean(PREF_SEARCH_DEMO_SEEDED, true).apply()
    return searchDemoNotes
}

private fun CreatedCollection.toJson(): JSONObject = JSONObject().apply {
    put("name", name)
    put("description", description)
    put("color", color.toArgb())
    put("patternSeed", patternSeed)
}

private fun loadCreatedCollections(prefs: SharedPreferences): List<CreatedCollection> = runCatching {
    val array = JSONArray(prefs.getString(PREF_CREATED_COLLECTIONS, "[]"))
    List(array.length()) { index ->
        val json = array.getJSONObject(index)
        CreatedCollection(
            name = json.optString("name"),
            description = json.optString("description"),
            color = Color(json.optInt("color", Color(0xFFEBD6C8).toArgb())),
            patternSeed = json.optInt("patternSeed")
        )
    }
}.getOrDefault(emptyList())

private val searchDemoNotes = listOf(
    NotePreview(
        collection = "Работа",
        title = "Поиск по заметкам Noda",
        excerpt = "Для первого прототипа объединить SQLite FTS5 и семантический поиск по эмбеддингам. Сначала взять кандидатов из обоих списков, затем свести позиции через Reciprocal Rank Fusion (RRF). Проверить запросы «RRF», «найти мысль другими словами» и «заметка про FTS5».",
        date = "сегодня",
        daysAgo = 0,
        relatedTitles = setOf("Набор запросов для проверки поиска", "Индекс заметок")
    ),
    NotePreview(
        collection = "Работа",
        title = "Набор запросов для проверки поиска",
        excerpt = "Точные слова: эмбеддинг, FTS5, cosine similarity, RRF. Смысловые запросы: «где я записал, как объединять результаты», «как найти заметку, если забыл формулировку», «что помогает искать по смыслу». В выдаче должны быть заметки про гибридный поиск и индекс.",
        date = "сегодня",
        daysAgo = 0,
        relatedTitles = setOf("Поиск по заметкам Noda", "Индекс заметок")
    ),
    NotePreview(
        collection = "Работа",
        title = "Индекс заметок",
        excerpt = "Пересчитывать локальный вектор только после создания или изменения заголовка и текста. Удалять запись индекса вместе с заметкой. Для обычных слов использовать FTS5 с русской токенизацией; отдельно проверить слова Noda, ONNX и GigaChat, чтобы не потерять редкие термины.",
        date = "вчера",
        daysAgo = 1,
        relatedTitles = setOf("Поиск по заметкам Noda", "Набор запросов для проверки поиска")
    ),
    NotePreview(
        collection = "Работа",
        title = "Интервью о ведении заметок",
        excerpt = "На интервью несколько человек сказали, что помнят мысль, но не фразу, которой её записали. Один ищет идеи для поездки по слову «отпуск», хотя в заметке написано «выходные у воды». Для поиска важны смысл, названия и точные термины.",
        date = "2 дня назад",
        daysAgo = 2
    ),
    NotePreview(
        collection = "Поездки",
        title = "Выходные у воды",
        excerpt = "Идея короткой поездки без плотного расписания: электричка утром, прогулка вдоль берега, обед в небольшом кафе и обратно до темноты. Взять удобную обувь, зарядку и внешний аккумулятор. Запасной вариант на дождь — музей рядом со станцией.",
        date = "3 дня назад",
        daysAgo = 3,
        hasImage = true
    ),
    NotePreview(
        collection = "Дом",
        title = "Ужин на несколько дней",
        excerpt = "Приготовить большую кастрюлю чечевичного супа и запечь овощи: морковь, картофель, перец и кабачок. Часть убрать в морозилку порциями. На быстрый обед останется добавить хлеб и зелень. Купить красную чечевицу, лимон и йогурт.",
        date = "4 дня назад",
        daysAgo = 4
    ),
    NotePreview(
        collection = "Работа",
        title = "Фокус без постоянных переключений",
        excerpt = "На сложную задачу выделить один спокойный отрезок утром, закрыть почту и мессенджеры, записать следующий конкретный шаг. После 40–50 минут сделать паузу и пройтись. Метод Pomodoro можно попробовать для коротких рутинных дел, но не дробить им глубокую работу.",
        date = "5 дней назад",
        daysAgo = 5
    ),
    NotePreview(
        collection = "Покупки",
        title = "Подарок маме на день рождения",
        excerpt = "Посмотреть мастер-класс по керамике или билеты на камерный концерт. Ей нравятся практичные вещи ручной работы, тёплые шарфы и прогулки по новым местам. Спросить сестру, свободна ли суббота 18-го; заказать заранее, если выберем занятие.",
        date = "6 дней назад",
        daysAgo = 6
    ),
    NotePreview(
        collection = "Идеи",
        title = "Точки для работы вне дома",
        excerpt = "Найти тихое место, где можно провести пару часов с ноутбуком: стабильный Wi-Fi, розетки у столов, не слишком громкая музыка и нормальный кофе. Проверить библиотеку на Лесной и кофейню во дворе у метро. Для звонков лучше выбрать отдельную переговорную.",
        date = "7 дней назад",
        daysAgo = 7
    ),
    NotePreview(
        collection = "Здоровье",
        title = "Спокойный вечер перед ранним утром",
        excerpt = "Чтобы легче проснуться, собрать вещи и одежду с вечера, поставить телефон заряжаться не у кровати и оставить на столе стакан воды. Перед сном приглушить свет, закончить рабочие сообщения и почитать бумажную книгу. Утром не придётся искать ключи и спешить.",
        date = "8 дней назад",
        daysAgo = 8
    ),
    NotePreview(
        collection = "Учёба",
        title = "Повторение английских слов",
        excerpt = "Не перечитывать весь список подряд: закрыть перевод, попробовать вспомнить значение, затем составить короткое предложение. Слова, которые не вспоминаются, вынести в отдельную стопку и повторить завтра. Для поездки отдельно сохранить фразы про билет, платформу и заселение.",
        date = "9 дней назад",
        daysAgo = 9
    ),
    NotePreview(
        collection = "Дом",
        title = "Что проверить перед отъездом",
        excerpt = "Закрыть окна, выключить плиту и воду, вынести мусор, полить растения и оставить запасной ключ у соседки. В дорогу положить документы, наушники, зарядное устройство и таблетки от укачивания. Сфотографировать показания счётчиков перед длительной поездкой.",
        date = "10 дней назад",
        daysAgo = 10
    ),
    NotePreview(
        collection = "Работа",
        title = "Идеи из обратной связи",
        excerpt = "Люди хотят быстро сохранить мысль одной строкой, а разобраться с ней позже. Нужны поиск без точного совпадения слов, понятные коллекции и связи между записями. AI может предложить похожие заметки, но не должен менять текст или объединять записи без решения пользователя.",
        date = "12 дней назад",
        daysAgo = 12,
        relatedTitles = setOf("Интервью о ведении заметок", "Поиск по заметкам Noda")
    )
)

private const val MILLIS_PER_DAY = 86_400_000L

private fun utcTodayStartMillis(): Long {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

private fun formatDateRange(start: Long?, end: Long?): String {
    if (start == null && end == null) return "Любая дата"
    val formatter = SimpleDateFormat("d MMM", Locale.forLanguageTag("ru"))
    return when {
        start != null && end != null -> "${formatter.format(Date(start))} — ${formatter.format(Date(end))}"
        start != null -> "С ${formatter.format(Date(start))}"
        else -> "По ${formatter.format(Date(end!!))}"
    }
}

@Composable
fun NotesScreen() {
    val context = LocalContext.current
    val localPrefs = remember(context) { context.getSharedPreferences(NODA_LOCAL_PREFS, android.content.Context.MODE_PRIVATE) }
    val userNotes = remember(localPrefs) { androidx.compose.runtime.mutableStateListOf<NotePreview>().apply { addAll(loadInitialNotes(localPrefs)) } }
    var showNoteEditor by remember { mutableStateOf(false) }
    var showCollectionEditor by remember { mutableStateOf(false) }
    val createdCollections = remember(localPrefs) { mutableStateListOf<CreatedCollection>().apply { addAll(loadCreatedCollections(localPrefs)) } }
    val deletedCollectionNames = remember(localPrefs) {
        androidx.compose.runtime.mutableStateListOf<String>().apply {
            addAll(localPrefs.getStringSet(PREF_DELETED_COLLECTIONS, emptySet()).orEmpty())
        }
    }
    var openedCollection by remember { mutableStateOf<CreatedCollection?>(null) }
    var creationDraftId by remember { mutableStateOf<String?>(null) }
    val replacedPreviewTitles = remember(localPrefs) {
        androidx.compose.runtime.mutableStateListOf<String>().apply {
            addAll(localPrefs.getStringSet(PREF_REPLACED_PREVIEWS, emptySet()).orEmpty())
        }
    }
    var openedNoteId by remember { mutableStateOf<String?>(null) }
    val aiChats = remember(localPrefs) { mutableStateListOf<AiChatPreview>().apply { addAll(loadInitialAiChats(localPrefs)) } }
    var showAiChat by remember { mutableStateOf(false) }
    var activeAiChatId by remember { mutableStateOf<String?>(null) }
    var aiFocusedNoteId by remember { mutableStateOf<String?>(null) }
    var aiChatSession by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var rankedSearchNotes by remember { mutableStateOf<List<NotePreview>?>(null) }
    var semanticSearchStatus by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf("Заметки") }
    var noteSortExpanded by remember { mutableStateOf(false) }
    var settingsPage by remember { mutableStateOf<String?>(null) }
    var aiSearchEnabled by remember { mutableStateOf(localPrefs.getBoolean("ai_search_enabled", true)) }
    var notesColumns by remember { mutableStateOf(localPrefs.getInt(PREF_NOTES_COLUMNS, 1).coerceIn(1, 3)) }
    var themeChoice by remember { mutableStateOf(localPrefs.getString(PREF_THEME_CHOICE, "Светлая") ?: "Светлая") }
    val openAccountSettings = { selectedTab = "Настройки"; settingsPage = "Аккаунт" }
    var textScale by remember { mutableStateOf(localPrefs.getFloat(PREF_TEXT_SCALE, 1f).coerceIn(0.85f, 1.25f)) }
    var accentChoice by remember { mutableStateOf(localPrefs.getString(PREF_ACCENT_CHOICE, "Терракотовый") ?: "Терракотовый") }
    var profileName by remember { mutableStateOf(localPrefs.getString(PREF_PROFILE_NAME, "") ?: "") }
    val profileInitial = profileName.trim().firstOrNull()?.uppercase() ?: "И"
    val configuration = LocalConfiguration.current
    val isDarkMode = themeChoice == "Тёмная" ||
        (themeChoice == "Системная" && (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
    NodaThemeState.darkMode = isDarkMode
    NodaThemeState.accentChoice = accentChoice
    LaunchedEffect(isDarkMode) {
        (context as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = if (isDarkMode) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            },
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
    }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var dataMessage by remember { mutableStateOf<String?>(null) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        var imported = 0
        uris.forEach { uri ->
            runCatching {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val fileName = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: "Импортированная заметка"
                val isMarkdown = uri.toString().endsWith(".md", ignoreCase = true) || content.trimStart().startsWith("# ")
                val title = if (isMarkdown) content.lineSequence().firstOrNull { it.startsWith("# ") }?.removePrefix("# ")?.trim().orEmpty().ifBlank { fileName } else fileName
                val body = if (isMarkdown) content.lineSequence().dropWhile { !it.startsWith("# ") }.drop(1).joinToString("\n").trim() else content.trim()
                userNotes.add(NotePreview("Импортированные", title, body, "сегодня", daysAgo = 0))
                imported++
            }
        }
        dataMessage = if (imported > 0) "Импортировано заметок: $imported" else "Не удалось импортировать файлы"
    }
    var exportFormat by remember { mutableStateOf("md") }
    var sortNewestFirst by remember { mutableStateOf(true) }
    var showFilters by remember { mutableStateOf(false) }
    var selectedCollections by remember { mutableStateOf(emptySet<String>()) }
    var onlyWithImages by remember { mutableStateOf(false) }
    var selectedStartDate by remember { mutableStateOf<Long?>(null) }
    var selectedEndDate by remember { mutableStateOf<Long?>(null) }
    var draftCollections by remember { mutableStateOf(emptySet<String>()) }
    var draftOnlyWithImages by remember { mutableStateOf(false) }
    var draftStartDate by remember { mutableStateOf<Long?>(null) }
    var draftEndDate by remember { mutableStateOf<Long?>(null) }
    val allNotes = remember(userNotes.toList()) { userNotes.toList() }
    val collections = remember(allNotes, createdCollections.toList(), deletedCollectionNames.toList()) {
        (allNotes.flatMap { it.collectionNames } + createdCollections.map { it.name })
            .distinct().filterNot { it in deletedCollectionNames }
    }
    val finishExport: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            val separator = if (exportFormat == "md") "\n\n---\n\n" else "\n\n"
            val content = allNotes.joinToString(separator) { note ->
                if (exportFormat == "md") "# ${note.title}\n\n${note.excerpt}" else "${note.title}\n${note.excerpt}"
            }
            val result = runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) } }
            dataMessage = if (result.isSuccess) "Заметки экспортированы" else "Не удалось сохранить файл"
        }
    }
    val exportMarkdownLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/markdown")) { finishExport(it) }
    val exportTextLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { finishExport(it) }
    val notes = remember(allNotes, sortNewestFirst, selectedCollections, onlyWithImages, selectedStartDate, selectedEndDate) {
        val filtered = allNotes.filter {
            val matchesCollection = selectedCollections.isEmpty() || it.collectionNames.any { name -> name in selectedCollections }
            val matchesImageFilter = !onlyWithImages || it.hasImage
            val noteDate = utcTodayStartMillis() - it.daysAgo * MILLIS_PER_DAY
            val matchesDate = (selectedStartDate == null || noteDate >= selectedStartDate!!) &&
                (selectedEndDate == null || noteDate < selectedEndDate!! + MILLIS_PER_DAY)
            matchesCollection && matchesImageFilter && matchesDate
        }
        if (sortNewestFirst) filtered.sortedBy { it.daysAgo } else filtered.sortedByDescending { it.daysAgo }
    }
    val openedNote = allNotes.find { it.id == openedNoteId }
    val activeAiChat = aiChats.find { it.id == activeAiChatId }
    val aiFocusedNote = allNotes.find { it.id == aiFocusedNoteId }

    val visibleNotes = if (query.isBlank()) notes else rankedSearchNotes ?: notes.filter {
        it.title.contains(query, ignoreCase = true) || it.excerpt.contains(query, ignoreCase = true)
    }

    LaunchedEffect(query, allNotes, selectedCollections, onlyWithImages, selectedStartDate, selectedEndDate, aiSearchEnabled) {
        rankedSearchNotes = null
        if (query.isBlank()) {
            semanticSearchStatus = null
            return@LaunchedEffect
        }
        if (!aiSearchEnabled) {
            semanticSearchStatus = null
            rankedSearchNotes = notes.filter {
                it.title.contains(query, ignoreCase = true) || it.excerpt.contains(query, ignoreCase = true)
            }
            return@LaunchedEffect
        }
        delay(400)
        semanticSearchStatus = "Ищу в заметках с помощью AI…"
        runCatching {
            val eligibleNotes = notes
            val matchingIndexes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                NoteSearchRepository.findRelevant(query, eligibleNotes)
            }
            rankedSearchNotes = matchingIndexes.mapNotNull(eligibleNotes::getOrNull)
            semanticSearchStatus = null
        }.onFailure { error ->
            if (error is CancellationException) throw error
            semanticSearchStatus = "AI-поиск недоступен — показан поиск по словам"
            rankedSearchNotes = notes.filter {
                it.title.contains(query, ignoreCase = true) || it.excerpt.contains(query, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(userNotes.toList(), createdCollections.toList(), replacedPreviewTitles.toList(), deletedCollectionNames.toList(), aiChats.toList()) {
        val notesJson = JSONArray().apply { userNotes.forEach { put(it.toJson()) } }.toString()
        val collectionsJson = JSONArray().apply { createdCollections.forEach { put(it.toJson()) } }.toString()
        val chatsJson = JSONArray().apply { aiChats.forEach { put(it.toJson()) } }.toString()
        localPrefs.edit()
            .putString(PREF_USER_NOTES, notesJson)
            .putString(PREF_CREATED_COLLECTIONS, collectionsJson)
            .putStringSet(PREF_REPLACED_PREVIEWS, replacedPreviewTitles.toSet())
            .putStringSet(PREF_DELETED_COLLECTIONS, deletedCollectionNames.toSet())
            .putString(PREF_AI_CHATS, chatsJson)
            .apply()
    }

    BackHandler(
        enabled = showFilters || showNoteEditor || showCollectionEditor || openedNote != null ||
            openedCollection != null || (selectedTab == "AI" && showAiChat) ||
            (selectedTab == "Настройки" && settingsPage != null) || selectedTab != "Заметки"
    ) {
        when {
            showFilters -> showFilters = false
            showNoteEditor -> { showNoteEditor = false; creationDraftId = null }
            showCollectionEditor -> showCollectionEditor = false
            openedNote != null -> openedNoteId = null
            openedCollection != null -> openedCollection = null
            selectedTab == "AI" && showAiChat -> { showAiChat = false; activeAiChatId = null; aiFocusedNoteId = null }
            selectedTab == "Настройки" && settingsPage != null -> settingsPage = null
            selectedTab != "Заметки" -> selectedTab = "Заметки"
        }
    }

    val baseDensity = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * textScale
        )
    ) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
    ) {
        val horizontal = 20.dp
        Box(modifier = Modifier.fillMaxSize()) {
            BackgroundArt()
            if (openedCollection != null) {
                val collection = openedCollection!!
                CollectionViewScreen(
                    collection = collection,
                    notes = allNotes.filter { collection.name in it.collectionNames },
                    onBack = { openedCollection = null },
                    onOpenNote = { openedNoteId = it.id },
                    onEdit = { showCollectionEditor = true },
                    onDelete = {
                        val deletedName = collection.name
                        if (deletedName !in deletedCollectionNames) deletedCollectionNames.add(deletedName)
                        createdCollections.removeAll { it.name == deletedName }
                        allNotes.forEach { note ->
                            if (deletedName in note.collectionNames) {
                                val names = note.collectionNames - deletedName
                                val updated = note.copy(
                                    collection = if (note.collection == deletedName) names.firstOrNull() ?: "Личное" else note.collection,
                                    collectionNames = names
                                )
                                val existingIndex = userNotes.indexOfFirst { it.id == note.id }
                                if (existingIndex >= 0) userNotes[existingIndex] = updated
                                else {
                                    replacedPreviewTitles.add(note.title)
                                    userNotes.add(updated)
                                }
                            }
                        }
                        openedCollection = null
                    }
                )
            } else if (selectedTab == "Коллекции") {
                CollectionsScreen(
                    notes = allNotes,
                    extraCollections = createdCollections.toList(),
                    deletedNames = deletedCollectionNames.toSet(),
                    profileInitial = profileInitial,
                    onOpenCollection = { openedCollection = it },
                    onAvatarClick = openAccountSettings,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (selectedTab == "AI") {
                if (showAiChat) {
                    AiChatScreen(
                        chat = activeAiChat,
                        notes = allNotes,
                        focusedNote = aiFocusedNote,
                        onBack = { showAiChat = false; activeAiChatId = null; aiFocusedNoteId = null },
                        onNewChat = { activeAiChatId = null; aiFocusedNoteId = null; aiChatSession++ },
                        onSaveConversation = { messages ->
                            if (messages.isEmpty()) return@AiChatScreen
                            val firstQuestion = messages.firstOrNull { it.fromUser }?.text.orEmpty()
                            val firstAnswer = messages.firstOrNull { !it.fromUser }?.text.orEmpty()
                            val currentId = activeAiChatId
                            val existingIndex = if (currentId != null) aiChats.indexOfFirst { it.id == currentId } else -1
                            if (existingIndex >= 0) {
                                val existing = aiChats[existingIndex]
                                aiChats[existingIndex] = existing.copy(
                                    date = "Сегодня",
                                    daysAgo = 0,
                                    messages = messages.size,
                                    question = firstQuestion.ifBlank { existing.question },
                                    answer = firstAnswer.ifBlank { existing.answer },
                                    history = messages
                                )
                            } else {
                                val rawTitle = aiFocusedNote?.title?.let { "О заметке: $it" }
                                    ?: firstQuestion.lineSequence().firstOrNull().orEmpty().trim()
                                val title = rawTitle.take(44).ifBlank { "Новый чат" }
                                val created = AiChatPreview(
                                    title = title,
                                    date = "Сегодня",
                                    messages = messages.size,
                                    question = firstQuestion,
                                    answer = firstAnswer,
                                    daysAgo = 0,
                                    history = messages
                                )
                                aiChats.add(0, created)
                                activeAiChatId = created.id
                            }
                        },
                        onSaveAsNote = { suggestedTitle, content ->
                            val newNote = NotePreview(
                                collection = "Идеи",
                                title = suggestedTitle.ifBlank { "Заметка из AI-чата" },
                                excerpt = content.trim(),
                                date = "сегодня",
                                daysAgo = 0,
                                collectionNames = setOf("Идеи")
                            )
                            userNotes.add(0, newNote)
                        },
                        resetKey = aiChatSession,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AiHomeScreen(
                        chats = aiChats,
                        profileInitial = profileInitial,
                        onNewChat = { activeAiChatId = null; aiFocusedNoteId = null; aiChatSession++; showAiChat = true },
                        onOpenChat = { activeAiChatId = it.id; aiFocusedNoteId = null; aiChatSession++; showAiChat = true },
                        onRenameChat = { target, newTitle ->
                            val idx = aiChats.indexOfFirst { it.id == target.id }
                            if (idx >= 0) aiChats[idx] = aiChats[idx].copy(title = newTitle)
                        },
                        onDeleteChat = { target ->
                            aiChats.removeAll { it.id == target.id }
                        },
                        onAvatarClick = openAccountSettings,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else if (selectedTab == "Настройки") {
                SettingsScreen(
                    page = settingsPage,
                    onOpenPage = { settingsPage = it },
                    onBack = { settingsPage = null },
                    profileName = profileName,
                    onProfileNameChange = {
                        profileName = it
                        localPrefs.edit().putString(PREF_PROFILE_NAME, it).apply()
                    },
                    aiSearchEnabled = aiSearchEnabled,
                    onAiSearchChange = {
                        aiSearchEnabled = it
                        localPrefs.edit().putBoolean("ai_search_enabled", it).apply()
                    },
                    notesColumns = notesColumns,
                    onNotesColumnsChange = {
                        notesColumns = it
                        localPrefs.edit().putInt(PREF_NOTES_COLUMNS, it).apply()
                    },
                    themeChoice = themeChoice,
                    onThemeChange = {
                        themeChoice = it
                        localPrefs.edit().putString(PREF_THEME_CHOICE, it).apply()
                    },
                    textScale = textScale,
                    onTextScaleChange = {
                        textScale = it
                        localPrefs.edit().putFloat(PREF_TEXT_SCALE, it).apply()
                    },
                    accentChoice = accentChoice,
                    onAccentChange = {
                        accentChoice = it
                        localPrefs.edit().putString(PREF_ACCENT_CHOICE, it).apply()
                    },
                    dataMessage = dataMessage,
                    onImport = { importLauncher.launch(arrayOf("text/markdown", "text/plain", "text/x-markdown")) },
                    onExport = { format ->
                        exportFormat = format
                        if (format == "md") exportMarkdownLauncher.launch("noda-notes.md") else exportTextLauncher.launch("noda-notes.txt")
                    },
                    onClear = { showClearDataDialog = true },
                    modifier = Modifier.fillMaxSize()
                )
            } else Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Paper)
                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                        .padding(horizontal = horizontal)
                ) {
                    Spacer(Modifier.height(20.dp))
                    MainScreenHeader("ЗАМЕТКИ", profileInitial = profileInitial, onAvatarClick = openAccountSettings)
                    Spacer(Modifier.height(20.dp))
                    SearchField(
                        query = query,
                        hasActiveFilters = selectedCollections.isNotEmpty() || onlyWithImages ||
                            selectedStartDate != null || selectedEndDate != null,
                        onQueryChange = { query = it },
                        onOpenFilters = {
                            draftCollections = selectedCollections
                            draftOnlyWithImages = onlyWithImages
                            draftStartDate = selectedStartDate
                            draftEndDate = selectedEndDate
                            showFilters = true
                        }
                    )
                    semanticSearchStatus?.let { status ->
                        Text(status, modifier = Modifier.padding(top = 6.dp, start = 4.dp), color = MutedInk, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Все заметки",
                            color = Ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Box {
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(15.dp))
                                    .background(NodaThemeState.resolve(Color(0xFFFFF8F1)).copy(alpha = 0.9f))
                                    .border(1.dp, CardBorder, RoundedCornerShape(15.dp))
                                    .clickable { noteSortExpanded = true }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconMark(IconKind.Sort, NodaThemeState.resolve(Color(0xFF66564D)), Modifier.size(18.dp))
                                Text(if (sortNewestFirst) "  Сначала новые" else "  Сначала старые", color = MutedInk, fontSize = 13.sp)
                            }
                            DropdownMenu(
                                expanded = noteSortExpanded,
                                onDismissRequest = { noteSortExpanded = false },
                                containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5)),
                                tonalElevation = 2.dp
                            ) {
                                listOf(true to "Сначала новые", false to "Сначала старые").forEach { (newestFirst, label) ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                IconMark(IconKind.Sort, NodaThemeState.resolve(Color(0xFF806D61)), Modifier.size(18.dp))
                                                Text(label, color = Ink)
                                            }
                                        },
                                        onClick = { sortNewestFirst = newestFirst; noteSortExpanded = false }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                if (notesColumns > 1 && visibleNotes.isNotEmpty()) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(notesColumns),
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = horizontal, end = horizontal, bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        gridItems(visibleNotes) { note -> NoteCard(note, columns = notesColumns, onClick = { openedNoteId = note.id }) }
                    }
                } else LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(start = horizontal, end = horizontal, top = 0.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(visibleNotes) { note -> NoteCard(note, onClick = { openedNoteId = note.id }) }
                    if (visibleNotes.isEmpty()) item {
                        Column(
                            modifier = Modifier.fillParentMaxSize().padding(bottom = 80.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(Modifier.size(72.dp).clip(CircleShape).background(NodaThemeState.resolve(Color(0xFFEADFD4))), contentAlignment = Alignment.Center) {
                                IconMark(IconKind.EmptyNote, NodaThemeState.resolve(Color(0xFF9A887B)), Modifier.size(30.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Ничего не найдено", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(5.dp))
                            Text(if (query.isNotBlank()) "Попробуйте изменить запрос" else "Попробуйте изменить фильтры", color = MutedInk, fontSize = 14.sp)
                        }
                    }
                }
            }

            if (openedCollection == null && selectedTab != "Настройки" && !(selectedTab == "AI" && showAiChat)) Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 20.dp,
                        bottom = 60.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp
                    )
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SoftTerracotta)
                    .clickable {
                        if (selectedTab == "Заметки") showNoteEditor = true
                        else if (selectedTab == "Коллекции" && openedCollection == null) showCollectionEditor = true
                        else if (selectedTab == "AI") { activeAiChatId = null; aiFocusedNoteId = null; aiChatSession++; showAiChat = true }
                    }
            ) {
                Canvas(Modifier.fillMaxSize().padding(19.dp)) {
                    val stroke = 2.5.dp.toPx()
                    drawLine(Color.White, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), stroke, StrokeCap.Round)
                    drawLine(Color.White, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), stroke, StrokeCap.Round)
                }
            }

            if (!showCollectionEditor && openedCollection == null && !(selectedTab == "AI" && showAiChat) && !(selectedTab == "Настройки" && settingsPage != null)) {
                BottomBar(
                    selected = selectedTab,
                    onSelect = { selectedTab = it; if (it == "Настройки") settingsPage = null },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        if (showFilters) {
            FiltersScreen(
                collections = collections,
                selectedCollections = draftCollections,
                onlyWithImages = draftOnlyWithImages,
                selectedStartDate = draftStartDate,
                selectedEndDate = draftEndDate,
                onToggleCollection = { collection ->
                    draftCollections = if (collection in draftCollections) {
                        draftCollections - collection
                    } else {
                        draftCollections + collection
                    }
                },
                onOnlyWithImagesChange = { draftOnlyWithImages = it },
                onDateRangeChange = { start, end ->
                    draftStartDate = start
                    draftEndDate = end
                },
                onClear = {
                    draftCollections = emptySet()
                    draftOnlyWithImages = false
                    draftStartDate = null
                    draftEndDate = null
                },
                onApply = {
                    selectedCollections = draftCollections
                    onlyWithImages = draftOnlyWithImages
                    selectedStartDate = draftStartDate
                    selectedEndDate = draftEndDate
                    showFilters = false
                },
                onDismiss = { showFilters = false }
            )
        }
        if (showClearDataDialog) {
            AlertDialog(
                onDismissRequest = { showClearDataDialog = false },
                title = { Text("Очистить локальные данные?", color = Ink) },
                text = { Text("Будут удалены все заметки и созданные коллекции.", color = MutedInk) },
                confirmButton = {
                    TextButton(onClick = {
                        userNotes.clear()
                        createdCollections.clear()
                        deletedCollectionNames.clear()
                        aiChats.clear()
                        showClearDataDialog = false
                        dataMessage = "Локальные данные очищены"
                    }) { Text("Очистить", color = NodaThemeState.resolve(Color(0xFFB96859))) }
                },
                dismissButton = { TextButton(onClick = { showClearDataDialog = false }) { Text("Отмена", color = Ink) } },
                containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5))
            )
        }
        if (showNoteEditor) {
            NoteEditorScreen(
                collections = collections,
                availableNotes = allNotes.filterNot { it.id == creationDraftId },
                initialNote = null,
                onBack = { showNoteEditor = false; creationDraftId = null },
                onSave = { saved ->
                    val targetId = creationDraftId ?: saved.id
                    val normalized = saved.copy(id = targetId)
                    creationDraftId = targetId
                    val existingIndex = userNotes.indexOfFirst { it.id == targetId }
                    if (existingIndex >= 0) userNotes[existingIndex] = normalized
                    else userNotes.add(0, normalized)
                }
            )
        }
        if (showCollectionEditor) {
            CollectionEditorScreen(
                initialCollection = openedCollection,
                availableNotes = allNotes,
                initialNoteTitles = allNotes.filter { openedCollection?.name in it.collectionNames }.map { it.title }.toSet(),
                onBack = { showCollectionEditor = false },
                onSave = { name, description, color, patternSeed, selectedNoteTitles ->
                    if (name.isNotBlank()) {
                        deletedCollectionNames.remove(name)
                        allNotes.forEach { note ->
                            val baseNames = if (openedCollection != null && openedCollection!!.name != name) {
                                note.collectionNames - openedCollection!!.name
                            } else note.collectionNames
                            val names = if (note.title in selectedNoteTitles) baseNames + name else baseNames - name
                            if (names != note.collectionNames) {
                                val updated = note.copy(
                                    collection = if (note.collection !in names) names.firstOrNull() ?: "Личное" else note.collection,
                                    collectionNames = names
                                )
                                val existingIndex = userNotes.indexOfFirst { it.id == note.id }
                                if (existingIndex >= 0) userNotes[existingIndex] = updated
                                else {
                                    replacedPreviewTitles.add(note.title)
                                    userNotes.add(updated)
                                }
                            }
                        }
                        val saved = CreatedCollection(name, description, color, patternSeed)
                        createdCollections.removeAll { it.name == name }
                        createdCollections.add(saved)
                        if (openedCollection != null) openedCollection = saved
                        showCollectionEditor = false
                    }
                }
            )
        }
        openedNote?.let { note ->
            NoteViewScreen(
                note = note,
                relatedNotes = allNotes.filter { it.id != note.id && it.title in note.relatedTitles },
                collections = collections,
                availableNotes = allNotes.filterNot { it.id == note.id },
                onBack = { openedNoteId = null },
                onOpenNote = { openedNoteId = it.id },
                onDelete = { deleted ->
                    userNotes.removeAll { it.id == deleted.id }
                    openedNoteId = null
                },
                onDiscussWithAi = { target ->
                    openedNoteId = null
                    selectedTab = "AI"
                    activeAiChatId = null
                    aiFocusedNoteId = target.id
                    aiChatSession++
                    showAiChat = true
                },
                onSave = { saved ->
                    val existingIndex = userNotes.indexOfFirst { it.id == saved.id }
                    if (existingIndex >= 0) userNotes[existingIndex] = saved
                    else userNotes.add(0, saved)
                }
            )
        }
    }
    }
}

@Composable
private fun NoteEditorScreen(
    collections: List<String>,
    availableNotes: List<NotePreview>,
    initialNote: NotePreview?,
    onBack: () -> Unit,
    onSave: (NotePreview) -> Unit
) {
    var title by remember(initialNote) { mutableStateOf(initialNote?.title.orEmpty()) }
    var body by remember(initialNote) { mutableStateOf(initialNote?.excerpt.orEmpty()) }
    var selectedCollections by remember(initialNote) { mutableStateOf(initialNote?.collectionNames ?: emptySet()) }
    var selectedLinks by remember(initialNote) { mutableStateOf(initialNote?.relatedTitles ?: emptySet()) }
    var hasImage by remember(initialNote) { mutableStateOf(initialNote?.hasImage ?: false) }
    var imageUri by remember(initialNote) { mutableStateOf(initialNote?.imageUri) }
    var dialog by remember { mutableStateOf<String?>(null) }
    val now = remember { SimpleDateFormat("d MMMM yyyy · HH:mm", Locale.forLanguageTag("ru")).format(Date()) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            hasImage = true
            imageUri = uri.toString()
        }
    }
    val draftId = remember(initialNote?.id) { initialNote?.id ?: java.util.UUID.randomUUID().toString() }
    LaunchedEffect(title, body, selectedCollections, selectedLinks, hasImage, imageUri) {
        if (title.isNotBlank() || body.isNotBlank() || hasImage || initialNote != null) onSave(NotePreview(
            selectedCollections.firstOrNull() ?: "Личное",
            title.ifBlank { "Без названия" },
            body,
            initialNote?.date ?: "сегодня",
            hasImage,
            initialNote?.daysAgo ?: 0,
            selectedLinks,
            imageUri,
            selectedCollections.ifEmpty { setOf("Личное") },
            id = draftId
        ))
    }

    Box(modifier = Modifier.fillMaxSize().background(Paper)) {
        BackgroundArt()
        Column(modifier = Modifier.fillMaxSize().imePadding()) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .height(64.dp).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onBack)
                        .padding(end = 16.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconMark(IconKind.ChevronBack, SoftTerracotta, Modifier.size(19.dp))
                    Text("  Заметки", color = SoftTerracotta, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "СОХРАНИТЬ",
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onBack).padding(horizontal = 8.dp, vertical = 10.dp),
                    color = AccentStrong,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp).padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().heightIn(min = 360.dp).padding(top = 12.dp)) {
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            color = Ink, fontFamily = FontFamily.Serif, fontSize = 28.sp, lineHeight = 33.sp
                        ),
                        decorationBox = { field ->
                            Box {
                                if (title.isEmpty()) Text("Название заметки...", color = NodaThemeState.resolve(Color(0xFF806C60)), fontSize = 28.sp, lineHeight = 33.sp, fontFamily = FontFamily.Serif)
                                field()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(now, color = NodaThemeState.resolve(Color(0xFF75645A)), fontSize = 11.sp)
                        if (body.isNotEmpty()) {
                            Text("   ${body.length} ${pluralRu(body.length, "символ", "символа", "символов")}", color = NodaThemeState.resolve(Color(0xFF75645A)), fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Box(modifier = Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(min = 220.dp)) {
                        BasicTextField(
                            value = body,
                            onValueChange = { body = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif),
                            decorationBox = { field ->
                                Box {
                                    if (body.isEmpty()) Text("Текст заметки...", color = NodaThemeState.resolve(Color(0xFF806C60)), fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif)
                                    field()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        EditorPhotoButton { photoPicker.launch(arrayOf("image/*")) }
                    }
                    if (hasImage) {
                        Spacer(Modifier.height(14.dp))
                        NoteImagePreview(
                            imageUri = imageUri,
                            editable = true,
                            onRemove = {
                                hasImage = false
                                imageUri = null
                            }
                        )
                    }
                }

                Spacer(Modifier.height(13.dp))
                EditorSectionHeader("Коллекции", if (selectedCollections.isEmpty()) "+ Добавить" else "${selectedCollections.size} выбрано") {
                    dialog = "collections"
                }
                if (selectedCollections.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    EditorChips(selectedCollections.toList()) { value -> selectedCollections -= value }
                } else {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Пока нет выбранных коллекций",
                        modifier = Modifier.fillMaxWidth(),
                        color = NodaThemeState.resolve(Color(0xFFA48F80)),
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                Spacer(Modifier.height(20.dp))
                EditorSectionHeader("Связи с заметками", if (selectedLinks.isEmpty()) "+ Добавить" else "${selectedLinks.size} выбрано") {
                    dialog = "links"
                }
                Spacer(Modifier.height(8.dp))
                if (selectedLinks.isEmpty()) {
                    Text("Пока нет связанных заметок", modifier = Modifier.fillMaxWidth(), color = NodaThemeState.resolve(Color(0xFFA48F80)), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                } else {
                    availableNotes.filter { it.title in selectedLinks }.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { related ->
                                RelatedNoteCard(
                                    note = related,
                                    onClick = { selectedLinks -= related.title },
                                    canRemove = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
        }
        if (dialog != null) {
            when (dialog) {
                "collections" -> ChoiceDialog("Коллекции", collections, selectedCollections, { selectedCollections = it }, { dialog = null })
                "links" -> {
                    val choices = availableNotes.map { it.title }.filter { it.isNotBlank() }
                    ChoiceDialog("Связанные заметки", choices, selectedLinks, { selectedLinks = it }, { dialog = null })
                }
                else -> AlertDialog(
                    onDismissRequest = { dialog = null },
                    title = { Text(dialog ?: "") },
                    text = { Text("Эта функция появится позже.") },
                    confirmButton = { TextButton(onClick = { dialog = null }) { Text("Понятно", color = Ink) } },
                    containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5))
                )
            }
        }
    }
}

@Composable
private fun EditorPhotoButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
            .background(NodaThemeState.resolve(Color(0xFFF8EFE6))).border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        IconMark(IconKind.Photo, NodaThemeState.resolve(Color(0xFF806C60)), Modifier.size(20.dp))
    }
}

@Composable
private fun EditorSectionHeader(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), color = Ink, fontFamily = FontFamily.Serif, fontSize = 19.sp)
        Text(
            action,
            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 7.dp),
            color = AccentStrong, fontSize = 14.sp, fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EditorChips(values: List<String>, onRemove: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        values.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                pair.forEach { value ->
                    Text(
                        "$value  ×",
                        modifier = Modifier.weight(1f, fill = false)
                            .clip(CircleShape).background(NodaThemeState.resolve(Color(0xFFFFFAF5)))
                            .border(1.dp, CardBorder, CircleShape)
                            .clickable { onRemove(value) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        color = MutedInk,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowChipRow(
    gap: androidx.compose.ui.unit.Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        measurePolicy = { measurables, constraints ->
            val gapPx = gap.roundToPx()
            val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
            val positions = mutableListOf<Pair<Int, Int>>()
            var x = 0
            var y = 0
            var rowHeight = 0
            placeables.forEach { placeable ->
                if (x > 0 && x + placeable.width > constraints.maxWidth) {
                    x = 0
                    y += rowHeight + gapPx
                    rowHeight = 0
                }
                positions += x to y
                x += placeable.width + gapPx
                rowHeight = maxOf(rowHeight, placeable.height)
            }
            val height = if (placeables.isEmpty()) 0 else y + rowHeight
            layout(constraints.maxWidth, height) {
                placeables.forEachIndexed { index, placeable ->
                    placeable.placeRelative(positions[index].first, positions[index].second)
                }
            }
        }
    )
}

@Composable
private fun NoteCollectionChips(values: List<String>, onRemove: (String) -> Unit) {
    FlowChipRow(gap = 7.dp) {
        values.forEach { value ->
            Text(
                "$value  ×",
                modifier = Modifier
                    .clip(CircleShape)
                    .background(NodaThemeState.resolve(Color(0xFFFFFAF5)))
                    .border(1.dp, CardBorder, CircleShape)
                    .clickable { onRemove(value) }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                color = MutedInk,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChoiceDialog(title: String, choices: List<String>, selected: Set<String>, onChange: (Set<String>) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Ink) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                choices.forEach { choice ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                        onChange(if (choice in selected) selected - choice else selected + choice)
                    }.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(choice, modifier = Modifier.weight(1f), color = Ink, fontSize = 14.sp)
                        SelectionMark(choice in selected)
                    }
                }
                if (choices.isEmpty()) Text("Пока ничего нет", color = MutedInk)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово", color = Ink) } },
        containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5))
    )
}

@Composable
private fun SearchField(
    query: String,
    hasActiveFilters: Boolean,
    onQueryChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    hint: String = "Найти заметку, идею или ссылку"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(NodaThemeState.resolve(Color(0xFFFFFBF7)))
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconMark(kind = IconKind.Search, tint = NodaThemeState.resolve(Color(0xFF716258)), modifier = Modifier.size(22.dp))
        Box(modifier = Modifier.weight(1f).padding(horizontal = 13.dp)) {
            if (query.isEmpty()) {
                Text(hint, color = NodaThemeState.resolve(Color(0xFF817F7D)), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 16.sp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenFilters),
            contentAlignment = Alignment.Center
        ) {
            IconMark(kind = IconKind.Filter, tint = NodaThemeState.resolve(Color(0xFF66564D)), modifier = Modifier.size(22.dp))
            if (hasActiveFilters) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 5.dp, end = 5.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Accent)
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FiltersScreen(
    collections: List<String>,
    selectedCollections: Set<String>,
    onlyWithImages: Boolean,
    selectedStartDate: Long?,
    selectedEndDate: Long?,
    onToggleCollection: (String) -> Unit,
    onOnlyWithImagesChange: (Boolean) -> Unit,
    onDateRangeChange: (Long?, Long?) -> Unit,
    onClear: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize().background(Paper)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    IconMark(IconKind.Back, Ink, Modifier.size(22.dp))
                }
                Text(
                    "Фильтры",
                    modifier = Modifier.weight(1f),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = Ink
                )
                Text(
                    text = "Сбросить",
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onClear)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    color = NodaThemeState.resolve(Color(0xFF76685F)),
                    fontSize = 14.sp
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 110.dp)
            ) {
                Text("Дата изменения", fontSize = 14.sp, color = MutedInk, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NodaThemeState.resolve(Color(0xFFFFFBF7)))
                        .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconMark(IconKind.Calendar, MutedInk, Modifier.size(21.dp))
                    Text(
                        text = formatDateRange(selectedStartDate, selectedEndDate),
                        modifier = Modifier.weight(1f).padding(start = 12.dp),
                        color = Ink,
                        fontSize = 16.sp
                    )
                    Text("Изменить", color = MutedInk, fontSize = 13.sp)
                }
                Spacer(Modifier.height(28.dp))
                Text("Коллекции", fontSize = 14.sp, color = MutedInk, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                collections.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { collection ->
                            val selected = collection in selectedCollections
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) NodaThemeState.resolve(Color(0xFFEDE6DE)) else NodaThemeState.resolve(Color(0xFFFFFBF7)))
                                    .border(
                                        1.dp,
                                        if (selected) NodaThemeState.resolve(Color(0xFFB7A698)) else CardBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onToggleCollection(collection) }
                                    .padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    collection,
                                    modifier = Modifier.weight(1f),
                                    color = Ink,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                SelectionMark(selected)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(9.dp))
                }
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NodaThemeState.resolve(Color(0xFFFFFBF7)))
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                        .clickable { onOnlyWithImagesChange(!onlyWithImages) }
                        .padding(horizontal = 15.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("С изображениями", modifier = Modifier.weight(1f), color = Ink, fontSize = 15.sp)
                    SelectionMark(onlyWithImages)
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Paper)
                .padding(horizontal = 20.dp)
                .padding(
                    top = 12.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp
                )
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(NodaThemeState.resolve(Color(0xFF373331)))
                .clickable(onClick = onApply),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Показать заметки",
                color = if (NodaThemeState.darkMode) Color(0xFF231F1D) else Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (showDatePicker) {
            val russianConfiguration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("ru"))
            }
            val russianContext = LocalContext.current.createConfigurationContext(russianConfiguration)
            val datePickerColors = DatePickerDefaults.colors(
                containerColor = NodaThemeState.resolve(Color(0xFFFFFBF7)),
                titleContentColor = Ink,
                headlineContentColor = Ink,
                weekdayContentColor = MutedInk,
                subheadContentColor = MutedInk,
                navigationContentColor = Ink,
                dayContentColor = Ink,
                selectedDayContainerColor = NodaThemeState.resolve(Color(0xFF373331)),
                selectedDayContentColor = if (NodaThemeState.darkMode) Color(0xFF231F1D) else Color.White,
                dayInSelectionRangeContainerColor = NodaThemeState.resolve(Color(0xFFE8E1D9)),
                dayInSelectionRangeContentColor = Ink,
                todayDateBorderColor = NodaThemeState.resolve(Color(0xFF8A7568)),
                todayContentColor = Ink
            )
            CompositionLocalProvider(
                LocalConfiguration provides russianConfiguration,
                LocalContext provides russianContext
            ) {
                val pickerState = rememberDateRangePickerState(
                    initialSelectedStartDateMillis = selectedStartDate,
                    initialSelectedEndDateMillis = selectedEndDate
                )
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onDateRangeChange(
                                    pickerState.selectedStartDateMillis,
                                    pickerState.selectedEndDateMillis
                                )
                                showDatePicker = false
                            }
                        ) { Text("Готово", color = Ink) }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showDatePicker = false }
                        ) { Text("Отмена", color = MutedInk) }
                    },
                    colors = datePickerColors
                ) {
                    DateRangePicker(
                        state = pickerState,
                        title = { Text("Выбрать период", modifier = Modifier.padding(start = 24.dp)) },
                        headline = {
                            Text(
                                if (pickerState.selectedStartDateMillis == null && pickerState.selectedEndDateMillis == null) {
                                    "Начало — конец"
                                } else {
                                    formatDateRange(pickerState.selectedStartDateMillis, pickerState.selectedEndDateMillis)
                                },
                                modifier = Modifier.padding(start = 24.dp)
                            )
                        },
                        showModeToggle = false,
                        modifier = Modifier.heightIn(max = 560.dp),
                        colors = datePickerColors
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectionMark(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) NodaThemeState.resolve(Color(0xFF5D554F)) else Color.Transparent)
            .border(
                1.dp,
                if (selected) NodaThemeState.resolve(Color(0xFF5D554F)) else NodaThemeState.resolve(Color(0xFFB9ACA2)),
                RoundedCornerShape(6.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) Text(
            "✓",
            color = if (NodaThemeState.darkMode) Color(0xFF231F1D) else Color.White,
            fontSize = 13.sp,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun NoteCard(note: NotePreview, columns: Int = 1, onClick: () -> Unit) {
    val shape = RoundedCornerShape(when (columns) { 3 -> 20.dp; 2 -> 24.dp; else -> 29.dp })
    val cardPadding = when (columns) { 2 -> 14.dp; 3 -> 11.dp; else -> 20.dp }
    val titleSize = when (columns) { 2 -> 18.sp; 3 -> 14.sp; else -> 24.sp }
    val titleLine = when (columns) { 2 -> 22.sp; 3 -> 18.sp; else -> 29.sp }
    val metadataSize = if (columns == 3) 10.sp else if (columns == 2) 11.sp else 13.sp
    val gridHeight = when (columns) { 2 -> 186.dp; 3 -> 148.dp; else -> null }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (gridHeight != null) Modifier.height(gridHeight) else Modifier)
            .shadow(
                elevation = 2.dp,
                shape = shape,
                clip = false
            )
            .clip(shape)
            .background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.96f))
            .border(1.dp, CardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = cardPadding, vertical = cardPadding)
    ) {
        Text(
            text = note.collection,
            color = NodaThemeState.resolve(Color(0xFF92786A)),
            fontSize = metadataSize,
            fontFamily = FontFamily.Serif,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(if (columns == 3) 5.dp else 8.dp))
        Text(
            text = note.title,
            color = Ink,
            fontSize = titleSize,
            lineHeight = titleLine,
            fontFamily = FontFamily.Serif,
            maxLines = if (columns == 3) 3 else if (columns == 2) 2 else 3,
            overflow = TextOverflow.Ellipsis
        )
        if (columns != 3) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = note.excerpt,
                color = MutedInk,
                fontSize = if (columns == 2) 12.sp else 15.sp,
                lineHeight = if (columns == 2) 16.sp else 21.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (gridHeight != null) {
            Spacer(Modifier.weight(1f))
        } else {
            Spacer(Modifier.height(10.dp))
        }
        Text(
            text = note.date,
            modifier = Modifier.align(Alignment.End),
            color = NodaThemeState.resolve(Color(0xFFA38A7B)),
            fontSize = if (columns == 3) 9.sp else if (columns == 2) 10.sp else 12.sp,
            fontFamily = FontFamily.Serif,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun NoteImagePreview(
    imageUri: String?,
    editable: Boolean = false,
    onRemove: () -> Unit = {}
) {
    val context = LocalContext.current
    val bitmap = remember(imageUri) {
        imageUri?.let { uri ->
            runCatching { context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
    }
    Box(
        modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp))
            .background(NodaThemeState.resolve(Color(0xFFE7D7C6))),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        } else {
            IconMark(IconKind.Photo, NodaThemeState.resolve(Color(0xFF9C8474)), Modifier.size(42.dp))
        }
        if (editable) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xB31B1816))
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Text("×", color = Color.White, fontSize = 18.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun NoteViewScreen(
    note: NotePreview,
    relatedNotes: List<NotePreview>,
    collections: List<String>,
    availableNotes: List<NotePreview>,
    onBack: () -> Unit,
    onOpenNote: (NotePreview) -> Unit,
    onDelete: (NotePreview) -> Unit,
    onDiscussWithAi: (NotePreview) -> Unit = {},
    onSave: (NotePreview) -> Unit
) {
    var isEditing by remember(note.id) { mutableStateOf(false) }
    var title by remember(note.id) { mutableStateOf(note.title) }
    var body by remember(note.id) { mutableStateOf(note.excerpt) }
    var selectedCollections by remember(note.id) { mutableStateOf(note.collectionNames) }
    var selectedLinks by remember(note.id) { mutableStateOf(note.relatedTitles) }
    var hasImage by remember(note.id) { mutableStateOf(note.hasImage) }
    var imageUri by remember(note.id) { mutableStateOf(note.imageUri) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var showActions by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            hasImage = true
            imageUri = uri.toString()
        }
    }
    LaunchedEffect(isEditing, title, body, selectedCollections, selectedLinks, hasImage, imageUri) {
        if (isEditing) {
            onSave(
                NotePreview(
                    collection = selectedCollections.firstOrNull() ?: "Личное",
                    title = title.ifBlank { "Без названия" },
                    excerpt = body,
                    date = note.date,
                    hasImage = hasImage,
                    daysAgo = note.daysAgo,
                    relatedTitles = selectedLinks,
                    imageUri = imageUri,
                    collectionNames = selectedCollections.ifEmpty { setOf("Личное") },
                    id = note.id
                )
            )
        }
    }
    val date = remember(note.daysAgo) {
        val daysAgo = note.daysAgo
        when (daysAgo) {
            0 -> "Сегодня"
            1 -> "Вчера"
            else -> "$daysAgo ${pluralRu(daysAgo, "день", "дня", "дней")} назад"
        }
    }
    BackHandler(enabled = showActions) { showActions = false }
    Box(modifier = Modifier.fillMaxSize().background(Paper)) {
        BackgroundArt()
        Column(modifier = Modifier.fillMaxSize().imePadding()) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .height(64.dp).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onBack)
                        .padding(end = 12.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconMark(IconKind.ChevronBack, SoftTerracotta, Modifier.size(19.dp))
                    Text("  Заметки", color = SoftTerracotta, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                listOf(if (isEditing) Icons.AutoMirrored.Filled.MenuBook else Icons.Filled.Edit, Icons.Filled.MoreHoriz).forEachIndexed { index, icon ->
                    Box(
                        modifier = Modifier.padding(start = 8.dp).size(42.dp).clip(CircleShape)
                            .background(NodaThemeState.resolve(Color(0xFFFFFBF7))).border(1.dp, CardBorder, CircleShape)
                            .clickable {
                                when (index) {
                                    0 -> {
                                        if (isEditing) {
                                            onSave(
                                                NotePreview(
                                                    collection = selectedCollections.firstOrNull() ?: "Личное",
                                                    title = title.ifBlank { "Без названия" },
                                                    excerpt = body,
                                                    date = note.date,
                                                    hasImage = hasImage,
                                                    daysAgo = note.daysAgo,
                                                    relatedTitles = selectedLinks,
                                                    imageUri = imageUri,
                                                    collectionNames = selectedCollections.ifEmpty { setOf("Личное") },
                                                    id = note.id
                                                )
                                            )
                                        }
                                        isEditing = !isEditing
                                    }
                                    1 -> showActions = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, contentDescription = null, tint = MutedInk, modifier = Modifier.size(21.dp)) }
                }
            }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 24.dp)
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = { if (isEditing) title = it },
                    readOnly = !isEditing,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(color = Ink, fontSize = 28.sp, lineHeight = 33.sp, fontFamily = FontFamily.Serif),
                    decorationBox = { inner -> Box { if (isEditing && title.isEmpty()) Text("Название заметки...", color = NodaThemeState.resolve(Color(0xFF806C60)), fontSize = 28.sp, lineHeight = 33.sp, fontFamily = FontFamily.Serif); inner() } },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(date, color = MutedInk, fontSize = 14.sp)
                    if (isEditing && body.isNotEmpty()) Text("   ${body.length} ${pluralRu(body.length, "символ", "символа", "символов")}", color = NodaThemeState.resolve(Color(0xFF75645A)), fontSize = 11.sp)
                }
                Spacer(Modifier.height(24.dp))
                BasicTextField(
                    value = body,
                    onValueChange = { if (isEditing) body = it },
                    readOnly = !isEditing,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif),
                    decorationBox = { inner -> Box { if (body.isEmpty()) Text(if (isEditing) "Текст заметки..." else "В этой заметке пока нет текста.", color = if (isEditing) NodaThemeState.resolve(Color(0xFF806C60)) else Ink, fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif); inner() } },
                    modifier = Modifier.fillMaxWidth()
                )
                if (isEditing) {
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { EditorPhotoButton { photoPicker.launch(arrayOf("image/*")) } }
                }
                if (hasImage) {
                    Spacer(Modifier.height(24.dp))
                    NoteImagePreview(
                        imageUri = imageUri,
                        editable = isEditing,
                        onRemove = {
                            hasImage = false
                            imageUri = null
                        }
                    )
                }
                Spacer(Modifier.height(30.dp))
                if (isEditing) EditorSectionHeader("В коллекциях", "+ Добавить") { dialog = "collections" }
                else Text("В коллекциях", color = Ink, fontSize = 24.sp, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(10.dp))
                if (isEditing) {
                    if (selectedCollections.isNotEmpty()) NoteCollectionChips(selectedCollections.toList()) { selectedCollections -= it }
                    else Text("Пока нет выбранных коллекций", modifier = Modifier.fillMaxWidth(), color = NodaThemeState.resolve(Color(0xFFA48F80)), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                } else FlowChipRow(gap = 8.dp) {
                    selectedCollections.forEach { CollectionPill(it) }
                }
                if (isEditing || selectedLinks.isNotEmpty() || relatedNotes.isNotEmpty()) {
                    Spacer(Modifier.height(30.dp))
                    if (isEditing) EditorSectionHeader("Связанные заметки", "+ Добавить") { dialog = "links" }
                    else Text("Связанные заметки", color = Ink, fontSize = 24.sp, fontFamily = FontFamily.Serif)
                    Spacer(Modifier.height(10.dp))
                    // Resolve links from both current notes and the original rendered list.
                    // The original list keeps existing links visible while the saved note
                    // and the available-notes list are being recomposed after an edit.
                    val shownRelated = if (selectedLinks.isEmpty()) {
                        relatedNotes
                    } else {
                        (availableNotes + relatedNotes)
                            .distinctBy { it.title }
                            .filter { it.title in selectedLinks }
                    }
                    if (shownRelated.isNotEmpty()) shownRelated.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { related ->
                                RelatedNoteCard(
                                    related,
                                    { if (!isEditing) onOpenNote(related) },
                                    canRemove = isEditing,
                                    onRemove = { selectedLinks -= related.title },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                    } else if (isEditing) Text("Пока нет связанных заметок", modifier = Modifier.fillMaxWidth(), color = NodaThemeState.resolve(Color(0xFFA48F80)), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
        if (dialog != null) {
            val isCollectionDialog = dialog == "collections"
            val choices = if (isCollectionDialog) collections else availableNotes.map { it.title }
            val selected = if (isCollectionDialog) selectedCollections else selectedLinks
            ChoiceDialog(if (isCollectionDialog) "Коллекции" else "Связанные заметки", choices, selected,
                { values -> if (isCollectionDialog) selectedCollections = values else selectedLinks = values }, { dialog = null })
        }
        if (showActions) {
            val context = LocalContext.current
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().background(NodaThemeState.resolve(Color(0x990F0D0C))).clickable { showActions = false })
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(NodaThemeState.resolve(Color(0xFFFBF3EA)))
                        .padding(horizontal = 24.dp)
                        .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp)
                ) {
                    Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp, bottom = 22.dp).size(width = 42.dp, height = 5.dp).clip(CircleShape).background(NodaThemeState.resolve(Color(0xFFD4C3B4))))
                    Text("Действия с заметкой", color = Ink, fontSize = 30.sp, fontFamily = FontFamily.Serif, modifier = Modifier.padding(bottom = 22.dp))
                    NoteActionRow(Icons.AutoMirrored.Filled.Chat, "Обсудить с AI") {
                        showActions = false
                        onDiscussWithAi(note)
                    }
                    NoteActionDivider()
                    NoteActionRow(Icons.Filled.IosShare, "Поделиться") {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${title}\n\n${body}")
                        }
                        context.startActivity(Intent.createChooser(send, "Поделиться заметкой"))
                        showActions = false
                    }
                    NoteActionDivider()
                    NoteActionRow(Icons.Filled.ContentCopy, "Скопировать") {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard.setPrimaryClip(ClipData.newPlainText(title, "$title\n\n$body"))
                        Toast.makeText(context, "Заметка скопирована", Toast.LENGTH_SHORT).show()
                        showActions = false
                    }
                    NoteActionDivider()
                    NoteActionRow(Icons.Filled.DeleteOutline, "Удалить заметку", destructive = true) { onDelete(note) }
                    NoteActionDivider()
                    Box(Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(12.dp)).clickable { showActions = false }, contentAlignment = Alignment.Center) {
                        Text("Закрыть", color = NodaThemeState.resolve(Color(0xFFB96859)), fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteActionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, destructive: Boolean = false, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = if (destructive) NodaThemeState.resolve(Color(0xFFC36D61)) else NodaThemeState.resolve(Color(0xFF9C897A)), modifier = Modifier.size(24.dp))
        Text(label, color = if (destructive) NodaThemeState.resolve(Color(0xFFC36D61)) else NodaThemeState.resolve(Color(0xFF5C514B)), fontSize = 18.sp, modifier = Modifier.padding(start = 22.dp))
    }
}

@Composable
private fun NoteActionDivider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(NodaThemeState.resolve(Color(0xFFE6D9CD))))
}

@Composable
private fun RelatedNoteCard(
    note: NotePreview,
    onClick: () -> Unit,
    canRemove: Boolean = false,
    onRemove: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.height(118.dp)
            .clip(RoundedCornerShape(16.dp)).background(NodaThemeState.resolve(Color(0xFFFFFAF5)))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                note.title,
                color = Ink,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (canRemove) {
                Box(
                    modifier = Modifier.padding(start = 4.dp).size(28.dp).clip(CircleShape).clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) { Text("×", color = MutedInk, fontSize = 19.sp, lineHeight = 20.sp) }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(note.collection, color = MutedInk, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CollectionPill(label: String) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(24.dp)).background(NodaThemeState.resolve(Color(0xFFFFF8F1)))
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp)).padding(horizontal = 14.dp, vertical = 8.dp)
    ) { Text(label, color = MutedInk, fontSize = 14.sp, fontFamily = FontFamily.Serif) }
}

private val collectionPalette = listOf(
    Color(0xFFEBD6C8), Color(0xFFE9E6D0), Color(0xFFD4E3DF),
    Color(0xFFE2DAE8), Color(0xFFD8E5D9), Color(0xFFE8D9C9), Color(0xFFD7E1EC)
)

private fun resolveCollectionColor(color: Color): Color {
    if (!NodaThemeState.darkMode) return color
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    val darkValue = (hsv[2] * 0.34f).coerceIn(0.20f, 0.34f)
    val darkSaturation = (hsv[1] * 1.25f).coerceIn(0.10f, 0.45f)
    return Color.hsv(hsv[0], darkSaturation, darkValue, color.alpha)
}

private data class CreatedCollection(
    val name: String,
    val description: String,
    val color: Color,
    val patternSeed: Int
)

@Composable
private fun CollectionEditorScreen(
    initialCollection: CreatedCollection? = null,
    availableNotes: List<NotePreview>,
    initialNoteTitles: Set<String>,
    onBack: () -> Unit,
    onSave: (String, String, Color, Int, Set<String>) -> Unit
) {
    var title by remember(initialCollection) { mutableStateOf(initialCollection?.name.orEmpty()) }
    var description by remember(initialCollection) { mutableStateOf(initialCollection?.description.orEmpty()) }
    var selectedColor by remember(initialCollection) { mutableStateOf(initialCollection?.color ?: collectionPalette[0]) }
    var patternSeed by remember(initialCollection) { mutableStateOf(initialCollection?.patternSeed ?: Random.nextInt()) }
    var selectedNoteTitles by remember(initialCollection) { mutableStateOf(initialNoteTitles) }
    var showNotePicker by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    val date = remember { SimpleDateFormat("d MMMM yyyy · HH:mm", Locale.forLanguageTag("ru")).format(Date()) }

    Box(Modifier.fillMaxSize().background(Paper)) {
        BackgroundArt()
        Column(Modifier.fillMaxSize().imePadding()) {
            Row(
                Modifier.fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .height(60.dp).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(Modifier.clickable(onClick = onBack).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconMark(IconKind.ChevronBack, SoftTerracotta, Modifier.size(19.dp))
                    Text("  Коллекции", color = SoftTerracotta, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("СОХРАНИТЬ", Modifier.clickable { onSave(title.trim(), description.trim(), selectedColor, patternSeed, selectedNoteTitles) }.padding(8.dp), color = AccentStrong, fontSize = 11.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Medium)
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    BasicTextField(
                        value = title, onValueChange = { title = it },
                        textStyle = MaterialTheme.typography.headlineSmall.copy(color = Ink, fontFamily = FontFamily.Serif, fontSize = 26.sp, lineHeight = 32.sp),
                        decorationBox = { field -> Box { if (title.isEmpty()) Text("Название коллекции...", color = NodaThemeState.resolve(Color(0xFF9B8879)), fontSize = 26.sp, lineHeight = 32.sp, fontFamily = FontFamily.Serif); field() } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    val totalChars = title.length + description.length
                    Text("$date · $totalChars ${pluralRu(totalChars, "символ", "символа", "символов")}", color = NodaThemeState.resolve(Color(0xFF8C796D)), fontSize = 11.sp)
                    Spacer(Modifier.height(16.dp))
                    BasicTextField(
                        value = description, onValueChange = { description = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 16.sp, lineHeight = 24.sp, fontFamily = FontFamily.Serif),
                        decorationBox = { field -> Box { if (description.isEmpty()) Text("Добавьте описание коллекции...", color = NodaThemeState.resolve(Color(0xFF9B8879)), fontSize = 16.sp, lineHeight = 24.sp, fontFamily = FontFamily.Serif); field() } },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 70.dp)
                    )
                }
                Spacer(Modifier.height(24.dp))
                Text("Цвет", color = Ink, fontFamily = FontFamily.Serif, fontSize = 22.sp)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    collectionPalette.forEach { color ->
                        val displayColor = resolveCollectionColor(color)
                        Box(Modifier.size(39.dp).clip(CircleShape).background(displayColor)
                            .border(if (color == selectedColor) 2.dp else 1.dp, if (color == selectedColor) AccentStrong else CardBorder, CircleShape)
                            .clickable { selectedColor = color }, contentAlignment = Alignment.Center) {
                            if (color == selectedColor) Canvas(Modifier.size(13.dp)) {
                                drawLine(Ink, Offset(size.width * .15f, size.height * .52f), Offset(size.width * .42f, size.height * .78f), 1.7.dp.toPx(), StrokeCap.Round)
                                drawLine(Ink, Offset(size.width * .4f, size.height * .78f), Offset(size.width * .88f, size.height * .22f), 1.7.dp.toPx(), StrokeCap.Round)
                            }
                        }
                    }
                    Box(Modifier.size(39.dp).clip(CircleShape).background(NodaThemeState.resolve(Color(0xFFFFF8F1)))
                        .border(1.dp, CardBorder, CircleShape).clickable { showColorPicker = true }, contentAlignment = Alignment.Center) {
                        Text("+", color = NodaThemeState.resolve(Color(0xFF806D61)), fontSize = 25.sp, fontWeight = FontWeight.Light)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("ПРЕДПРОСМОТР", color = NodaThemeState.resolve(Color(0xFF9B8275)), fontSize = 10.sp, letterSpacing = 1.1.sp)
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier.clip(RoundedCornerShape(18.dp)).clickable { patternSeed = Random.nextInt() }
                            .background(NodaThemeState.resolve(Color(0xFFFFF8F1)).copy(alpha = .8f))
                            .border(1.dp, CardBorder, RoundedCornerShape(18.dp)).padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = AccentStrong, modifier = Modifier.size(14.dp))
                        Text("  Другой узор", color = AccentStrong, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(9.dp))
                CollectionCard(
                    title.ifBlank { "Название коллекции" },
                    selectedNoteTitles.size,
                    selectedColor,
                    patternSeed,
                    Modifier.fillMaxWidth().height(190.dp)
                )
                if (description.isNotBlank()) {
                    Spacer(Modifier.height(7.dp))
                    Text(description, color = MutedInk, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(20.dp))
                EditorSectionHeader("Заметки", "+ Добавить") { showNotePicker = true }
                val selectedNotes = availableNotes.filter { it.title in selectedNoteTitles }
                if (selectedNotes.isEmpty()) {
                    Text("Пока нет заметок в коллекции", color = NodaThemeState.resolve(Color(0xFFA48F80)), fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                } else {
                    Spacer(Modifier.height(10.dp))
                    selectedNotes.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { note ->
                                RelatedNoteCard(
                                    note = note,
                                    onClick = { selectedNoteTitles = selectedNoteTitles - note.title },
                                    canRemove = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
    if (showColorPicker) {
        HsvColorPickerDialog(selectedColor, onDismiss = { showColorPicker = false }, onSelect = {
            selectedColor = it
            showColorPicker = false
        })
    }
    if (showNotePicker) {
        ChoiceDialog("Заметки", availableNotes.map { it.title }, selectedNoteTitles,
            { selectedNoteTitles = it }, { showNotePicker = false })
    }
}

@Composable
private fun HsvColorPickerDialog(initial: Color, onDismiss: () -> Unit, onSelect: (Color) -> Unit) {
    val hsv = remember(initial) { FloatArray(3).also { android.graphics.Color.colorToHSV(initial.toArgb(), it) } }
    var hue by remember(initial) { mutableStateOf(hsv[0]) }
    var saturation by remember(initial) { mutableStateOf(hsv[1]) }
    var brightness by remember(initial) { mutableStateOf(hsv[2]) }
    val preview = Color.hsv(hue, saturation, brightness)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите цвет", fontFamily = FontFamily.Serif, color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(preview))
                Text("Оттенок", color = MutedInk, fontSize = 12.sp)
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f, colors = nodaSliderColors())
                Text("Насыщенность", color = MutedInk, fontSize = 12.sp)
                Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..1f, colors = nodaSliderColors())
                Text("Яркость", color = MutedInk, fontSize = 12.sp)
                Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 0f..1f, colors = nodaSliderColors())
            }
        },
        confirmButton = { TextButton(onClick = { onSelect(preview) }) { Text("Выбрать", color = Ink) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = MutedInk) } },
        containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5))
    )
}

@Composable
private fun nodaSliderColors() = androidx.compose.material3.SliderDefaults.colors(
    thumbColor = AccentStrong,
    activeTrackColor = AccentStrong,
    inactiveTrackColor = NodaThemeState.resolve(Color(0xFFE7D8CC)),
    activeTickColor = NodaThemeState.resolve(Color(0xFFFFF8F1)),
    inactiveTickColor = NodaThemeState.resolve(Color(0xFFBFAE9F))
)

@Composable
private fun CollectionsScreen(
    notes: List<NotePreview>,
    extraCollections: List<CreatedCollection> = emptyList(),
    deletedNames: Set<String> = emptySet(),
    profileInitial: String = "И",
    onOpenCollection: (CreatedCollection) -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = collectionPalette
    val names = listOf("Идеи", "Личное", "Места", "Работа", "Чтение")
    val descriptions = mapOf(
        "Идеи" to "Мысли, наброски и планы, к которым хочется вернуться.",
        "Личное" to "Заметки о важных событиях, привычках и повседневной жизни.",
        "Места" to "Адреса и места, которые хочется запомнить или посетить.",
        "Работа" to "Материалы, задачи и заметки по рабочим проектам.",
        "Чтение" to "Книги, статьи и заметки о прочитанном. Здесь будут собираться важные цитаты, новые идеи и личные выводы, к которым хочется возвращаться."
    )
    var sortExpanded by remember { mutableStateOf(false) }
    var collectionSort by remember { mutableStateOf("По названию") }
    val allCollections = names.filterNot { it in deletedNames }.map { name ->
        val index = names.indexOf(name)
        extraCollections.find { it.name == name }
            ?: CreatedCollection(name, descriptions[name].orEmpty(), palette[index], stablePatternSeed(name))
    } + extraCollections.filterNot { it.name in names || it.name in deletedNames }
    val collections = allCollections.map { collection ->
        Quadruple(collection, notes.count { collection.name in it.collectionNames }, collection.color, collection.patternSeed)
    }
    val visibleCollections = when (collectionSort) {
        "Сначала больше заметок" -> collections.sortedByDescending { it.second }
        "Сначала меньше заметок" -> collections.sortedBy { it.second }
        else -> collections.sortedBy { it.first.name }
    }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            MainScreenHeader("КОЛЛЕКЦИИ", profileInitial = profileInitial, onAvatarClick = onAvatarClick)
            Spacer(Modifier.height(20.dp))
            Box {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(NodaThemeState.resolve(Color(0xFFFFF8F1)).copy(alpha = .92f))
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp)).clickable { sortExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconMark(IconKind.Sort, NodaThemeState.resolve(Color(0xFF806D61)), Modifier.size(18.dp))
                    Text("  $collectionSort", color = MutedInk, fontSize = 13.sp)
                }
                DropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false },
                    containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5)),
                    tonalElevation = 2.dp
                ) {
                    listOf("По названию", "Сначала больше заметок", "Сначала меньше заметок").forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    IconMark(IconKind.Sort, NodaThemeState.resolve(Color(0xFF806D61)), Modifier.size(18.dp))
                                    Text(option, color = Ink)
                                }
                            },
                            onClick = { collectionSort = option; sortExpanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, end = 18.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleCollections.chunked(2)) { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEachIndexed { index, item ->
                        CollectionCard(item.first.name, item.second, item.third, item.fourth, modifier = Modifier.weight(1f), onClick = { onOpenCollection(item.first) })
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CollectionViewScreen(
    collection: CreatedCollection,
    notes: List<NotePreview>,
    onBack: () -> Unit,
    onOpenNote: (NotePreview) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showActions by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val displayColor = resolveCollectionColor(collection.color)
    BackHandler(enabled = showActions) { showActions = false }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth()
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .height(60.dp).padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(Modifier.clickable(onClick = onBack), verticalAlignment = Alignment.CenterVertically) {
                IconMark(IconKind.ChevronBack, SoftTerracotta, Modifier.size(19.dp))
                Text("  Коллекции", color = SoftTerracotta, fontSize = 14.sp)
            }
            Spacer(Modifier.weight(1f))
            CircleAction(Icons.Filled.Edit, onEdit)
            Spacer(Modifier.size(10.dp))
            CircleAction(Icons.Filled.MoreHoriz) { showActions = true }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 82.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                        .background(displayColor).border(1.dp, displayColor.copy(alpha = .8f), RoundedCornerShape(25.dp))
                ) {
                    Canvas(Modifier.fillMaxWidth().height(190.dp).padding(horizontal = 14.dp, vertical = 8.dp)) {
                        drawCollectionPattern(displayColor, collection.patternSeed, NodaThemeState.darkMode)
                    }
                    Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 18.dp)) {
                        Text("КОЛЛЕКЦИЯ", color = NodaThemeState.resolve(Color(0xFF71847C)), fontSize = 10.sp, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(collection.name, color = Ink, fontSize = 34.sp, lineHeight = 40.sp, fontFamily = FontFamily.Serif)
                        if (collection.description.isNotBlank()) {
                            Spacer(Modifier.height(5.dp))
                            Text(collection.description, color = NodaThemeState.resolve(Color(0xFF67746E)), fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
            item {
                Text("Заметки", color = Ink, fontSize = 26.sp, fontFamily = FontFamily.Serif, modifier = Modifier.padding(top = 2.dp))
            }
            if (notes.isEmpty()) {
                item {
                    Text("В этой коллекции пока нет заметок", color = MutedInk, fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            } else items(notes) { note -> NoteCard(note, onClick = { onOpenNote(note) }) }
        }
    }
    if (showActions) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().background(NodaThemeState.resolve(Color(0x990F0D0C))).clickable { showActions = false })
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(NodaThemeState.resolve(Color(0xFFFBF3EA))).padding(horizontal = 24.dp)
                    .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp)
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp, bottom = 22.dp).size(width = 42.dp, height = 5.dp).clip(RoundedCornerShape(4.dp)).background(NodaThemeState.resolve(Color(0xFFD4C3B4))))
                Text("Действия с коллекцией", color = Ink, fontSize = 30.sp, fontFamily = FontFamily.Serif, modifier = Modifier.padding(bottom = 22.dp))
                NoteActionRow(Icons.Filled.IosShare, "Поделиться") {
                    val content = buildString {
                        append(collection.name)
                        if (collection.description.isNotBlank()) append("\n\n${collection.description}")
                        if (notes.isNotEmpty()) append("\n\nЗаметки: ${notes.joinToString { it.title }}")
                    }
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, content)
                    context.startActivity(Intent.createChooser(send, "Поделиться коллекцией"))
                    showActions = false
                }
                NoteActionDivider()
                NoteActionRow(Icons.Filled.ContentCopy, "Скопировать") {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    val content = buildString {
                        append(collection.name)
                        if (collection.description.isNotBlank()) append("\n\n${collection.description}")
                        if (notes.isNotEmpty()) append("\n\nЗаметки: ${notes.joinToString { it.title }}")
                    }
                    clipboard.setPrimaryClip(ClipData.newPlainText(collection.name, content))
                    Toast.makeText(context, "Коллекция скопирована", Toast.LENGTH_SHORT).show()
                    showActions = false
                }
                NoteActionDivider()
                NoteActionRow(Icons.Filled.DeleteOutline, "Удалить коллекцию", destructive = true) { onDelete() }
                NoteActionDivider()
                Box(Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(12.dp)).clickable { showActions = false }, contentAlignment = Alignment.Center) {
                    Text("Закрыть", color = NodaThemeState.resolve(Color(0xFFB96859)), fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun CircleAction(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(Modifier.size(38.dp).clip(CircleShape).background(NodaThemeState.resolve(Color(0xFFFFFAF5))).border(1.dp, CardBorder, CircleShape)
        .clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = MutedInk, modifier = Modifier.size(21.dp))
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun stablePatternSeed(value: String): Int = value.hashCode() * 31 + 0x4E4F4441
private fun Random.range(from: Float, until: Float): Float = from + (until - from) * nextFloat()

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCollectionPattern(color: Color, seed: Int, darkMode: Boolean = false) {
    val random = Random(seed)
    val ink = if (darkMode) {
        Color(
            red = (color.red + (1f - color.red) * 0.45f).coerceIn(0f, 1f),
            green = (color.green + (1f - color.green) * 0.45f).coerceIn(0f, 1f),
            blue = (color.blue + (1f - color.blue) * 0.45f).coerceIn(0f, 1f),
            alpha = .28f
        )
    } else {
        Color(
            red = (color.red * .59f).coerceIn(0f, 1f),
            green = (color.green * .59f).coerceIn(0f, 1f),
            blue = (color.blue * .59f).coerceIn(0f, 1f),
            alpha = .3f
        )
    }
    val w = size.width
    val h = size.height
    val center = Offset(w * random.range(.43f, .8f), h * random.range(.18f, .6f))
    val radius = w * random.range(.19f, .34f)
    val stroke = Stroke(random.range(1f, 1.65f) * density)
    // Choose a motif family, then vary its position, scale and details with the
    // same seed. The rules keep the image cohesive while the seed makes it repeatable.
    when (random.nextInt(10)) {
        0 -> { // nested orbit and small satellites
            repeat(random.nextInt(3, 6)) { i ->
                val r = radius * (1f - i * .13f)
                drawOval(ink, Offset(center.x - r, center.y - r * .56f), Size(r * 2f, r * 1.12f), style = stroke)
            }
            repeat(5) { i ->
                val angle = i * (Math.PI.toFloat() * .4f) + random.range(-.2f, .2f)
                drawCircle(ink, random.range(1.3f, 2.7f) * density, Offset(center.x + kotlin.math.cos(angle) * radius * 1.2f, center.y + kotlin.math.sin(angle) * radius * .7f))
            }
        }
        1 -> { // botanical branch
            val start = Offset(center.x - radius * .65f, center.y + radius * .8f)
            val end = Offset(center.x + radius * .62f, center.y - radius * .72f)
            val stem = androidx.compose.ui.graphics.Path().apply {
                moveTo(start.x, start.y)
                cubicTo(center.x - radius * .2f, center.y + radius * .2f, center.x + radius * .08f, center.y - radius * .32f, end.x, end.y)
            }
            drawPath(stem, ink, style = stroke)
            repeat(5) { i ->
                val t = (i + 1) / 6f
                val x = start.x + (end.x - start.x) * t
                val y = start.y + (end.y - start.y) * t
                val side = if (i % 2 == 0) -1f else 1f
                drawOval(ink, Offset(x + side * radius * .12f, y - radius * .12f), Size(radius * .42f, radius * .19f), style = stroke)
            }
        }
        2 -> { // topographic flowing contours
            repeat(5) { i ->
                val inset = i * radius * .13f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x - radius + inset, center.y - radius * .38f + inset * .3f)
                    cubicTo(center.x - radius * .7f, center.y - radius * .9f + inset, center.x + radius * .8f - inset, center.y - radius * .45f, center.x + radius - inset, center.y + radius * .05f)
                    cubicTo(center.x + radius * .75f, center.y + radius * .7f - inset, center.x - radius * .55f, center.y + radius * .65f, center.x - radius + inset, center.y - radius * .38f + inset * .3f)
                }
                drawPath(path, ink, style = stroke)
            }
        }
        3 -> { // soft geometric facets
            repeat(4) { i ->
                val angle = i * (Math.PI.toFloat() / 4f) + random.range(-.15f, .15f)
                val x = center.x + kotlin.math.cos(angle) * radius
                val y = center.y + kotlin.math.sin(angle) * radius * .7f
                drawLine(ink, center, Offset(x, y), stroke.width, cap = StrokeCap.Round)
                drawCircle(ink, radius * .12f, Offset(x, y), style = stroke)
            }
            drawOval(ink, Offset(center.x - radius * .55f, center.y - radius * .32f), Size(radius * 1.1f, radius * .64f), style = stroke)
        }
        4 -> { // scattered hand drawn marks
            repeat(9) {
                val x = random.range(.14f, .88f) * w
                val y = random.range(.12f, .75f) * h
                val r = random.range(2.5f, 7f) * density
                if (random.nextBoolean()) drawCircle(ink, r, Offset(x, y), style = stroke)
                else drawArc(ink, random.range(0f, 300f), random.range(100f, 230f), false, Offset(x - r, y - r), Size(r * 2f, r * 1.5f), style = stroke)
            }
        }
        5 -> { // loose parallel waves
            val baseX = w * random.range(.15f, .52f)
            val baseY = h * random.range(.18f, .43f)
            repeat(random.nextInt(4, 8)) { i ->
                val gap = i * random.range(5f, 9f) * density
                val wave = androidx.compose.ui.graphics.Path().apply {
                    moveTo(baseX - radius * .9f, baseY + gap)
                    cubicTo(baseX - radius * .3f, baseY - radius * .55f + gap, baseX + radius * .25f, baseY + radius * .52f + gap, baseX + radius * 1.05f, baseY - radius * .08f + gap)
                }
                drawPath(wave, ink, style = stroke)
            }
        }
        6 -> { // imperfect rosette
            val petals = random.nextInt(5, 9)
            repeat(petals) { i ->
                val angle = (i * 360f / petals) * (Math.PI.toFloat() / 180f)
                val p = Offset(center.x + kotlin.math.cos(angle) * radius * .48f, center.y + kotlin.math.sin(angle) * radius * .34f)
                drawOval(ink, Offset(p.x - radius * .27f, p.y - radius * .12f), Size(radius * .54f, radius * .24f), style = stroke)
                drawCircle(ink, radius * .08f, center)
            }
        }
        7 -> { // fan of offset arches
            val archCenter = Offset(w * random.range(.38f, .77f), h * random.range(.25f, .62f))
            repeat(random.nextInt(4, 8)) { i ->
                val inset = i * radius * .12f
                drawArc(ink, random.range(185f, 220f), random.range(115f, 165f), false,
                    Offset(archCenter.x - radius + inset, archCenter.y - radius * .6f + inset),
                    Size((radius * 2f - inset * 2f).coerceAtLeast(1f), (radius * 1.45f - inset).coerceAtLeast(1f)), style = stroke)
            }
            repeat(3) { i -> drawCircle(ink, (1.5f + i * .45f) * density, Offset(archCenter.x + radius * .8f, archCenter.y + i * 8f * density)) }
        }
        8 -> { // sparse tile and dash arrangement
            val columns = random.nextInt(3, 5)
            val rows = random.nextInt(2, 4)
            val cellW = radius * .47f
            val cellH = radius * .42f
            repeat(columns * rows) { i ->
                val col = i % columns
                val row = i / columns
                if (random.nextFloat() > .28f) {
                    val x = center.x - cellW * columns * .5f + col * cellW
                    val y = center.y - cellH * rows * .5f + row * cellH
                    val rect = Offset(x, y)
                    if (random.nextBoolean()) drawRoundRect(ink, rect, Size(cellW * .64f, cellH * .64f), androidx.compose.ui.geometry.CornerRadius(5f * density), style = stroke)
                    else drawLine(ink, Offset(x, y + cellH * .3f), Offset(x + cellW * .68f, y + cellH * .3f), stroke.width, cap = StrokeCap.Round)
                }
            }
        }
        else -> { // branching sprig with varied leaf spacing
            val stem = androidx.compose.ui.graphics.Path().apply {
                moveTo(center.x - radius * .7f, center.y + radius * .52f)
                cubicTo(center.x - radius * .15f, center.y + radius * .3f, center.x + radius * .18f, center.y - radius * .4f, center.x + radius * .7f, center.y - radius * .65f)
            }
            drawPath(stem, ink, style = stroke)
            repeat(random.nextInt(4, 7)) { i ->
                val t = (i + 1) / 7f
                val x = center.x - radius * .7f + radius * 1.4f * t
                val y = center.y + radius * .52f - radius * 1.17f * t
                val side = if (i % 2 == 0) -1f else 1f
                val leaf = androidx.compose.ui.graphics.Path().apply {
                    moveTo(x, y)
                    quadraticTo(x + side * radius * .42f, y - radius * .28f, x + side * radius * .38f, y - radius * .05f)
                    quadraticTo(x + side * radius * .2f, y + radius * .12f, x, y)
                }
                drawPath(leaf, ink, style = stroke)
            }
        }
    }
}

@Composable
private fun CollectionCard(
    name: String,
    noteCount: Int,
    color: Color,
    patternSeed: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val displayColor = resolveCollectionColor(color)
    Box(
        modifier = modifier.height(140.dp).clip(RoundedCornerShape(24.dp)).background(displayColor)
            .border(1.dp, displayColor.copy(alpha = .88f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Canvas(Modifier.fillMaxSize()) { drawCollectionPattern(displayColor, patternSeed, NodaThemeState.darkMode) }
        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(name, color = Ink, fontSize = 25.sp, lineHeight = 29.sp, fontFamily = FontFamily.Serif, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text("$noteCount ${pluralRu(noteCount, "заметка", "заметки", "заметок")}", color = NodaThemeState.resolve(Color(0xFF76675D)), fontSize = 13.sp)
        }
    }
}

private data class AiChatPreview(
    val title: String,
    val date: String,
    val messages: Int,
    val question: String = "О чём я чаще всего пишу?",
    val answer: String = "В твоих заметках повторяются темы идей, чтения и планирования.",
    val daysAgo: Int = 0,
    val history: List<AiMessage> = emptyList(),
    val id: String = java.util.UUID.randomUUID().toString()
)
private data class AiMessage(val text: String, val fromUser: Boolean, val reaction: Int = 0)
private data class AiPendingRetry(val history: List<AiMessage>, val replaceIndex: Int?)

private fun AiChatPreview.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("title", title)
    put("date", date)
    put("messages", messages)
    put("question", question)
    put("answer", answer)
    put("daysAgo", daysAgo)
    put("history", JSONArray().apply {
        history.forEach { msg ->
            put(JSONObject().put("text", msg.text).put("fromUser", msg.fromUser).put("reaction", msg.reaction))
        }
    })
}

private fun aiChatFromJson(json: JSONObject): AiChatPreview {
    val historyArray = json.optJSONArray("history")
    val parsedHistory = if (historyArray != null) {
        List(historyArray.length()) { index ->
            val obj = historyArray.getJSONObject(index)
            AiMessage(
                text = obj.optString("text"),
                fromUser = obj.optBoolean("fromUser"),
                reaction = obj.optInt("reaction", 0)
            )
        }
    } else emptyList()
    return AiChatPreview(
        title = json.optString("title", "Чат"),
        date = json.optString("date", "Сегодня"),
        messages = json.optInt("messages", parsedHistory.size),
        question = json.optString("question"),
        answer = json.optString("answer"),
        daysAgo = json.optInt("daysAgo"),
        history = parsedHistory,
        id = json.optString("id").ifBlank { java.util.UUID.randomUUID().toString() }
    )
}

private fun loadInitialAiChats(prefs: SharedPreferences): List<AiChatPreview> {
    val saved = runCatching {
        val array = JSONArray(prefs.getString(PREF_AI_CHATS, "[]"))
        List(array.length()) { index -> aiChatFromJson(array.getJSONObject(index)) }
    }.getOrDefault(emptyList())
    if (saved.isNotEmpty() || prefs.getBoolean(PREF_AI_CHATS_SEEDED, false)) return saved
    prefs.edit().putBoolean(PREF_AI_CHATS_SEEDED, true).apply()
    return aiChatPreviews
}

private val aiChatPreviews = listOf(
    AiChatPreview(
        "Связи заметок о дизайне", "Сегодня", 6,
        question = "Какие заметки о дизайне связаны между собой?",
        answer = "В заметках повторяются идеи про спокойную типографику, понятную навигацию и карточки без лишнего декора. Ближе всего друг к другу записи о главном экране и коллекциях.",
        daysAgo = 0
    ),
    AiChatPreview(
        "Идеи для Noda", "Вчера", 3,
        question = "Какие идеи для Noda я уже записал?",
        answer = "Ты записал идеи для быстрого сохранения заметки, связей между записями и поиска по смыслу. AI в этих заметках описан как помощник: он предлагает варианты, а решение остаётся за пользователем.",
        daysAgo = 1
    ),
    AiChatPreview(
        "Машинное обучение", "12 декабря", 8,
        question = "Что я записал про машинное обучение?",
        answer = "В заметках обсуждаются эмбеддинги, локальная модель и сравнение семантического поиска с поиском по ключевым словам. Для прототипа также отмечено, что качество нужно проверять на коротком наборе реальных запросов.",
        daysAgo = 11
    ),
    AiChatPreview(
        "Книги и заметки для чтения", "10 декабря", 4,
        question = "Какие книги я хотел сохранить?",
        answer = "В заметках о чтении ты хотел собирать понравившиеся мысли и названия книг, чтобы позже вернуться к ним. Я не вижу в этих записях конкретного списка названий.",
        daysAgo = 13
    )
)

@Composable
private fun AiHomeScreen(
    chats: List<AiChatPreview>,
    profileInitial: String = "И",
    onNewChat: () -> Unit,
    onOpenChat: (AiChatPreview) -> Unit,
    onRenameChat: (AiChatPreview, String) -> Unit,
    onDeleteChat: (AiChatPreview) -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var showFilters by remember { mutableStateOf(false) }
    var selectedStartDate by remember { mutableStateOf<Long?>(null) }
    var selectedEndDate by remember { mutableStateOf<Long?>(null) }
    var draftStartDate by remember { mutableStateOf<Long?>(null) }
    var draftEndDate by remember { mutableStateOf<Long?>(null) }
    var selectedMessageRange by remember { mutableStateOf("Любое количество") }
    var draftMessageRange by remember { mutableStateOf(selectedMessageRange) }
    var renameChat by remember { mutableStateOf<AiChatPreview?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var deleteChat by remember { mutableStateOf<AiChatPreview?>(null) }
    BackHandler(enabled = showFilters) { showFilters = false }
    val visibleChats = chats.filter { chat ->
        val chatDate = utcTodayStartMillis() - chat.daysAgo * MILLIS_PER_DAY
        val matchesDate = (selectedStartDate == null || chatDate >= selectedStartDate!!) &&
            (selectedEndDate == null || chatDate < selectedEndDate!! + MILLIS_PER_DAY)
        val matchesMessages = when (selectedMessageRange) {
            "До 5" -> chat.messages <= 5
            "6–10" -> chat.messages in 6..10
            "Больше 10" -> chat.messages > 10
            else -> true
        }
        chat.title.contains(query, ignoreCase = true) && matchesDate && matchesMessages
    }
    Column(
        modifier = modifier
            .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            .imePadding()
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(20.dp))
            MainScreenHeader("AI", profileInitial = profileInitial, onAvatarClick = onAvatarClick)
            Spacer(Modifier.height(20.dp))
            Text("История чатов", color = Ink, fontSize = 27.sp, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(14.dp))
            SearchField(
                query = query,
                hasActiveFilters = selectedStartDate != null || selectedEndDate != null || selectedMessageRange != "Любое количество",
                onQueryChange = { query = it },
                onOpenFilters = {
                    draftStartDate = selectedStartDate
                    draftEndDate = selectedEndDate
                    draftMessageRange = selectedMessageRange
                    showFilters = true
                },
                hint = "Найти чат"
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 92.dp)
        ) {
            if (visibleChats.isEmpty()) {
                Text("Чаты не найдены", color = MutedInk, fontSize = 15.sp, modifier = Modifier.padding(top = 18.dp))
            } else {
                visibleChats.forEach { chat ->
                    AiChatCard(
                        chat,
                        onOpen = { onOpenChat(chat) },
                        onRename = { renameValue = chat.title; renameChat = chat },
                        onDelete = { deleteChat = chat }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
    if (showFilters) {
        ChatFiltersScreen(
            selectedStartDate = draftStartDate,
            selectedEndDate = draftEndDate,
            selectedMessageRange = draftMessageRange,
            onDateRangeChange = { start, end -> draftStartDate = start; draftEndDate = end },
            onMessageRangeChange = { draftMessageRange = it },
            onClear = { draftStartDate = null; draftEndDate = null; draftMessageRange = "Любое количество" },
            onApply = {
                selectedStartDate = draftStartDate
                selectedEndDate = draftEndDate
                selectedMessageRange = draftMessageRange
                showFilters = false
            },
            onDismiss = { showFilters = false }
        )
    }
    renameChat?.let { chat ->
        AlertDialog(
            onDismissRequest = { renameChat = null },
            title = { Text("Переименовать чат", color = Ink) },
            text = {
                BasicTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 16.sp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameValue.isNotBlank()) onRenameChat(chat, renameValue.trim())
                    renameChat = null
                }) { Text("Сохранить", color = Ink) }
            },
            dismissButton = { TextButton(onClick = { renameChat = null }) { Text("Отмена", color = MutedInk) } },
            containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5))
        )
    }
    deleteChat?.let { chat ->
        AlertDialog(
            onDismissRequest = { deleteChat = null },
            title = { Text("Удалить чат?", color = Ink) },
            text = { Text("«${chat.title}» будет удалён из истории.", color = MutedInk) },
            confirmButton = {
                TextButton(onClick = { onDeleteChat(chat); deleteChat = null }) {
                    Text("Удалить", color = NodaThemeState.resolve(Color(0xFFB96859)))
                }
            },
            dismissButton = { TextButton(onClick = { deleteChat = null }) { Text("Отмена", color = MutedInk) } },
            containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5))
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ChatFiltersScreen(
    selectedStartDate: Long?,
    selectedEndDate: Long?,
    selectedMessageRange: String,
    onDateRangeChange: (Long?, Long?) -> Unit,
    onMessageRangeChange: (String) -> Unit,
    onClear: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Paper)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .padding(horizontal = 16.dp).height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
                    IconMark(IconKind.Back, SoftTerracotta, Modifier.size(22.dp))
                }
                Text("Фильтры чатов", Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.Medium, color = Ink)
                Text("Сбросить", Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClear).padding(horizontal = 10.dp, vertical = 9.dp), color = MutedInk, fontSize = 14.sp)
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp).padding(top = 18.dp, bottom = 100.dp)
            ) {
                Text("Дата создания", fontSize = 14.sp, color = MutedInk, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(NodaThemeState.resolve(Color(0xFFFFFBF7))).border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                        .clickable { showDatePicker = true }.padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconMark(IconKind.Calendar, MutedInk, Modifier.size(21.dp))
                    Text(formatDateRange(selectedStartDate, selectedEndDate), Modifier.weight(1f).padding(start = 12.dp), color = Ink, fontSize = 16.sp)
                    Text("Изменить", color = MutedInk, fontSize = 13.sp)
                }
                Spacer(Modifier.height(26.dp))
                Text("Количество сообщений", fontSize = 14.sp, color = MutedInk, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(9.dp))
                listOf("Любое количество", "До 5", "6–10", "Больше 10").forEach { range ->
                    val selected = selectedMessageRange == range
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(14.dp))
                            .background(if (selected) NodaThemeState.resolve(Color(0xFFEDE6DE)) else NodaThemeState.resolve(Color(0xFFFFFBF7)))
                            .border(1.dp, if (selected) NodaThemeState.resolve(Color(0xFFB7A698)) else CardBorder, RoundedCornerShape(14.dp))
                            .clickable { onMessageRangeChange(range) }.padding(horizontal = 15.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(range, Modifier.weight(1f), color = Ink, fontSize = 15.sp)
                        SelectionMark(selected)
                    }
                }
            }
        }
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Paper)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp)
                .height(54.dp).clip(RoundedCornerShape(16.dp)).background(NodaThemeState.resolve(Color(0xFF373331)))
                .clickable(onClick = onApply),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Показать чаты",
                color = if (NodaThemeState.darkMode) Color(0xFF231F1D) else Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
        if (showDatePicker) {
            val russianConfiguration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("ru"))
            }
            val russianContext = LocalContext.current.createConfigurationContext(russianConfiguration)
            val datePickerColors = DatePickerDefaults.colors(
                containerColor = NodaThemeState.resolve(Color(0xFFFFFBF7)),
                titleContentColor = Ink,
                headlineContentColor = Ink,
                weekdayContentColor = MutedInk,
                subheadContentColor = MutedInk,
                navigationContentColor = Ink,
                dayContentColor = Ink,
                selectedDayContainerColor = NodaThemeState.resolve(Color(0xFF373331)),
                selectedDayContentColor = if (NodaThemeState.darkMode) Color(0xFF231F1D) else Color.White,
                dayInSelectionRangeContainerColor = NodaThemeState.resolve(Color(0xFFE8E1D9)),
                dayInSelectionRangeContentColor = Ink,
                todayDateBorderColor = NodaThemeState.resolve(Color(0xFF8A7568)),
                todayContentColor = Ink
            )
            CompositionLocalProvider(
                LocalConfiguration provides russianConfiguration,
                LocalContext provides russianContext
            ) {
                val pickerState = rememberDateRangePickerState(
                    initialSelectedStartDateMillis = selectedStartDate,
                    initialSelectedEndDateMillis = selectedEndDate
                )
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            onDateRangeChange(pickerState.selectedStartDateMillis, pickerState.selectedEndDateMillis)
                            showDatePicker = false
                        }) { Text("Готово", color = Ink) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Отмена", color = MutedInk) }
                    },
                    colors = datePickerColors
                ) {
                    DateRangePicker(
                        state = pickerState,
                        title = { Text("Выбрать период", Modifier.padding(start = 24.dp)) },
                        headline = {
                            Text(
                                if (pickerState.selectedStartDateMillis == null && pickerState.selectedEndDateMillis == null) "Начало — конец"
                                else formatDateRange(pickerState.selectedStartDateMillis, pickerState.selectedEndDateMillis),
                                Modifier.padding(start = 24.dp)
                            )
                        },
                        showModeToggle = false,
                        modifier = Modifier.heightIn(max = 560.dp),
                        colors = datePickerColors
                    )
                }
            }
        }
    }
}

@Composable
private fun AiChatScreen(
    chat: AiChatPreview?,
    notes: List<NotePreview>,
    focusedNote: NotePreview? = null,
    onBack: () -> Unit,
    onNewChat: () -> Unit,
    onSaveConversation: (List<AiMessage>) -> Unit = {},
    onSaveAsNote: (String, String) -> Unit = { _, _ -> },
    resetKey: Int,
    modifier: Modifier = Modifier
) {
    var message by remember(resetKey) { mutableStateOf("") }
    var showHelp by remember(resetKey) { mutableStateOf(false) }
    var isSending by remember(resetKey) { mutableStateOf(false) }
    var requestError by remember(resetKey) { mutableStateOf<String?>(null) }
    var pendingRetry by remember(resetKey) { mutableStateOf<AiPendingRetry?>(null) }
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val conversation = remember(resetKey) {
        mutableStateListOf<AiMessage>().apply {
            if (chat != null) {
                if (chat.history.isNotEmpty()) {
                    addAll(chat.history)
                } else {
                    if (chat.question.isNotBlank()) add(AiMessage(chat.question, true))
                    if (chat.answer.isNotBlank()) add(AiMessage(chat.answer, false))
                }
            }
        }
    }
    val examples = remember(focusedNote?.id) {
        if (focusedNote != null) {
            listOf(
                "Сделай короткую выжимку из заметки «${focusedNote.title}»",
                "Выдели основные задачи и шаги из заметки «${focusedNote.title}»",
                "Что можно дополнить или уточнить в заметке «${focusedNote.title}»?"
            )
        } else {
            listOf(
                "О чём я чаще всего пишу?",
                "Найди заметки про дизайн",
                "Какие идеи можно объединить?"
            )
        }
    }
    fun requestAnswer(history: List<AiMessage>, replaceIndex: Int? = null) {
        if (isSending) return
        isSending = true
        requestError = null
        pendingRetry = null
        val requestHistory = history.map { AiRequestMessage(if (it.fromUser) "user" else "assistant", it.text) }
        val notesSnapshot = if (focusedNote != null) {
            listOf(focusedNote) + notes.filterNot { it.id == focusedNote.id }
        } else {
            notes.toList()
        }
        scope.launch {
            try {
                val answer = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    AiChatRepository.reply(requestHistory, notesSnapshot)
                }
                val response = AiMessage(answer, false)
                if (replaceIndex != null && replaceIndex in conversation.indices) conversation[replaceIndex] = response
                else conversation.add(response)
                onSaveConversation(conversation.toList())
            } catch (error: Exception) {
                pendingRetry = AiPendingRetry(history, replaceIndex)
                requestError = if (error is java.io.IOException) {
                    "Соединение оборвалось. Попробуй отправить ещё раз."
                } else {
                    error.message ?: "Не удалось получить ответ от AI. Попробуй ещё раз."
                }
            } finally {
                isSending = false
            }
        }
    }
    fun submit(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || isSending) return
        conversation.add(AiMessage(trimmed, true))
        onSaveConversation(conversation.toList())
        message = ""
        requestAnswer(conversation.toList())
    }
    val chatScrollState = rememberScrollState()
    LaunchedEffect(conversation.size, isSending) {
        chatScrollState.animateScrollTo(chatScrollState.maxValue)
    }
    Column(
        modifier = modifier
            .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onBack)
                    .padding(end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconMark(IconKind.ChevronBack, SoftTerracotta, Modifier.size(19.dp))
                Text("  AI", color = SoftTerracotta, fontSize = 14.sp)
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(38.dp).clip(CircleShape)
                    .background(NodaThemeState.resolve(Color(0xFFFFFAF5)))
                    .border(1.dp, CardBorder, CircleShape)
                    .clickable(onClick = onNewChat),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Новый чат", tint = SoftTerracotta, modifier = Modifier.size(21.dp))
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(chatScrollState)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (conversation.isEmpty()) {
                Text(
                    if (focusedNote != null) "Обсудим заметку" else "Чем могу помочь?",
                    color = Ink,
                    fontSize = 27.sp,
                    lineHeight = 32.sp,
                    fontFamily = FontFamily.Serif
                )
                if (focusedNote != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(NodaThemeState.resolve(Color(0xFFFFFAF5)))
                            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "Заметка: ${focusedNote.title}",
                            color = MutedInk,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        "Как работает AI?",
                        color = AccentStrong,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { showHelp = true }.padding(vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Можно спросить", color = MutedInk, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                examples.forEach { example ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { submit(example) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(example, color = NodaThemeState.resolve(Color(0xFF8F6557)), fontSize = 15.sp)
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder.copy(alpha = 0.65f)))
                    }
                }
            } else {
                conversation.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (item.fromUser) Arrangement.End else Arrangement.Start
                    ) {
                        if (item.fromUser) {
                            Text(
                                item.text,
                                color = Ink,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                modifier = Modifier
                                .widthIn(max = 300.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(SoftTerracotta)
                                .padding(horizontal = 15.dp, vertical = 12.dp)
                            )
                        } else {
                            AiMarkdownMessage(item.text, Modifier.widthIn(max = 300.dp))
                        }
                    }
                    if (!item.fromUser) {
                        Row(
                            modifier = Modifier.padding(start = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AiMessageAction(Icons.Filled.ContentCopy, "Скопировать") {
                                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Ответ AI", item.text))
                                Toast.makeText(context, "Ответ скопирован", Toast.LENGTH_SHORT).show()
                            }
                            AiMessageAction(Icons.AutoMirrored.Filled.NoteAdd, "Сохранить в заметки") {
                                val prevUserQuestion = conversation.take(index).lastOrNull { it.fromUser }?.text.orEmpty()
                                val titleCandidate = prevUserQuestion.lineSequence().firstOrNull().orEmpty().trim()
                                    .ifBlank { item.text.lineSequence().firstOrNull().orEmpty().removePrefix("#").trim() }
                                    .take(60)
                                onSaveAsNote(titleCandidate, item.text)
                                Toast.makeText(context, "Сохранено в заметки", Toast.LENGTH_SHORT).show()
                            }
                            AiMessageAction(Icons.Filled.ThumbUp, "Полезно", selected = item.reaction == 1) {
                                conversation[index] = item.copy(reaction = if (item.reaction == 1) 0 else 1)
                                onSaveConversation(conversation.toList())
                            }
                            AiMessageAction(Icons.Filled.ThumbDown, "Не полезно", selected = item.reaction == -1) {
                                conversation[index] = item.copy(reaction = if (item.reaction == -1) 0 else -1)
                                onSaveConversation(conversation.toList())
                            }
                            AiMessageAction(Icons.Filled.Refresh, "Перегенерировать") {
                                requestAnswer(conversation.take(index), replaceIndex = index)
                            }
                        }
                    }
                }
            }
            if (isSending) {
                Text("AI готовит ответ…", color = MutedInk, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
            }
            requestError?.let { errorText ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(errorText, color = NodaThemeState.resolve(Color(0xFFB96859)), fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                    pendingRetry?.let { retry ->
                        TextButton(onClick = { requestAnswer(retry.history, retry.replaceIndex) }) {
                            Text("Повторить", color = NodaThemeState.resolve(Color(0xFFB96859)), fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(NodaThemeState.resolve(Color(0xFFFFFAF5)))
                .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                .padding(start = 17.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f).padding(vertical = 7.dp)) {
                if (message.isEmpty()) Text("Напишите сообщение...", color = MutedInk, fontSize = 16.sp)
                BasicTextField(
                    value = message,
                    onValueChange = { message = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 16.sp),
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isSending) SoftTerracotta.copy(alpha = 0.45f) else SoftTerracotta)
                    .clickable(enabled = !isSending) { submit(message) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = "Отправить", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text("Как работает AI", color = Ink) },
            text = {
                Text(
                    "AI использует ваши заметки как контекст для ответов в чате и поиска по смыслу.\n\n" +
                        "Помощник не изменяет и не удаляет заметки без вашего действия. Для работы нужен интернет и настроенный ключ Cloud.ru.",
                    color = MutedInk,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = { TextButton(onClick = { showHelp = false }) { Text("Понятно", color = Ink) } },
            containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5))
        )
    }
}

@Composable
private fun AiMarkdownMessage(markdown: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(NodaThemeState.resolve(Color(0xFFF7F1EB)))
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        val blocks = markdown.trim().split(Regex("\\n\\s*\\n"))
        blocks.forEach { block ->
            val lines = block.lines()
            val first = lines.firstOrNull().orEmpty()
            val heading = Regex("^(#{1,6})\\s+(.+)$").matchEntire(first)
            val style = when {
                heading != null -> when (heading.groupValues[1].length) {
                    1, 2 -> 18.sp
                    else -> 16.sp
                }
                first.startsWith("> ") -> 15.sp
                else -> 15.sp
            }
            if (first.startsWith("```") && block.endsWith("```")) {
                Text(
                    block.lines().drop(1).dropLast(1).joinToString("\n"),
                    color = Ink,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .background(CardBorder.copy(alpha = 0.28f)).padding(9.dp)
                )
            } else {
                val renderedLines = lines.mapNotNull { line ->
                    when {
                        line.startsWith("### ") -> line.removePrefix("### ")
                        line.startsWith("## ") -> line.removePrefix("## ")
                        line.startsWith("# ") -> line.removePrefix("# ")
                        line.matches(Regex("^\\s*([-*+] |\\d+\\. ).*")) -> "•  " + line.replaceFirst(Regex("^\\s*([-*+] |\\d+\\. )"), "")
                        line.startsWith("> ") -> "│  " + line.removePrefix("> ")
                        else -> line
                    }
                }
                Text(
                    text = buildAiMarkdownText(renderedLines.joinToString("\n")),
                    color = Ink,
                    fontSize = style,
                    lineHeight = 21.sp,
                    fontWeight = if (heading != null) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

private fun buildAiMarkdownText(source: String): androidx.compose.ui.text.AnnotatedString =
    androidx.compose.ui.text.buildAnnotatedString {
        val token = Regex("(\\*\\*.+?\\*\\*|__.+?__|~~.+?~~|`[^`]+`|\\*[^*\\n]+\\*|_[^_\\n]+_|\\[([^\\]]+)\\]\\(([^)]+)\\))")
        var cursor = 0
        token.findAll(source).forEach { match ->
            append(source.substring(cursor, match.range.first))
            val value = match.value
            when {
                value.startsWith("**") || value.startsWith("__") -> pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)).also { append(value.substring(2, value.length - 2)); pop() }
                value.startsWith("~~") -> pushStyle(androidx.compose.ui.text.SpanStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)).also { append(value.substring(2, value.length - 2)); pop() }
                value.startsWith("`") -> pushStyle(androidx.compose.ui.text.SpanStyle(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, background = CardBorder.copy(alpha = 0.35f))).also { append(value.substring(1, value.length - 1)); pop() }
                value.startsWith("[") -> pushStyle(androidx.compose.ui.text.SpanStyle(color = NodaThemeState.resolve(Color(0xFF9A5E4D)), textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)).also { append(match.groupValues[2]); pop() }
                else -> pushStyle(androidx.compose.ui.text.SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)).also { append(value.substring(1, value.length - 1)); pop() }
            }
            cursor = match.range.last + 1
        }
        append(source.substring(cursor))
    }

@Composable
private fun AiMessageAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) Accent else NodaThemeState.resolve(Color(0xFF917E72)),
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun AiChatCard(chat: AiChatPreview, onOpen: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember(chat.title) { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.88f))
            .border(1.dp, CardBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                chat.title,
                color = Ink,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text("${chat.date} · ${chat.messages} ${pluralRu(chat.messages, "сообщение", "сообщения", "сообщений")}", color = MutedInk, fontSize = 13.sp)
        }
        Box {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).clickable { menuExpanded = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MoreHoriz, contentDescription = "Действия чата", tint = NodaThemeState.resolve(Color(0xFF806D61)), modifier = Modifier.size(25.dp))
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = NodaThemeState.resolve(Color(0xFFFFFAF5)),
                tonalElevation = 2.dp
            ) {
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = NodaThemeState.resolve(Color(0xFF806D61)), modifier = Modifier.size(18.dp))
                            Text("Переименовать", color = Ink)
                        }
                    },
                    onClick = { menuExpanded = false; onRename() }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = NodaThemeState.resolve(Color(0xFFB96859)), modifier = Modifier.size(18.dp))
                            Text("Удалить чат", color = NodaThemeState.resolve(Color(0xFFB96859)))
                        }
                    },
                    onClick = { menuExpanded = false; onDelete() }
                )
            }
        }
    }
}

@Composable
private fun MainScreenHeader(title: String, profileInitial: String = "И", onAvatarClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            title,
            color = NodaThemeState.resolve(Color(0xFF9B8275)),
            fontSize = 11.sp,
            letterSpacing = 1.35.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape)
                .clickable(onClick = onAvatarClick)
                .background(NodaThemeState.resolve(Color(0xFFE9D9C9)))
                .border(1.dp, NodaThemeState.resolve(Color(0xFFD8C5B4)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(profileInitial, color = NodaThemeState.resolve(Color(0xFF6D5142)), fontSize = 19.sp, fontFamily = FontFamily.Serif)
        }
    }
}

@Composable
private fun SettingsScreen(
    page: String?,
    onOpenPage: (String) -> Unit,
    onBack: () -> Unit,
    profileName: String,
    onProfileNameChange: (String) -> Unit,
    aiSearchEnabled: Boolean,
    onAiSearchChange: (Boolean) -> Unit,
    notesColumns: Int,
    onNotesColumnsChange: (Int) -> Unit,
    themeChoice: String,
    onThemeChange: (String) -> Unit,
    textScale: Float,
    onTextScaleChange: (Float) -> Unit,
    accentChoice: String,
    onAccentChange: (String) -> Unit,
    dataMessage: String?,
    onImport: () -> Unit,
    onExport: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontal = 20.dp
    var selectedExportFormat by remember { mutableStateOf("Markdown (.md)") }
    val profileInitial = profileName.trim().firstOrNull()?.uppercase() ?: "И"
    val displayProfileName = profileName.trim().ifBlank { "Локальный профиль" }
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .padding(horizontal = horizontal)
        ) {
            Spacer(Modifier.height(18.dp))
            if (page == null) {
                Text("НАСТРОЙКИ", color = NodaThemeState.resolve(Color(0xFF9B8275)), fontSize = 12.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(18.dp))
            } else {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onBack).padding(vertical = 8.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconMark(IconKind.ChevronBack, SoftTerracotta, Modifier.size(19.dp))
                    Text("  Настройки", color = SoftTerracotta, fontSize = 14.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(page, color = Ink, fontSize = 27.sp, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(16.dp))
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = horizontal).padding(
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + if (page == null) 84.dp else 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            if (page == null) {
                SettingsAccountEntry(profileInitial, displayProfileName) { onOpenPage("Аккаунт") }
                SettingsEntry("AI", "Поиск по смыслу и подключение", IconKind.Spark) { onOpenPage("AI") }
                SettingsEntry("Внешний вид", "Тема, текст, акцент и раскладка", IconKind.Collection) { onOpenPage("Внешний вид") }
                SettingsEntry("Данные", "Импорт, экспорт и очистка", IconKind.Settings) { onOpenPage("Данные") }
                SettingsEntry("О приложении", "Версия и информация о Noda", IconKind.AiChat) { onOpenPage("О приложении") }
            } else when (page) {
                "Аккаунт" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
                            .border(1.dp, CardBorder, RoundedCornerShape(20.dp)).padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(56.dp).clip(CircleShape)
                                .background(NodaThemeState.resolve(Color(0xFFE9D9C9)))
                                .border(1.dp, NodaThemeState.resolve(Color(0xFFD8C5B4)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(profileInitial, color = NodaThemeState.resolve(Color(0xFF6D5142)), fontSize = 23.sp, fontFamily = FontFamily.Serif)
                        }
                        Column(Modifier.padding(start = 14.dp)) {
                            Text(displayProfileName, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text("Данные хранятся на этом устройстве", color = MutedInk, fontSize = 13.sp)
                        }
                    }
                    SettingsGroupTitle("Имя профиля")
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
                            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 15.dp)
                    ) {
                        if (profileName.isEmpty()) {
                            Text("Введите имя...", color = MutedInk, fontSize = 15.sp)
                        }
                        BasicTextField(
                            value = profileName,
                            onValueChange = { if (it.length <= 40) onProfileNameChange(it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 15.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                "AI" -> {
                    Text("Управление AI-функциями в приложении.", color = MutedInk, fontSize = 14.sp, lineHeight = 20.sp)
                    SettingsSwitchRow("Поиск с AI", "Искать заметки по смыслу", aiSearchEnabled, onAiSearchChange)
                    val apiConfigured = BuildConfig.CLOUD_RU_API_KEY.isNotBlank()
                    SettingsInfoRow("Подключение", if (apiConfigured) "Cloud.ru подключён" else "Ключ не задан")
                    SettingsInfoRow("Модель", "GigaChat")
                }
                "Внешний вид" -> {
                    SettingsGroupTitle("Тема")
                    SettingsChoiceRow(listOf("Светлая", "Системная", "Тёмная"), themeChoice, onThemeChange)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Размер текста", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("${(textScale * 100).toInt()}%", color = MutedInk, fontSize = 14.sp)
                            if (kotlin.math.abs(textScale - 1f) > 0.01f) {
                                Text(
                                    "Сбросить",
                                    color = AccentStrong,
                                    fontSize = 13.sp,
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onTextScaleChange(1f) }.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Slider(
                        value = textScale,
                        onValueChange = onTextScaleChange,
                        valueRange = 0.85f..1.25f,
                        steps = 7,
                        colors = SliderDefaults.colors(
                            thumbColor = SoftTerracotta,
                            activeTrackColor = SoftTerracotta,
                            inactiveTrackColor = NodaThemeState.resolve(Color(0xFFE2D3C5)),
                            activeTickColor = NodaThemeState.resolve(Color(0xFFFFFAF5)),
                            inactiveTickColor = MutedInk.copy(alpha = 0.45f)
                        )
                    )
                    SettingsGroupTitle("Цвет акцента")
                    SettingsChoiceRow(listOf("Терракотовый", "Оливковый", "Синий"), accentChoice, onAccentChange)
                    SettingsGroupTitle("Раскладка заметок")
                    Text("Количество карточек в строке", color = MutedInk, fontSize = 14.sp)
                    SettingsChoiceRow(listOf("1", "2", "3"), notesColumns.toString()) { onNotesColumnsChange(it.toInt()) }
                }
                "Данные" -> {
                    Text("Данные Noda хранятся на этом устройстве.", color = MutedInk, fontSize = 14.sp, lineHeight = 20.sp)
                    SettingsActionRow("Импорт заметок", "Выбрать файлы .md или .txt") { onImport() }
                    SettingsGroupTitle("Формат экспорта")
                    SettingsChoiceRow(listOf("Markdown (.md)", "Текст (.txt)"), selectedExportFormat) { selectedExportFormat = it }
                    SettingsActionRow("Экспорт заметок", "Сохранить заметки в файл") {
                        onExport(if (selectedExportFormat.startsWith("Markdown")) "md" else "txt")
                    }
                    SettingsActionRow("Очистить локальные данные", "Удалить созданные и импортированные заметки", destructive = true, onClick = onClear)
                    dataMessage?.let { Text(it, color = MutedInk, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, top = 2.dp)) }
                }
                "О приложении" -> {
                    SettingsInfoRow("Noda", "Заметки с AI-помощником")
                    SettingsInfoRow("Версия", BuildConfig.VERSION_NAME)
                    SettingsInfoRow("Хранение", "Локально на устройстве")
                }
            }
        }
    }
}

@Composable
private fun SettingsAccountEntry(profileInitial: String, displayName: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp)).clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(NodaThemeState.resolve(Color(0xFFE9D9C9)))
                .border(1.dp, NodaThemeState.resolve(Color(0xFFD8C5B4)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(profileInitial, color = NodaThemeState.resolve(Color(0xFF6D5142)), fontSize = 19.sp, fontFamily = FontFamily.Serif)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text("Аккаунт", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Text(displayName, color = MutedInk, fontSize = 12.sp)
        }
        IconMark(IconKind.Forward, SoftTerracotta, Modifier.size(16.dp))
    }
}

@Composable
private fun SettingsEntry(title: String, subtitle: String, icon: IconKind, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(horizontal = 15.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(39.dp).clip(CircleShape).background(NodaThemeState.resolve(Color(0xFFF0E4D9))), contentAlignment = Alignment.Center) {
            IconMark(icon, NodaThemeState.resolve(Color(0xFF90786B)), Modifier.size(19.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = MutedInk, fontSize = 12.sp)
        }
        IconMark(IconKind.Forward, SoftTerracotta, Modifier.size(16.dp))
    }
}

@Composable
private fun SettingsSwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp)).padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = MutedInk, fontSize = 12.sp, lineHeight = 16.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NodaThemeState.resolve(Color(0xFFFFFAF5)),
                checkedTrackColor = SoftTerracotta,
                checkedBorderColor = SoftTerracotta,
                uncheckedThumbColor = NodaThemeState.resolve(Color(0xFFF9F3EC)),
                uncheckedTrackColor = NodaThemeState.resolve(Color(0xFFD8C9BE)),
                uncheckedBorderColor = NodaThemeState.resolve(Color(0xFFBBAA9F))
            )
        )
    }
}

@Composable
private fun SettingsGroupTitle(title: String) {
    Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp, bottom = 1.dp))
}

@Composable
private fun SettingsChoiceRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp)).padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) NodaThemeState.resolve(Color(0xFFEAD8CC)) else Color.Transparent)
                    .clickable { onSelect(option) }.padding(horizontal = 8.dp, vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(option, color = if (isSelected) Ink else MutedInk, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun SettingsActionRow(title: String, subtitle: String, destructive: Boolean = false, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(horizontal = 15.dp, vertical = 14.dp)
    ) {
        Text(title, color = if (destructive) NodaThemeState.resolve(Color(0xFFB96859)) else Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = MutedInk, fontSize = 12.sp)
    }
}

@Composable
private fun SettingsInfoRow(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(NodaThemeState.resolve(Color(0xFFFFFAF5)).copy(alpha = 0.9f))
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp)).padding(horizontal = 15.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Ink, fontSize = 15.sp)
        Text(value, color = MutedInk, fontSize = 13.sp)
    }
}

@Composable
private fun BottomBar(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val tabs = listOf(
        Triple("Заметки", IconKind.Home, "Заметки"),
        Triple("Коллекции", IconKind.Collection, "Коллекции"),
        Triple("AI", IconKind.Spark, "AI"),
        Triple("Настройки", IconKind.Settings, "Настройки")
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (NodaThemeState.darkMode) Color(0xFF161311) else Color(0xFF353333))
    ) {
        if (NodaThemeState.darkMode) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder.copy(alpha = 0.7f)))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { (label, icon, title) ->
                val active = selected == label
                val inactiveTint = if (NodaThemeState.darkMode) Color(0xFF9C8F87) else Color(0xFFB7A9A1)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onSelect(label) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val iconTint = if (active) SoftTerracotta else inactiveTint
                    if (icon == IconKind.Settings) {
                        Icon(Icons.Filled.Settings, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
                    } else {
                        IconMark(kind = icon, tint = iconTint, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(title, color = if (active) SoftTerracotta else inactiveTint, fontSize = 11.sp)
                }
            }
        }
    }
}

private enum class IconKind { Search, Filter, Sort, Back, ChevronBack, Forward, Calendar, Home, Collection, Spark, AiChat, Sun, Settings, EmptyNote, Photo, Edit, More }

@Composable
private fun IconMark(kind: IconKind, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        // Keep the control icons crisp at small sizes; the previous 11% stroke
        // made the custom outlines look heavy in the toolbar and bottom bar.
        val stroke = s * 0.075f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
            tint, Offset(x1 * s, y1 * s), Offset(x2 * s, y2 * s), stroke, StrokeCap.Round
        )
        when (kind) {
            IconKind.Search -> {
                drawCircle(tint, radius = s * .32f, center = Offset(s * .4f, s * .4f), style = Stroke(stroke))
                line(.63f, .63f, .91f, .91f)
            }
            IconKind.Filter -> {
                line(.14f, .2f, .86f, .2f)
                line(.14f, .2f, .43f, .52f)
                line(.86f, .2f, .57f, .52f)
                line(.43f, .52f, .43f, .82f)
                line(.43f, .82f, .57f, .9f)
                line(.57f, .9f, .57f, .52f)
            }
            IconKind.Sort -> {
                line(.32f, .19f, .32f, .81f); line(.32f, .19f, .16f, .36f); line(.32f, .19f, .48f, .36f)
                line(.68f, .81f, .68f, .19f); line(.68f, .81f, .52f, .64f); line(.68f, .81f, .84f, .64f)
            }
            IconKind.Back -> {
                line(.82f, .5f, .18f, .5f); line(.18f, .5f, .45f, .23f); line(.18f, .5f, .45f, .77f)
            }
            IconKind.ChevronBack -> {
                line(.68f, .12f, .32f, .5f); line(.32f, .5f, .68f, .88f)
            }
            IconKind.Forward -> {
                line(.32f, .12f, .68f, .5f); line(.68f, .5f, .32f, .88f)
            }
            IconKind.Calendar -> {
                val r = s * .12f
                drawRoundRect(
                    tint,
                    Offset(s * .14f, s * .2f),
                    Size(s * .72f, s * .67f),
                    androidx.compose.ui.geometry.CornerRadius(r),
                    style = Stroke(stroke)
                )
                line(.14f, .39f, .86f, .39f)
                line(.34f, .12f, .34f, .3f)
                line(.66f, .12f, .66f, .3f)
            }
            IconKind.Home -> {
                line(.12f, .48f, .5f, .15f); line(.5f, .15f, .88f, .48f); line(.2f, .44f, .2f, .88f)
                line(.2f, .88f, .8f, .88f); line(.8f, .88f, .8f, .44f); line(.43f, .88f, .43f, .62f)
                line(.43f, .62f, .58f, .62f); line(.58f, .62f, .58f, .88f)
            }
            IconKind.Collection -> {
                val r = s * .12f
                drawRoundRect(tint, Offset(s * .15f, s * .13f), Size(s * .7f, s * .74f), androidx.compose.ui.geometry.CornerRadius(r), style = Stroke(stroke))
                line(.18f, .35f, .82f, .35f); line(.32f, .5f, .68f, .5f); line(.32f, .66f, .68f, .66f)
            }
            IconKind.Spark -> {
                line(.5f, .05f, .5f, .95f); line(.05f, .5f, .95f, .5f); line(.18f, .18f, .82f, .82f); line(.82f, .18f, .18f, .82f)
                drawCircle(tint, s * .12f, style = Stroke(stroke))
            }
            IconKind.AiChat -> {
                drawRoundRect(
                    tint,
                    Offset(s * .1f, s * .12f),
                    Size(s * .8f, s * .65f),
                    androidx.compose.ui.geometry.CornerRadius(s * .18f),
                    style = Stroke(stroke)
                )
                line(.27f, .77f, .18f, .91f); line(.18f, .91f, .4f, .77f)
                line(.5f, .23f, .5f, .64f); line(.3f, .43f, .7f, .43f)
                line(.36f, .29f, .64f, .57f); line(.64f, .29f, .36f, .57f)
            }
            IconKind.Sun -> {
                drawCircle(tint, s * .22f, style = Stroke(stroke))
                line(.5f, .02f, .5f, .18f); line(.5f, .82f, .5f, .98f); line(.02f, .5f, .18f, .5f); line(.82f, .5f, .98f, .5f)
                line(.16f, .16f, .27f, .27f); line(.73f, .73f, .84f, .84f); line(.84f, .16f, .73f, .27f); line(.27f, .73f, .16f, .84f)
            }
            IconKind.Settings -> {
                drawCircle(tint, s * .25f, style = Stroke(stroke))
                line(.5f, .04f, .5f, .18f); line(.5f, .82f, .5f, .96f)
                line(.04f, .5f, .18f, .5f); line(.82f, .5f, .96f, .5f)
                line(.17f, .17f, .27f, .27f); line(.73f, .73f, .83f, .83f)
                line(.83f, .17f, .73f, .27f); line(.27f, .73f, .17f, .83f)
            }
            IconKind.EmptyNote -> {
                val corner = s * .12f
                drawRoundRect(
                    tint,
                    Offset(s * .2f, s * .1f),
                    Size(s * .6f, s * .8f),
                    androidx.compose.ui.geometry.CornerRadius(corner),
                    style = Stroke(stroke)
                )
                line(.59f, .11f, .59f, .32f)
                line(.59f, .32f, .79f, .32f)
                line(.34f, .49f, .66f, .49f)
                line(.34f, .64f, .57f, .64f)
            }
            IconKind.Photo -> {
                val radius = s * .09f
                drawRoundRect(
                    tint,
                    Offset(s * .12f, s * .17f),
                    Size(s * .76f, s * .66f),
                    androidx.compose.ui.geometry.CornerRadius(radius),
                    style = Stroke(stroke)
                )
                drawCircle(tint, radius = s * .075f, center = Offset(s * .68f, s * .36f))
                line(.2f, .73f, .41f, .5f)
                line(.41f, .5f, .55f, .64f)
                line(.55f, .64f, .65f, .54f)
                line(.65f, .54f, .81f, .72f)
            }
            IconKind.Edit -> {
                line(.24f, .72f, .68f, .28f)
                line(.68f, .28f, .78f, .38f)
                line(.24f, .72f, .2f, .84f)
                line(.2f, .84f, .32f, .8f)
                line(.62f, .34f, .72f, .44f)
            }
            IconKind.More -> {
                drawCircle(tint, s * .075f, Offset(s * .2f, s * .5f))
                drawCircle(tint, s * .075f, Offset(s * .5f, s * .5f))
                drawCircle(tint, s * .075f, Offset(s * .8f, s * .5f))
            }
        }
    }
}

@Composable
private fun BackgroundArt() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(NodaThemeState.resolve(Color(0xFFF2E7DB)), NodaThemeState.resolve(Color(0xFFF6EDE3)), NodaThemeState.resolve(Color(0xFFEAD9C7)))))
        drawCircle(NodaThemeState.resolve(Color(0xFFF2D4C7)).copy(alpha = .28f), radius = size.width * .48f, center = Offset(size.width * 1.03f, size.height * .18f))
        drawCircle(NodaThemeState.resolve(Color(0xFFFFFFFF)).copy(alpha = .16f), radius = size.width * .56f, center = Offset(size.width * .78f, size.height * .63f))
        drawCircle(NodaThemeState.resolve(Color(0xFFE9D2BE)).copy(alpha = .3f), radius = size.width * .4f, center = Offset(-size.width * .12f, size.height * .91f))
    }
}
