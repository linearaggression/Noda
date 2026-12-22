package com.noda.notes

import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material3.Icon
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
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
    val daysAgo: Int = 0,
    val relatedTitles: Set<String> = emptySet(),
    val imageUri: String? = null,
    val collectionNames: Set<String> = setOf(collection)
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
    var creationDraftTitle by remember { mutableStateOf<String?>(null) }
    val replacedPreviewTitles = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    var openedNote by remember { mutableStateOf<NotePreview?>(null) }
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
    val allNotes = remember(userNotes.toList()) {
        val saved = userNotes.toList()
        saved + previewNotes.filterNot { preview -> preview.title in replacedPreviewTitles || saved.any { it.title == preview.title } }
    }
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
            if (selectedTab == "Коллекции") {
                CollectionsScreen(
                    notes = allNotes,
                    modifier = Modifier.fillMaxSize()
                )
            } else Column(modifier = Modifier.fillMaxSize()) {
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
                    items(notes) { note -> NoteCard(note, onClick = { openedNote = note }) }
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
                    .clickable { if (selectedTab == "Заметки") showNoteEditor = true }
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
                initialNote = null,
                onBack = { showNoteEditor = false; creationDraftTitle = null },
                onSave = { saved ->
                    creationDraftTitle?.let { previous -> userNotes.removeAll { it.title == previous } }
                    creationDraftTitle = saved.title
                    userNotes.add(0, saved)
                }
            )
        }
        openedNote?.let { note ->
            NoteViewScreen(note, allNotes.filter { it.title in note.relatedTitles }.ifEmpty { allNotes.filter { it.title != note.title }.take(2) },
                collections = collections,
                availableNotes = allNotes.filterNot { it.title == note.title },
                onBack = { openedNote = null },
                onOpenNote = { openedNote = it },
                onSave = { sourceTitle, previousTitle, saved ->
                    replacedPreviewTitles.add(sourceTitle)
                    userNotes.removeAll { it.title == previousTitle }
                    userNotes.add(0, saved)
                })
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
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { hasImage = true; imageUri = uri.toString() }
    }
    LaunchedEffect(title, body, selectedCollections, selectedLinks, hasImage, imageUri) {
        if (title.isNotBlank() || body.isNotBlank() || initialNote != null) onSave(NotePreview(
            selectedCollections.firstOrNull() ?: "Личное",
            title.ifBlank { "Без названия" },
            body,
            initialNote?.date ?: "сегодня",
            hasImage,
            initialNote?.daysAgo ?: 0,
            selectedLinks,
            imageUri,
            selectedCollections.ifEmpty { setOf("Личное") }
        ))
    }

    Box(modifier = Modifier.fillMaxSize().background(Paper)) {
        BackgroundArt()
        Column(modifier = Modifier.fillMaxSize()) {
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
                    IconMark(IconKind.ChevronBack, Color(0xFFB96859), Modifier.size(19.dp))
                    Text("  Заметки", color = Color(0xFFB96859), fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                listOf(Icons.Filled.AutoAwesome, Icons.Filled.Edit, Icons.Filled.MoreHoriz).forEach { icon ->
                    Box(
                        modifier = Modifier.padding(start = 8.dp).size(42.dp).clip(CircleShape)
                            .background(Color(0xFFFFFBF7)).border(1.dp, CardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, contentDescription = null, tint = MutedInk, modifier = Modifier.size(21.dp)) }
                }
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
                                if (title.isEmpty()) Text("Название заметки...", color = Color(0xFF806C60), fontSize = 28.sp, lineHeight = 33.sp, fontFamily = FontFamily.Serif)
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
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif),
                            decorationBox = { field ->
                                Box {
                                    if (body.isEmpty()) Text("Текст заметки...", color = Color(0xFF806C60), fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif)
                                    field()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        EditorPhotoButton { photoPicker.launch("image/*") }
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
private fun NoteCard(note: NotePreview, onClick: () -> Unit) {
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
            .clickable(onClick = onClick)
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
private fun NoteViewScreen(
    note: NotePreview,
    relatedNotes: List<NotePreview>,
    collections: List<String>,
    availableNotes: List<NotePreview>,
    onBack: () -> Unit,
    onOpenNote: (NotePreview) -> Unit,
    onSave: (String, String, NotePreview) -> Unit
) {
    var isEditing by remember(note.title) { mutableStateOf(false) }
    var title by remember(note.title) { mutableStateOf(note.title) }
    var body by remember(note.title) { mutableStateOf(note.excerpt) }
    var selectedCollections by remember(note.title) { mutableStateOf(note.collectionNames) }
    var selectedLinks by remember(note.title) { mutableStateOf(note.relatedTitles) }
    var hasImage by remember(note.title) { mutableStateOf(note.hasImage) }
    var imageUri by remember(note.title) { mutableStateOf(note.imageUri) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var lastSavedTitle by remember(note.title) { mutableStateOf(note.title) }
    var hasEdited by remember(note.title) { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { hasImage = true; imageUri = uri.toString() }
    }
    LaunchedEffect(isEditing, title, body, selectedCollections, selectedLinks, hasImage, imageUri) {
        if (isEditing) {
            val edited = NotePreview(
                selectedCollections.firstOrNull() ?: "Личное", title.ifBlank { "Без названия" }, body,
                note.date, hasImage, note.daysAgo, selectedLinks, imageUri,
                selectedCollections.ifEmpty { setOf("Личное") }
            )
            val previousTitle = lastSavedTitle
            lastSavedTitle = edited.title
            onSave(note.title, previousTitle, edited)
        }
    }
    val date = remember(note) {
        val daysAgo = note.daysAgo
        when (daysAgo) {
            0 -> "Сегодня"
            1 -> "Вчера"
            else -> "$daysAgo дней назад"
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(Paper)) {
        BackgroundArt()
        Column(modifier = Modifier.fillMaxSize()) {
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
                    IconMark(IconKind.ChevronBack, Color(0xFFB96859), Modifier.size(19.dp))
                    Text("  Заметки", color = Color(0xFFB96859), fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                listOf(Icons.Filled.AutoAwesome, if (isEditing) Icons.AutoMirrored.Filled.MenuBook else Icons.Filled.Edit, Icons.Filled.MoreHoriz).forEachIndexed { index, icon ->
                    Box(
                        modifier = Modifier.padding(start = 8.dp).size(42.dp).clip(CircleShape)
                            .background(Color(0xFFFFFBF7)).border(1.dp, CardBorder, CircleShape)
                            .clickable { if (index == 1) { isEditing = !isEditing; hasEdited = true } },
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
                    decorationBox = { inner -> Box { if (isEditing && title.isEmpty()) Text("Название заметки...", color = Color(0xFF806C60), fontSize = 28.sp, lineHeight = 33.sp, fontFamily = FontFamily.Serif); inner() } },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(date, color = MutedInk, fontSize = 14.sp)
                    if (isEditing && body.isNotEmpty()) Text("   ${body.length} символов", color = Color(0xFF75645A), fontSize = 11.sp)
                }
                Spacer(Modifier.height(24.dp))
                BasicTextField(
                    value = body,
                    onValueChange = { if (isEditing) body = it },
                    readOnly = !isEditing,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif),
                    decorationBox = { inner -> Box { if (body.isEmpty()) Text(if (isEditing) "Текст заметки..." else "В этой заметке пока нет текста.", color = if (isEditing) Color(0xFF806C60) else Ink, fontSize = 18.sp, lineHeight = 27.sp, fontFamily = FontFamily.Serif); inner() } },
                    modifier = Modifier.fillMaxWidth()
                )
                if (isEditing) {
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { EditorPhotoButton { photoPicker.launch("image/*") } }
                }
                if (hasImage) {
                    Spacer(Modifier.height(24.dp))
                    val context = LocalContext.current
                    val bitmap = remember(imageUri) {
                        imageUri?.let { uri ->
                            runCatching { context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
                        }
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFE7D7C6)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bitmap != null) {
                            Image(bitmap, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        } else IconMark(IconKind.Photo, Color(0xFF9C8474), Modifier.size(42.dp))
                    }
                }
                Spacer(Modifier.height(30.dp))
                if (isEditing) EditorSectionHeader("В коллекциях", "+ Добавить") { dialog = "collections" }
                else Text("В коллекциях", color = Ink, fontSize = 24.sp, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(10.dp))
                if (isEditing) {
                    if (selectedCollections.isNotEmpty()) EditorChips(selectedCollections.toList()) { selectedCollections -= it }
                    else Text("Пока нет выбранных коллекций", modifier = Modifier.fillMaxWidth(), color = Color(0xFFA48F80), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedCollections.forEach { CollectionPill(it) }
                }
                if (isEditing || relatedNotes.isNotEmpty()) {
                    Spacer(Modifier.height(30.dp))
                    if (isEditing) EditorSectionHeader("Связанные заметки", "+ Добавить") { dialog = "links" }
                    else Text("Связанные заметки", color = Ink, fontSize = 24.sp, fontFamily = FontFamily.Serif)
                    Spacer(Modifier.height(10.dp))
                    val shownRelated = if (isEditing || hasEdited) availableNotes.filter { it.title in selectedLinks } else relatedNotes
                    if (shownRelated.isNotEmpty()) shownRelated.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { related ->
                                RelatedNoteCard(related, { onOpenNote(related) }, modifier = Modifier.weight(1f))
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                    } else if (isEditing) Text("Пока нет связанных заметок", modifier = Modifier.fillMaxWidth(), color = Color(0xFFA48F80), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
    }
}

@Composable
private fun RelatedNoteCard(
    note: NotePreview,
    onClick: () -> Unit,
    canRemove: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.heightIn(min = 112.dp)
            .clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFFAF5))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFB6A8C5)))
            if (canRemove) {
                Spacer(Modifier.weight(1f))
                Text("×", color = MutedInk, fontSize = 19.sp, lineHeight = 20.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            note.title,
            color = Ink,
            fontSize = 15.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(7.dp))
        Text(note.collection, color = MutedInk, fontSize = 12.sp)
    }
}

@Composable
private fun CollectionPill(label: String) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(24.dp)).background(Color(0xFFFFF8F1))
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp)).padding(horizontal = 14.dp, vertical = 8.dp)
    ) { Text(label, color = MutedInk, fontSize = 14.sp, fontFamily = FontFamily.Serif) }
}

@Composable
private fun CollectionsScreen(notes: List<NotePreview>, modifier: Modifier = Modifier) {
    val palette = listOf(
        Color(0xFFEBD6C8), Color(0xFFE9E6D0), Color(0xFFD4E3DF),
        Color(0xFFE2DAE8), Color(0xFFD8E5D9)
    )
    val names = listOf("Идеи", "Личное", "Места", "Работа", "Чтение")
    var alphabetical by remember { mutableStateOf(true) }
    val collections = names.mapIndexed { index, name ->
        Triple(name, notes.count { name in it.collectionNames }, palette[index])
    }.let { if (alphabetical) it.sortedBy { item -> item.first } else it }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("ТВОИ КОЛЛЕКЦИИ", color = Color(0xFF9B8275), fontSize = 12.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.Medium)
                Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE9D9C9)).border(1.dp, Color(0xFFD8C5B4), CircleShape), contentAlignment = Alignment.Center) {
                    Text("И", color = Color(0xFF6D5142), fontSize = 20.sp, fontFamily = FontFamily.Serif)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFF8F1).copy(alpha = .92f))
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp)).clickable { alphabetical = !alphabetical }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconMark(IconKind.Sort, Color(0xFF806D61), Modifier.size(18.dp))
                Text(if (alphabetical) "  По названию" else "  По умолчанию", color = MutedInk, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, end = 18.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(collections.chunked(2)) { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEachIndexed { index, item ->
                        CollectionCard(item.first, item.second, item.third, patternIndex = collections.indexOf(item), modifier = Modifier.weight(1f))
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CollectionCard(name: String, noteCount: Int, color: Color, patternIndex: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.height(140.dp).clip(RoundedCornerShape(24.dp)).background(color)
            .border(1.dp, color.copy(alpha = .88f), RoundedCornerShape(24.dp))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val line = color.copy(red = (color.red * .66f).coerceAtMost(1f), green = (color.green * .66f).coerceAtMost(1f), blue = (color.blue * .66f).coerceAtMost(1f), alpha = .32f)
            val w = size.width; val h = size.height
            when (patternIndex % 5) {
                0 -> {
                    drawArc(line, 185f, 170f, false, Offset(w * .16f, h * .03f), androidx.compose.ui.geometry.Size(w * .52f, h * .68f), style = Stroke(1.4.dp.toPx()))
                    drawArc(line, 205f, 125f, false, Offset(w * .22f, h * .09f), androidx.compose.ui.geometry.Size(w * .40f, h * .53f), style = Stroke(1.dp.toPx()))
                    drawOval(line, Offset(w * .20f, h * .22f), androidx.compose.ui.geometry.Size(w * .24f, h * .13f))
                    drawCircle(line, 2.5.dp.toPx(), Offset(w * .76f, h * .25f)); drawCircle(line, 2.dp.toPx(), Offset(w * .80f, h * .55f))
                    drawLine(line, Offset(w * .38f, h * .79f), Offset(w * .63f, h * .12f), 1.dp.toPx())
                }
                1 -> {
                    drawOval(line, Offset(w * .48f, h * .12f), androidx.compose.ui.geometry.Size(w * .43f, h * .28f), style = Stroke(1.3.dp.toPx()))
                    drawOval(line, Offset(w * .55f, h * .17f), androidx.compose.ui.geometry.Size(w * .32f, h * .18f), style = Stroke(1.dp.toPx()))
                    drawLine(line, Offset(w * .17f, h * .66f), Offset(w * .84f, h * .13f), 1.dp.toPx())
                    drawLine(line, Offset(w * .44f, h * .51f), Offset(w * .79f, h * .24f), 1.dp.toPx())
                    drawCircle(line, 2.dp.toPx(), Offset(w * .25f, h * .35f)); drawCircle(line, 1.5.dp.toPx(), Offset(w * .34f, h * .43f))
                }
                2 -> {
                    drawOval(line, Offset(w * .46f, h * .12f), androidx.compose.ui.geometry.Size(w * .46f, h * .47f), style = Stroke(1.2.dp.toPx()))
                    drawOval(line, Offset(w * .51f, h * .21f), androidx.compose.ui.geometry.Size(w * .35f, h * .24f), style = Stroke(1.dp.toPx()))
                    drawLine(line, Offset(w * .12f, h * .70f), Offset(w * .77f, h * .18f), 1.2.dp.toPx())
                    drawOval(line, Offset(w * .57f, h * .31f), androidx.compose.ui.geometry.Size(w * .31f, h * .1f), style = Stroke(1.dp.toPx()))
                    drawCircle(line, 2.5.dp.toPx(), Offset(w * .27f, h * .40f)); drawCircle(line, 2.dp.toPx(), Offset(w * .38f, h * .63f))
                }
                3 -> {
                    drawArc(line, 180f, 180f, false, Offset(w * .27f, h * .10f), androidx.compose.ui.geometry.Size(w * .58f, h * .55f), style = Stroke(1.3.dp.toPx()))
                    drawArc(line, 190f, 155f, false, Offset(w * .33f, h * .17f), androidx.compose.ui.geometry.Size(w * .46f, h * .43f), style = Stroke(1.dp.toPx()))
                    drawLine(line, Offset(w * .12f, h * .25f), Offset(w * .87f, h * .25f), 1.dp.toPx())
                    drawRoundRect(line, Offset(w * .24f, h * .34f), androidx.compose.ui.geometry.Size(w * .10f, w * .10f), androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()), style = Stroke(1.dp.toPx()))
                    drawCircle(line, 2.dp.toPx(), Offset(w * .50f, h * .38f))
                }
                else -> {
                    val stem = androidx.compose.ui.graphics.Path().apply { moveTo(w * .38f, h * .13f); cubicTo(w * .43f, h * .36f, w * .61f, h * .53f, w * .78f, h * .67f) }
                    drawPath(stem, line, style = Stroke(1.2.dp.toPx()))
                    repeat(5) { i ->
                        val x = w * (.35f + i * .075f); val y = h * (.18f + i * .085f)
                        val side = if (i % 2 == 0) -1f else 1f
                        drawOval(line, Offset(x + side * w * .045f, y), androidx.compose.ui.geometry.Size(w * .17f, h * .11f), style = Stroke(1.1.dp.toPx()))
                    }
                    drawCircle(line, 2.dp.toPx(), Offset(w * .77f, h * .72f)); drawCircle(line, 1.5.dp.toPx(), Offset(w * .24f, h * .24f))
                }
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(name, color = Ink, fontSize = 25.sp, lineHeight = 29.sp, fontFamily = FontFamily.Serif, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text("$noteCount ${if (noteCount == 1) "заметка" else if (noteCount in 2..4) "заметки" else "заметок"}", color = Color(0xFF76675D), fontSize = 13.sp)
        }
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

private enum class IconKind { Search, Filter, Sort, Back, ChevronBack, Calendar, Home, Collection, Spark, Sun, EmptyNote, Photo, Edit, More }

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
        drawRect(Brush.verticalGradient(listOf(Color(0xFFF2E7DB), Color(0xFFF6EDE3), Color(0xFFEAD9C7))))
        drawCircle(Color(0xFFF2D4C7).copy(alpha = .28f), radius = size.width * .48f, center = Offset(size.width * 1.03f, size.height * .18f))
        drawCircle(Color(0xFFFFFFFF).copy(alpha = .16f), radius = size.width * .56f, center = Offset(size.width * .78f, size.height * .63f))
        drawCircle(Color(0xFFE9D2BE).copy(alpha = .3f), radius = size.width * .4f, center = Offset(-size.width * .12f, size.height * .91f))
    }
}
