package dev.notes

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(navigationBarStyle = androidx.activity.SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT))
        window.isNavigationBarContrastEnforced = false
        val store = NoteStore.get(this)
        pendingOpen = intent.getStringExtra(NoteNotifier.EXTRA_NOTE_ID)
        setContent { NotesTheme { NotesApp(store, pendingOpen, onConsumed = { pendingOpen = null }) } }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingOpen = intent.getStringExtra(NoteNotifier.EXTRA_NOTE_ID)
    }

    private var pendingOpen by mutableStateOf<String?>(null)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NotesTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialExpressiveTheme(colorScheme = colors, motionScheme = MotionScheme.expressive(), content = content)
}

/** Monospace used in the editor (typed text); lists stay in the system proportional font. */
val EditorMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_medium, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono_medium, FontWeight.Bold),
)

/** Asks until when a note should stay flagged. Presets + a custom time-of-day picker. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlagDatePickerDialog(onPick: (Long) -> Unit, onDismiss: () -> Unit) {
    val timePickerState = rememberTimePickerState(initialHour = 20, initialMinute = 0, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Flag until") },
        text = {
            Column {
                listOf(
                    "Later today (8 pm)" to LocalDate.now().atTime(20, 0),
                    "Tonight (11 pm)" to LocalDate.now().atTime(23, 0),
                    "Tomorrow morning (9 am)" to LocalDate.now().plusDays(1).atTime(9, 0),
                    "Next week (Mon 9 am)" to LocalDate.now().plusDays(((8 - LocalDate.now().dayOfWeek.value) % 7).coerceAtLeast(1).toLong()).atTime(9, 0),
                ).forEach { (label, dt) ->
                    TextButton({ onPick(dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()) }) { Text(label) }
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text("Custom time today", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                TimePicker(timePickerState)
            }
        },
        confirmButton = {
            TextButton({
                val dt = LocalDate.now().atTime(timePickerState.hour, timePickerState.minute)
                onPick(dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
            }) { Text("Set") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun NotesApp(store: NoteStore, pendingOpen: String? = null, onConsumed: () -> Unit = {}) {
    var openId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(pendingOpen) {
        if (pendingOpen != null && store.get(pendingOpen) != null) openId = pendingOpen
        if (pendingOpen != null) onConsumed()
    }
    LaunchedEffect(Unit) { store.expireFlags() }
    val context = LocalContext.current
    val permission = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { }
    var pickFlagFor by remember { mutableStateOf<String?>(null) }
    fun toggleFlag(id: String) {
        if (Build.VERSION.SDK_INT >= 33 && store.get(id)?.flagged != true &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        // Unflagging is immediate; flagging asks until when.
        if (store.get(id)?.flagged == true) store.setFlag(id, false) else pickFlagFor = id
    }
    pickFlagFor?.let { id ->
        FlagDatePickerDialog(
            onPick = { untilMs -> store.setFlag(id, true, untilMs); pickFlagFor = null },
            onDismiss = { pickFlagFor = null },
        )
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun delete(note: Note) {
        store.remove(note.id)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            if (snackbar.showSnackbar("Note deleted", "Undo", duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed) store.restore(note)
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        val id = openId
        if (id == null) NoteList(store, snackbar, onOpen = { openId = it }, onFlag = ::toggleFlag)
        else Editor(store, id, onClose = { openId = null }, onFlag = ::toggleFlag, onDelete = { delete(it); openId = null })
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoteList(store: NoteStore, snackbar: SnackbarHostState, onOpen: (String) -> Unit, onFlag: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    val q = query.trim()
    val shown = store.notes
        .filter { q.isEmpty() || it.title.contains(q, true) || it.body.contains(q, true) }
        .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.edited })
    // Flagged with a future expiry shows under Upcoming; expired-or-not set flags stay in Flagged.
    val now = System.currentTimeMillis()
    val flagged = shown.filter { it.flagged && (it.flagUntil == 0L || it.flagUntil < now) }
    val upcoming = shown.filter { it.flagged && it.flagUntil >= now }
    val pinned = shown.filter { it.pinned && !it.flagged }
    val others = shown.filter { !it.pinned && !it.flagged }
    BackHandler(searching) { searching = false; query = "" }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onOpen(Note().id) }) { Icon(Icons.Default.Add, "New note") }
        },
    ) { pad ->
        Column(Modifier.padding(top = pad.calculateTopPadding())) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                if (searching) {
                    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
                    LaunchedEffect(Unit) { focus.requestFocus() }
                    TextField(
                        query, { query = it }, Modifier.weight(1f).focusRequester(focus), singleLine = true,
                        placeholder = { Text("Search notes") },
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = TextFieldDefaults.colors(focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent, unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, autoCorrectEnabled = true, imeAction = ImeAction.Search),
                    )
                    IconButton({ searching = false; query = "" }) { Icon(Icons.Default.Close, "Close search") }
                } else {
                    Text("Notes", Modifier.weight(1f), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                    IconButton({ searching = true }) { Icon(Icons.Default.Search, "Search") }
                }
            }
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text(if (q.isEmpty()) "No notes yet" else "No matching notes", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = pad.calculateBottomPadding() + 96.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("Flagged" to flagged, "Upcoming" to upcoming, "Starred" to pinned, "Others" to others).filter { it.second.isNotEmpty() }.let { groups ->
                        groups.forEach { (label, notes) ->
                            if (groups.size > 1) item(key = "label-$label") { SectionLabel(label, accent = label == "Flagged" || label == "Upcoming") }
                            items(notes, key = { it.id }) { NoteRow(it, store, onOpen, onFlag, accentColor = if (label == "Flagged") MaterialTheme.colorScheme.error else if (label == "Upcoming") MaterialTheme.colorScheme.tertiary else null) }
                        }
                    }
                }
            }
        }
    }
}

/** "until 3 h (Thu 20:00)"-style short deadline text. */
private fun humanDeadline(atMs: Long): String {
    val until = java.time.Instant.ofEpochMilli(atMs).atZone(java.time.ZoneId.systemDefault())
    val mins = java.time.Duration.between(java.time.ZonedDateTime.now(), until).toMinutes()
    val time = until.format(java.time.format.DateTimeFormatter.ofPattern("EEE HH:mm"))
    return when {
        mins < 60 -> "until ${mins.coerceAtLeast(1)} min"
        mins < 24 * 60 -> "until ${mins / 60} h ($time)"
        else -> "until ${(mins / (24 * 60))} d ($time)"
    }
}

