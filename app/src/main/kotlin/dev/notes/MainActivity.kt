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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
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
        if (id == null) NoteList(store, snackbar, onOpen = { openId = it }, onFlag = ::toggleFlag, onDelete = ::delete)
        else Editor(store, id, onClose = { openId = null }, onFlag = ::toggleFlag, onDelete = { delete(it); openId = null })
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoteList(store: NoteStore, snackbar: SnackbarHostState, onOpen: (String) -> Unit, onFlag: (String) -> Unit, onDelete: (Note) -> Unit) {
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    val q = query.trim()
    val shown = store.notes
        .filter { q.isEmpty() || it.title.contains(q, true) || it.body.contains(q, true) }
        .sortedWith(compareByDescending<Note> { it.edited })
    // Flagged with a future expiry shows under Upcoming; expired-or-not set flags stay in Flagged.
    val now = System.currentTimeMillis()
    val flagged = shown.filter { it.flagged && (it.flagUntil == 0L || it.flagUntil < now) }
    val upcoming = shown.filter { it.flagged && it.flagUntil >= now }
    val others = shown.filter { !it.flagged }
    val groups = listOf("Flagged" to flagged, "Upcoming" to upcoming, "Others" to others).filter { it.second.isNotEmpty() }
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = pad.calculateBottomPadding() + 96.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    groups.forEach { (label, notes) ->
                            if (groups.size > 1) item(key = "label-$label") { SectionLabel(label) }
                            items(notes, key = { it.id }) { note ->
                                val accent = if (label == "Flagged") MaterialTheme.colorScheme.error else if (label == "Upcoming") MaterialTheme.colorScheme.tertiary else null
                                // Swipe right-to-left to delete; buttons stay for discoverability.
                                val dismissState = androidx.compose.material3.rememberSwipeToDismissBoxState(
                                    confirmValueChange = { v ->
                                        if (v == androidx.compose.material3.SwipeToDismissBoxValue.EndToStart) {
                                            onDelete(store.get(note.id) ?: note); true
                                        } else false
                                    },
                                )
                                androidx.compose.material3.SwipeToDismissBox(
                                    dismissState,
                                    backgroundContent = {
                                        Box(Modifier.fillMaxSize().padding(horizontal = 4.dp).clip(MaterialTheme.shapes.extraLarge).background(MaterialTheme.colorScheme.errorContainer), contentAlignment = androidx.compose.ui.Alignment.CenterEnd) {
                                            Icon(Icons.Default.Delete, null, Modifier.padding(end = 24.dp), tint = MaterialTheme.colorScheme.onErrorContainer)
                                        }
                                    },
                                    modifier = Modifier.clip(MaterialTheme.shapes.medium),
                                ) { NoteRow(note, onOpen, accent) }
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

/** Calm amber used for active/flagged notes (not error red). */
private val FlagAccent = Color(0xFFF2C14E)

@Composable
private fun SectionLabel(text: String) =
    Text(
        text,
        Modifier.padding(start = 24.dp, top = 8.dp, bottom = 2.dp),
        style = MaterialTheme.typography.labelLarge,
        color = when (text) {
            "Flagged" -> FlagAccent
            "Upcoming" -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.primary
        },
    )

/** M3 list row; the coloured stripe is the leading content. */
@Composable
private fun NoteRow(note: Note, onOpen: (String) -> Unit, accent: Color?) {
    ListItem(
        onClick = { onOpen(note.id) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        leadingContent = if (accent != null) {
            { Box(Modifier.width(4.dp).height(40.dp).background(accent, MaterialTheme.shapes.small)) }
        } else null,
        supportingContent = if (note.body.isNotBlank()) {
            { Icon(Icons.Default.Notes, "Has more text", Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else null,
        trailingContent = if (note.flagUntil > 0) {
            { Text(humanDeadline(note.flagUntil), style = MaterialTheme.typography.labelMedium, color = accent ?: MaterialTheme.colorScheme.onSurfaceVariant) }
        } else null,
    ) {
        Text(
            note.title.ifBlank { note.body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty() },
            color = accent ?: Color.Unspecified,
            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Scrolling text field filling the editor; fills min height so a short note doesn't shrink. */
@Composable
private fun EditorField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    focus: androidx.compose.ui.focus.FocusRequester,
    bodyStyle: TextStyle,
    transformation: VisualTransformation,
    layoutHolder: () -> TextLayoutResult?,
    empty: Boolean,
    onToggleCheckbox: (Int) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val minH = maxHeight
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            BasicTextField(
                value, onValueChange,
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = minH)
                    .focusRequester(focus)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .pointerInput(Unit) {
                        // Tapping a checkbox marker toggles it instead of moving the cursor.
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            val l = layoutHolder() ?: return@awaitEachGesture
                            val t = value.text
                            val offset = l.getOffsetForPosition(down.position).coerceIn(0, t.length)
                            val lineStart = t.lastIndexOf('\n', offset - 1) + 1
                            if (lineStart == 0 || lineStart >= t.length || (t[lineStart] != CHECK_OFF && t[lineStart] != CHECK_ON)) return@awaitEachGesture
                            val box = l.getBoundingBox(lineStart)
                            val row = l.getLineForOffset(lineStart)
                            if (down.position.x > box.right + 28.dp.toPx() || down.position.y < l.getLineTop(row) || down.position.y > l.getLineBottom(row)) return@awaitEachGesture
                            down.consume()
                            val up = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
                            up.consume()
                            onToggleCheckbox(lineStart)
                        }
                    },
                textStyle = bodyStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                visualTransformation = transformation,
                onTextLayout = { /* read via layoutHolder */ },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, autoCorrectEnabled = true),
                decorationBox = { inner ->
                    Box {
                        if (empty) Column {
                            Text("Title", style = MaterialTheme.typography.headlineSmall.copy(fontFamily = EditorMono, fontWeight = FontWeight.SemiBold, lineHeight = MaterialTheme.typography.headlineSmall.fontSize * 1.6), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                            Text("Type your note here", Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                        }
                        inner()
                    }
                },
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
    val note = remember(id) { store.get(id) }
    val saved = store.notes.firstOrNull { it.id == id } ?: note
    val flagged = saved?.flagged == true
    val flagUntil = saved?.flagUntil ?: 0L
    val accent = if (!flagged) null else if (flagUntil > System.currentTimeMillis()) MaterialTheme.colorScheme.tertiary else FlagAccent
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { if (existing == null) focus.requestFocus() }

    fun save() = store.upsert((store.get(id) ?: Note(id = id)).copy(title = title, body = body))
    // Debounced autosave while typing.
    LaunchedEffect(text) { delay(500); save() }
    BackHandler { save(); onClose() }

    val onSurface = MaterialTheme.colorScheme.onSurface
    val ctx = LocalContext.current
    val titleStyle = MaterialTheme.typography.headlineSmall.toSpanStyle()
        .copy(fontFamily = EditorMono, fontWeight = FontWeight.SemiBold)
    val primary = MaterialTheme.colorScheme.primary
    // Line height derives from the (font-scale-aware) font size so large-text users never clip glyphs.
    val bodyStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = EditorMono, lineHeight = MaterialTheme.typography.bodyLarge.fontSize * 1.6, color = onSurface)
    val cur = value.selection.start
    // Line the cursor is on, for highlighting the matching toolbar action.
    val cursorLineStart = text.lastIndexOf('\n', (cur - 1).coerceAtLeast(0)) + 1
    // "≡ " starts a subtitle, a bullet or checkbox marker followed by a space is a list item.
    val activeFormat = when {
        cursorLineStart >= text.length -> null
        text[cursorLineStart] == SUBTITLE_MARKER && cursorLineStart + 1 < text.length && text[cursorLineStart + 1] == ' ' -> SUBTITLE_MARKER
        cursorLineStart + 1 < text.length && (text[cursorLineStart] == BULLET || text[cursorLineStart] == CHECK_OFF || text[cursorLineStart] == CHECK_ON) && text[cursorLineStart + 1] == ' ' -> text[cursorLineStart]
        else -> null
    }
    val titleLineHeight = MaterialTheme.typography.headlineSmall.fontSize * 1.3
    val transformation = remember(titleStyle, titleLineHeight, primary, onSurface) { noteTransformation(titleStyle, titleLineHeight, primary, onSurface.copy(alpha = 0.62f)) }
    val currentValue by rememberUpdatedState(value)
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val layoutHolder = { layout }
    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize()) {
            IconButton({ save(); onClose() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            EditorField(value, { value = applyListRules(value, it) }, focus, bodyStyle, transformation, layoutHolder, text.isEmpty(), onToggleCheckbox = { lineStart ->
                toggleCheckboxAt(currentValue.text, lineStart)?.let { value = currentValue.copy(text = it) }
            })
        }
        // M3 toolbar docked above the keyboard: formatting actions left, flag-in-a-FAB right.
        var flagMenu by remember { mutableStateOf(false) }
        fun line(prefix: String) {
            // Insert the marker at the start of the current line, after existing list markers.
            val off = value.selection.start
            val lineStart = text.lastIndexOf('\n', off - 1) + 1
            value = value.copy(text = text.replaceRange(lineStart, lineStart, prefix), TextRange(off + prefix.length))
            save()
        }
        // M3 floating toolbar, centred; the FAB menu beside it expands upward (kept out of the
        // toolbar's FAB slot, which clips the expanded menu).
        Layout(
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(bottom = 16.dp),
            content = {
                HorizontalFloatingToolbar(
                    expanded = true,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    floatingActionButton = {
                        // M3 expressive FAB in the toolbar slot (64dp container, 8dp gap, 56dp FAB).
                        FloatingToolbarDefaults.VibrantFloatingActionButton(
                            onClick = { flagMenu = !flagMenu },
                        ) {
                            Icon(
                                when {
                                    flagMenu -> Icons.Default.Close
                                    flagged -> Icons.Default.Flag
                                    else -> Icons.Outlined.Flag
                                },
                                when {
                                    flagMenu -> "Close flag menu"
                                    flagged -> "Flag set"
                                    else -> "Flag"
                                },
                            )
                        }
                    },
                ) {
                    // Highlight the action matching the line the cursor is on (M3 toggle-button state).
                    @Composable
                    fun FormatButton(active: Boolean, onClick: () -> Unit, icon: ImageVector, label: String) {
                        IconButton(
                            onClick = onClick,
                            colors = if (active) IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ) else IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        ) { Icon(icon, label) }
                    }
                    FormatButton(activeFormat == SUBTITLE_MARKER, { line(SUBTITLE_PREFIX) }, Icons.Default.TextFields, "Subtitle")
                    FormatButton(activeFormat == BULLET, { line("$BULLET ") }, Icons.Default.FormatListBulleted, "List")
                    FormatButton(activeFormat == CHECK_OFF || activeFormat == CHECK_ON, { line("$CHECK_OFF ") }, Icons.Default.CheckBoxOutlineBlank, "Checkbox")
                    IconButton({ save(); onDelete(store.get(id) ?: Note(id = id, title = title, body = body)) }) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                FloatingActionButtonMenu(
                    expanded = flagMenu,
                    button = {
                        // Invisible anchor for the menu items: the visible FAB is the toolbar's
                        // own VibrantFloatingActionButton, which the slot clips the popup against.
                        Box(Modifier.size(56.dp))
                    },
                ) {
                    FloatingActionButtonMenuItem(
                        onClick = { flagMenu = false; if (flagged) clearFlag(store, ctx, id) else setFlagFor(store, ctx, id, LocalDate.now().atTime(20, 0)) },
                        icon = { Icon(if (flagged) Icons.Default.Flag else Icons.Default.Today, null) },
                        text = { Text(if (flagged) "Clear flag" else "Flag today") },
                    )
                    if (!flagged) {
                        FloatingActionButtonMenuItem(
                            onClick = { flagMenu = false; setFlagFor(store, ctx, id, LocalDate.now().plusDays(1).atTime(9, 0)) },
                            icon = { Icon(Icons.Default.WbSunny, null) },
                            text = { Text("Flag tomorrow") },
                        )
                        FloatingActionButtonMenuItem(
                            onClick = { flagMenu = false; setFlagFor(store, ctx, id, LocalDate.now().plusWeeks(1).atTime(9, 0)) },
                            icon = { Icon(Icons.Default.DateRange, null) },
                            text = { Text("Flag next week") },
                        )
                    }
                    FloatingActionButtonMenuItem(
                        onClick = { flagMenu = false; onFlag(id) },
                        icon = { Icon(Icons.Default.Edit, null) },
                        text = { Text("More options…") },
                    )
                }
            },
        ) { measurables, constraints ->
            val toolbar = measurables[0].measure(Constraints())
            val menu = measurables[1].measure(androidx.compose.ui.unit.Constraints())
            val width = constraints.maxWidth
            val height = maxOf(toolbar.height, menu.height)
            layout(width, height) {
                // M3 style (skill): the FAB sits in the toolbar's own FAB slot, handled by
                // HorizontalFloatingToolbar (64dp container, toolbarToFabGap 8dp, 56dp FAB),
                // rendered here as FloatingToolbarDefaults.VibrantFloatingActionButton — the
                // vellum-like FAB the M3 expressive toolbar shows. The FAB menu's items come
                // from a sibling FloatingActionButtonMenu placed above it (the slot clips popups),
                // with its own button hidden and its toggle driving VibrantFloatingActionButton.
                val slot = 56.dp.roundToPx()
                val toolbarLeft = ((width - toolbar.width) / 2).coerceAtLeast(0)
                val toolbarY = height - toolbar.height
                toolbar.place(toolbarLeft, toolbarY)
                val fabX = toolbarLeft + toolbar.width - slot
                val fabY = toolbarY + (toolbar.height - slot) / 2
                val menuPad = 17.5.dp.roundToPx()
                menu.place(fabX - (menu.width - slot), fabY + slot + menuPad - menu.height)
            }
        }
    }
}

/** Sets a flag to the given local date/time and schedules its expiry. */
private fun setFlagFor(store: NoteStore, ctx: android.content.Context, id: String, at: java.time.LocalDateTime) {
    val ms = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    store.setFlag(id, true, ms)
    NoteNotifier.scheduleExpiry(ctx, id, ms)
}

/** Clears the flag and cancels its expiry reminder. */
private fun clearFlag(store: NoteStore, ctx: android.content.Context, id: String) {
    store.setFlag(id, false, 0L)
    NoteNotifier.scheduleExpiry(ctx, id, 0L)
}

