package com.noda.notes

import android.content.res.Configuration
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Paper = Color(0xFFF4E9DD)
private val Ink = Color(0xFF332F2E)
private val MutedInk = Color(0xFF82736A)
private val Accent = Color(0xFFE95B52)
private val CardBorder = Color(0xFFE2D3C5)

private data class NotePreview(
    val collection: String,
    val title: String,
    val excerpt: String,
    val date: String,
    val hasImage: Boolean = false,
    val daysAgo: Int = 0
)

private val previewNotes = listOf(
    NotePreview(
        collection = "Личное",
        title = "Идеи для тихого утра",
        excerpt = "Кофе, открытое окно и десять минут без спешки.",
        date = "сегодня"
    ),
    NotePreview(
        collection = "Чтение",
        title = "Заметки о хороших книгах",
        excerpt = "Собирать понравившиеся мысли и возвращаться к ним позже.",
        date = "вчера",
        hasImage = true,
        daysAgo = 1
    ),
    NotePreview(
        collection = "Работа",
        title = "План на следующую неделю",
        excerpt = "Сначала определить главное, потом оставить место для неожиданного.",
        date = "10 дней назад",
        daysAgo = 10
    ),
    NotePreview(
        collection = "Идеи",
        title = "Небольшой список мест",
        excerpt = "Книжный магазин у парка, новая кофейня и длинный маршрут домой.",
        date = "12 дней назад",
        daysAgo = 12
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
    val userNotes = remember { androidx.compose.runtime.mutableStateListOf<NotePreview>() }
    var showNoteEditor by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("Заметки") }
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
    val allNotes = remember(userNotes.size) { userNotes.toList() + previewNotes }
    val collections = remember(allNotes) { allNotes.map { it.collection }.distinct() }
    val notes = remember(allNotes, query, sortNewestFirst, selectedCollections, onlyWithImages, selectedStartDate, selectedEndDate) {
        val filtered = allNotes.filter {
            val matchesQuery = query.isBlank() || it.title.contains(query, ignoreCase = true) ||
                it.excerpt.contains(query, ignoreCase = true)
            val matchesCollection = selectedCollections.isEmpty() || it.collection in selectedCollections
            val matchesImageFilter = !onlyWithImages || it.hasImage
            val noteDate = utcTodayStartMillis() - it.daysAgo * MILLIS_PER_DAY
            val matchesDate = (selectedStartDate == null || noteDate >= selectedStartDate!!) &&
                (selectedEndDate == null || noteDate < selectedEndDate!! + MILLIS_PER_DAY)
            matchesQuery && matchesCollection && matchesImageFilter && matchesDate
        }
        if (sortNewestFirst) filtered else filtered.reversed()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
    ) {
        val horizontal = 20.dp
        Box(modifier = Modifier.fillMaxSize()) {
            BackgroundArt()
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                        .padding(horizontal = horizontal)
                ) {
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ТВОИ ЗАМЕТКИ",
                            color = Color(0xFF9B8275),
                            fontSize = 12.sp,
                            letterSpacing = 2.2.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE9D9C9))
                                .border(1.dp, Color(0xFFD8C5B4), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("И", color = Color(0xFF6D5142), fontSize = 22.sp, fontFamily = FontFamily.Serif)
                        }
                    }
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
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFFFFF8F1).copy(alpha = 0.9f))
                                .border(1.dp, CardBorder, RoundedCornerShape(15.dp))
                                .clickable { sortNewestFirst = !sortNewestFirst }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconMark(
                                kind = IconKind.Sort,
                                tint = Color(0xFF66564D),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (sortNewestFirst) "  Сначала новые⌄" else "  Сначала старые⌄",
                                color = MutedInk,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = horizontal,
                        end = horizontal,
                        top = 0.dp,
                        bottom = 92.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(notes) { note -> NoteCard(note) }
                    if (notes.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillParentMaxSize()
                                    .padding(bottom = 80.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEADFD4)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconMark(
                                        kind = IconKind.EmptyNote,
                                        tint = Color(0xFF9A887B),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = "Ничего не найдено",
                                    color = Ink,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = if (query.isNotBlank()) "Попробуйте изменить запрос" else "Попробуйте изменить фильтры",
                                    color = MutedInk,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 20.dp,
                        bottom = 60.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp
                    )
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Accent)
                    .clickable { showNoteEditor = true }
            ) {
                Canvas(Modifier.fillMaxSize().padding(19.dp)) {
                    val stroke = 2.5.dp.toPx()
                    drawLine(Color.White, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), stroke, StrokeCap.Round)
                    drawLine(Color.White, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), stroke, StrokeCap.Round)
                }
            }

            BottomBar(
                selected = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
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
        if (showNoteEditor) {
            NoteEditorScreen(
                collections = collections,
                availableNotes = allNotes,
                onBack = { showNoteEditor = false },
                onSave = { title, body ->
                    userNotes.add(
                        0,
                        NotePreview(
                            collection = "Личное",
                            title = title,
                            excerpt = body,
                            date = "сегодня"
                        )
                    )
                    showNoteEditor = false
                }
            )
        }
    }
}