@Composable
private fun SectionLabel(text: String, accent: Boolean = false) =
    Text(
        text,
        Modifier.padding(start = 8.dp, top = 8.dp, bottom = 2.dp),
        style = MaterialTheme.typography.labelLarge,
        color = if (accent) MaterialTheme.colorScheme.let { if (text == "Upcoming") it.tertiary else it.error } else MaterialTheme.colorScheme.primary,
    )

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteRow(note: Note, store: NoteStore, onOpen: (String) -> Unit, onFlag: (String) -> Unit, accentColor: Color? = null) {
    val off = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    Card(
        Modifier.fillMaxWidth().clickable { onOpen(note.id) },
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = when {
            accentColor == MaterialTheme.colorScheme.error -> MaterialTheme.colorScheme.errorContainer
            accentColor != null -> MaterialTheme.colorScheme.tertiaryContainer
            note.pinned -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    note.title.ifBlank { note.body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty() },
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (note.title.isNotBlank() && note.body.isNotBlank()) Text(
                    note.body.replace('\n', ' '), Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                if (note.flagUntil > 0) Text(
                    humanDeadline(note.flagUntil), Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Default.Notifications, if (note.flagged) "Unflag" else "Flag",
                Modifier.padding(start = 8.dp).size(24.dp).combinedClickable(onClick = { onFlag(note.id) }),
                tint = if (note.flagged) MaterialTheme.colorScheme.primary else off,
            )
            Icon(
                Icons.Default.Star, if (note.pinned) "Unstar" else "Star",
                Modifier.padding(start = 12.dp).size(24.dp).combinedClickable(onClick = { store.togglePin(note.id) }),
                tint = if (note.pinned) MaterialTheme.colorScheme.primary else off,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Editor(store: NoteStore, id: String, onClose: () -> Unit, onFlag: (String) -> Unit, onDelete: (Note) -> Unit) {
    val existing = remember { store.get(id) }
    // One field: the first line is the title, everything after it is the body.
    var value by remember { mutableStateOf(TextFieldValue(existing?.let { if (it.body.isBlank()) it.title else it.title + "\n" + it.body } ?: "")) }
    val text = value.text
    val title = text.substringBefore('\n')
    val body = if ('\n' in text) text.substringAfter('\n') else ""
    val pinned = store.get(id)?.pinned ?: false
    val flagged = store.get(id)?.flagged ?: false
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { if (existing == null) focus.requestFocus() }

    fun save() = store.upsert((store.get(id) ?: Note(id = id)).copy(title = title, body = body))
    // Debounced autosave while typing.
    LaunchedEffect(text) { delay(500); save() }
    BackHandler { save(); onClose() }

    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                IconButton({ save(); onClose() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                Text(
                    title.ifBlank { "New note" },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val clear = TextFieldDefaults.colors(
            focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent, unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent, unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
        )
        val onSurface = MaterialTheme.colorScheme.onSurface
        // Title gets a taller line so the body visually separates; mono fixes the caret to the glyph height.
        val titleStyle = MaterialTheme.typography.headlineSmall.toSpanStyle()
            .copy(fontFamily = EditorMono, fontWeight = FontWeight.SemiBold)
        val primary = MaterialTheme.colorScheme.primary
        // Line height derives from the (font-scale-aware) font size so large-text users never clip glyphs.
        val bodyStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = EditorMono, lineHeight = MaterialTheme.typography.bodyLarge.fontSize * 1.6, color = onSurface)
        // Body text kept full onSurface; only markers get muted (≥ 60% alpha ≈ 3:1 contrast).
        val transformation = remember(titleStyle, primary, onSurface) { noteTransformation(titleStyle, primary, onSurface.copy(alpha = 0.62f)) }
        val currentValue by rememberUpdatedState(value)
        var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val minHeight = maxHeight
            Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                BasicTextField(
                    value, { value = applyListRules(value, it) },
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = minHeight)
                        .focusRequester(focus)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .pointerInput(Unit) {
                            // Tapping a checkbox marker toggles it instead of moving the cursor.
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                val l = layout ?: return@awaitEachGesture
                                val t = currentValue.text
                                val offset = l.getOffsetForPosition(down.position).coerceIn(0, t.length)
                                val lineStart = t.lastIndexOf('\n', offset - 1) + 1
                                if (lineStart == 0 || lineStart >= t.length || (t[lineStart] != CHECK_OFF && t[lineStart] != CHECK_ON)) return@awaitEachGesture
                                val box = l.getBoundingBox(lineStart)
                                val row = l.getLineForOffset(lineStart)
                                // Generous target: the marker plus some space after it, across the full line height.
                                if (down.position.x > box.right + 28.dp.toPx() || down.position.y < l.getLineTop(row) || down.position.y > l.getLineBottom(row)) return@awaitEachGesture
                                down.consume()
                                val up = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
                                up.consume()
                                toggleCheckboxAt(currentValue.text, lineStart)?.let { value = currentValue.copy(text = it) }
                            }
                        },
                    textStyle = bodyStyle,
                    cursorBrush = SolidColor(primary),
                    visualTransformation = transformation,
                    onTextLayout = { layout = it },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, autoCorrectEnabled = true),
                    decorationBox = { inner ->
                        Box {
                            if (text.isEmpty()) Column {
                                Text("Title", style = MaterialTheme.typography.headlineSmall.copy(fontFamily = EditorMono, fontWeight = FontWeight.SemiBold, lineHeight = MaterialTheme.typography.headlineSmall.fontSize * 1.6), color = onSurface.copy(alpha = 0.55f))
                                Text("Type your note here", Modifier.padding(top = 8.dp), color = onSurface.copy(alpha = 0.55f))
                            }
                            inner()
                        }
                    },
                )
            }
        }
    }
    // Floating toolbar riding above the keyboard: quick actions out of the top row.
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = Modifier
            .align(androidx.compose.ui.Alignment.BottomCenter)
            .padding(bottom = 16.dp),
            floatingActionButton = {
                SmallFloatingActionButton(onClick = { save(); onFlag(id) }) {
                    Icon(Icons.Default.Notifications, if (flagged) "Unflag" else "Flag", tint = if (flagged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        ) {
            IconButton({ save(); store.togglePin(id) }) {
                Icon(Icons.Default.Star, if (pinned) "Unstar" else "Star", tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton({ save(); onDelete(store.get(id) ?: Note(id = id, title = title, body = body)) }) {
                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