@Composable
private fun NoteEditorScreen(
    collections: List<String>,
    availableNotes: List<NotePreview>,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedCollections by remember { mutableStateOf(emptySet<String>()) }
    var selectedLinks by remember { mutableStateOf(emptySet<String>()) }
    var dialog by remember { mutableStateOf<String?>(null) }
    val now = remember { SimpleDateFormat("d MMMM yyyy · HH:mm", Locale.forLanguageTag("ru")).format(Date()) }

    Box(modifier = Modifier.fillMaxSize().background(Paper)) {
        BackgroundArt()
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .height(56.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onBack)
                        .padding(end = 16.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconMark(IconKind.ChevronBack, Color(0xFFB96859), Modifier.size(19.dp))
                    Text("  Заметки", color = Color(0xFFB96859), fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "Сохранить",
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .clickable { if (title.isNotBlank() || body.isNotBlank()) onSave(title.ifBlank { "Без названия" }, body) }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    color = Color(0xFFB96859), fontSize = 14.sp, fontWeight = FontWeight.Medium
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
                            color = Ink, fontFamily = FontFamily.Serif, fontSize = 23.sp, lineHeight = 30.sp
                        ),
                        decorationBox = { field ->
                            Box {
                                if (title.isEmpty()) Text("Название заметки...", color = Color(0xFF806C60), fontSize = 22.sp, lineHeight = 29.sp, fontFamily = FontFamily.Serif)
                                field()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(now, color = Color(0xFF75645A), fontSize = 11.sp)
                        if (body.isNotEmpty()) {
                            Text("   ${body.length} символов", color = Color(0xFF75645A), fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Box(modifier = Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(min = 220.dp)) {
                        BasicTextField(
                            value = body,
                            onValueChange = { body = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFF514740), fontSize = 15.sp, lineHeight = 23.sp),
                            decorationBox = { field ->
                                Box {
                                    if (body.isEmpty()) Text("Текст заметки...", color = Color(0xFF806C60), fontSize = 14.sp)
                                    field()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        EditorPhotoButton { dialog = "Фото" }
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
                        color = Color(0xFFA48F80),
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
                    Text("Пока нет связанных заметок", modifier = Modifier.fillMaxWidth(), color = Color(0xFFA48F80), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                } else EditorChips(selectedLinks.toList()) { value -> selectedLinks -= value }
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
                    containerColor = Color(0xFFFFFAF5)
                )
            }
        }
    }
}

@Composable
private fun EditorPhotoButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8EFE6)).border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        IconMark(IconKind.Photo, Color(0xFF806C60), Modifier.size(20.dp))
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
            color = Color(0xFFBD5149), fontSize = 14.sp, fontWeight = FontWeight.Medium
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
                            .clip(CircleShape).background(Color(0xFFFFFAF5))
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
private fun ChoiceDialog(title: String, choices: List<String>, selected: Set<String>, onChange: (Set<String>) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
        containerColor = Color(0xFFFFFAF5)
    )
}

@Composable
private fun SearchField(
    query: String,
    hasActiveFilters: Boolean,
    onQueryChange: (String) -> Unit,
    onOpenFilters: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFFFFBF7))
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconMark(kind = IconKind.Search, tint = Color(0xFF716258), modifier = Modifier.size(22.dp))
        Box(modifier = Modifier.weight(1f).padding(horizontal = 13.dp)) {
            if (query.isEmpty()) {
                Text("Найти заметку, идею или ссылку", color = Color(0xFF817F7D), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            IconMark(kind = IconKind.Filter, tint = Color(0xFF66564D), modifier = Modifier.size(22.dp))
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
                    color = Color(0xFF76685F),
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
                        .background(Color(0xFFFFFBF7))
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
                                    .background(if (selected) Color(0xFFEDE6DE) else Color(0xFFFFFBF7))
                                    .border(
                                        1.dp,
                                        if (selected) Color(0xFFB7A698) else CardBorder,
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
                        .background(Color(0xFFFFFBF7))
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
                .background(Color(0xFF373331))
                .clickable(onClick = onApply),
            contentAlignment = Alignment.Center
        ) {
            Text("Показать заметки", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }

        if (showDatePicker) {
            val russianConfiguration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("ru"))
            }
            val russianContext = LocalContext.current.createConfigurationContext(russianConfiguration)
            val datePickerColors = DatePickerDefaults.colors(
                containerColor = Color(0xFFFFFBF7),
                titleContentColor = Ink,
                headlineContentColor = Ink,
                weekdayContentColor = MutedInk,
                subheadContentColor = MutedInk,
                navigationContentColor = Ink,
                dayContentColor = Ink,
                selectedDayContainerColor = Color(0xFF373331),
                selectedDayContentColor = Color.White,
                dayInSelectionRangeContainerColor = Color(0xFFE8E1D9),
                dayInSelectionRangeContentColor = Ink,
                todayDateBorderColor = Color(0xFF8A7568),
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
            .background(if (selected) Color(0xFF5D554F) else Color.Transparent)
            .border(
                1.dp,
                if (selected) Color(0xFF5D554F) else Color(0xFFB9ACA2),
                RoundedCornerShape(6.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) Text("✓", color = Color.White, fontSize = 13.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun NoteCard(note: NotePreview) {
    val shape = RoundedCornerShape(29.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = shape,
                clip = false
            )
            .clip(shape)
            .background(Color(0xFFFFFAF5).copy(alpha = 0.96f))
            .border(1.dp, CardBorder, shape)
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            text = note.collection,
            color = Color(0xFF92786A),
            fontSize = 13.sp,
            fontFamily = FontFamily.Serif
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = note.title,
            color = Ink,
            fontSize = 24.sp,
            lineHeight = 29.sp,
            fontFamily = FontFamily.Serif,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = note.excerpt,
            color = MutedInk,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = note.date,
            modifier = Modifier.align(Alignment.End),
            color = Color(0xFFA38A7B),
            fontSize = 12.sp,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
private fun BottomBar(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val tabs = listOf(
        Triple("Заметки", IconKind.Home, "Заметки"),
        Triple("Коллекции", IconKind.Collection, "Коллекции"),
        Triple("AI", IconKind.Spark, "AI"),
        Triple("Настройки", IconKind.Sun, "Настройки")
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF353333))
            .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
            .height(60.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tabs.forEach { (label, icon, title) ->
            val active = selected == label
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable { onSelect(label) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconMark(kind = icon, tint = if (active) Accent else Color(0xFFB7A9A1), modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(5.dp))
                Text(title, color = if (active) Accent else Color(0xFFB7A9A1), fontSize = 11.sp)
            }
        }
    }
}

private enum class IconKind { Search, Filter, Sort, Back, ChevronBack, Calendar, Home, Collection, Spark, Sun, EmptyNote, Photo }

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
            IconKind.Sun -> {
                drawCircle(tint, s * .22f, style = Stroke(stroke))
                line(.5f, .02f, .5f, .18f); line(.5f, .82f, .5f, .98f); line(.02f, .5f, .18f, .5f); line(.82f, .5f, .98f, .5f)
                line(.16f, .16f, .27f, .27f); line(.73f, .73f, .84f, .84f); line(.84f, .16f, .73f, .27f); line(.27f, .73f, .16f, .84f)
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
        }
    }
}

@Composable
private fun BackgroundArt() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFFF2E7DB), Color(0xFFF6EDE3), Color(0xFFEAD9C7))))
        drawCircle(Color(0xFFF2D4C7).copy(alpha = .28f), radius = size.width * .48f, center = Offset(size.width * 1.03f, size.height * .18f))
        drawCircle(Color(0xFFFFFFFF).copy(alpha = .16f), radius = size.width * .56f, center = Offset(size.width * .78f, size.height * .63f))
        drawCircle(Color(0xFFE9D2BE).copy(alpha = .3f), radius = size.width * .4f, center = Offset(-size.width * .12f, size.height * .91f))
    }
}
