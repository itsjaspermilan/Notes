package dev.notes

import android.os.Build
import android.os.Bundle
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.activity.compose.PredictiveBackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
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
import androidx.compose.material3.TopAppBar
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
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
            Column(
                Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                listOf(
                    "Later today (8 pm)" to LocalDate.now().atTime(20, 0),
                    "Tonight (11 pm)" to LocalDate.now().atTime(23, 0),
                    "Tomorrow morning (9 am)" to LocalDate.now().plusDays(1).atTime(9, 0),
                    "Next week (Mon 9 am)" to LocalDate.now().plusDays(((8 - LocalDate.now().dayOfWeek.value) % 7).coerceAtLeast(1).toLong()).atTime(9, 0),
                ).forEach { (label, dt) ->
                    TextButton(
                        onClick = { onPick(dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(label, Modifier.fillMaxWidth())
                    }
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
    val context = LocalContext.current
    LaunchedEffect(pendingOpen) {
        if (pendingOpen != null && store.get(pendingOpen) != null) openId = pendingOpen
        if (pendingOpen != null) onConsumed()
    }
    LaunchedEffect(Unit) {
        store.expireFlags()
        NoteNotifier.sync(context, store.notes)
    }
    val permission = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { }
    var pickFlagFor by remember { mutableStateOf<String?>(null) }
    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    fun toggleFlag(id: String) {
        // Unflagging is immediate; flagging asks until when.
        if (store.get(id)?.flagged == true) {
            store.setFlag(id, false)
        } else {
            requestNotificationPermissionIfNeeded()
            pickFlagFor = id
        }
    }
    fun scheduleFlag(id: String, at: Long) {
        requestNotificationPermissionIfNeeded()
        if (at <= System.currentTimeMillis()) {
            val now = System.currentTimeMillis()
            val expiry = LocalDate.now().atTime(20, 0)
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                .takeIf { it > now } ?: 0L
            store.setFlag(id, true, expiry)
        } else {
            store.scheduleFlag(id, at)
        }
    }
    pickFlagFor?.let { id ->
        FlagDatePickerDialog(
            onPick = { untilMs -> store.setFlag(id, true, untilMs); pickFlagFor = null },
            onDismiss = { pickFlagFor = null },
        )
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val motionScheme = MaterialTheme.motionScheme

    fun delete(note: Note) {
        store.remove(note.id)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            if (snackbar.showSnackbar("Note deleted", "Undo", duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed) store.restore(note)
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val id = openId
            if (maxWidth >= 840.dp) {
                Row(Modifier.fillMaxSize()) {
                    NoteList(
                        store,
                        snackbar,
                        onOpen = { openId = it },
                        onFlag = ::toggleFlag,
                        onStar = store::togglePin,
                        onDelete = ::delete,
                        selectedId = id,
                        backEnabled = id == null,
                        modifier = Modifier.widthIn(max = 440.dp).fillMaxHeight(),
                    )
                    AnimatedContent(
                        targetState = id,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        transitionSpec = {
                            (fadeIn(motionScheme.defaultEffectsSpec()) +
                                slideInHorizontally(motionScheme.defaultSpatialSpec()) { it / 12 }) togetherWith
                                (fadeOut(motionScheme.fastEffectsSpec()) +
                                    slideOutHorizontally(motionScheme.fastSpatialSpec()) { it / 12 })
                        },
                        label = "expanded-note-detail",
                    ) { targetId ->
                        if (targetId == null) {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = androidx.compose.ui.Alignment.Center,
                            ) {
                                Text(
                                    "Select a note",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            Editor(
                                store,
                                targetId,
                                onClose = { openId = null },
                                onFlag = ::toggleFlag,
                                onScheduleFlag = ::scheduleFlag,
                                onDelete = { delete(it); openId = null },
                                backEnabled = targetId == id,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            } else {
                NoteList(
                    store,
                    snackbar,
                    onOpen = { openId = it },
                    onFlag = ::toggleFlag,
                    onStar = store::togglePin,
                    onDelete = ::delete,
                    selectedId = id,
                    backEnabled = id == null,
                    modifier = Modifier.fillMaxSize()
                        .then(if (id != null) Modifier.clearAndSetSemantics {} else Modifier),
                )
                AnimatedContent(
                    targetState = id,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        (fadeIn(motionScheme.defaultEffectsSpec()) +
                            slideInHorizontally(motionScheme.defaultSpatialSpec()) { it / 12 }) togetherWith
                            (fadeOut(motionScheme.fastEffectsSpec()) +
                                slideOutHorizontally(motionScheme.fastSpatialSpec()) { it / 12 })
                    },
                    label = "compact-note-detail",
                ) { targetId ->
                    if (targetId != null) {
                        Editor(
                            store,
                            targetId,
                            onClose = { openId = null },
                            onFlag = ::toggleFlag,
                            onScheduleFlag = ::scheduleFlag,
                            onDelete = { delete(it); openId = null },
                            backEnabled = targetId == id,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        // Same size as the editor, so closing doesn't shrink and clip it.
                        Box(Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoteList(
    store: NoteStore,
    snackbar: SnackbarHostState,
    onOpen: (String) -> Unit,
    onFlag: (String) -> Unit,
    onStar: (String) -> Unit,
    onDelete: (Note) -> Unit,
    selectedId: String?,
    backEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    val searchFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    var backProgress by remember { mutableFloatStateOf(0f) }
    val q = query.trim()
    val shown = store.notes
        .filter { q.isEmpty() || it.title.contains(q, true) || it.body.contains(q, true) }
        .sortedByDescending { it.edited }
    val flagged = shown.filter { it.flagged }
    val upcoming = shown.filter { !it.flagged && it.flagAt > 0L }
    val starred = shown.filter { !it.flagged && it.flagAt == 0L && it.pinned }
    val others = shown.filter { !it.flagged && it.flagAt == 0L && !it.pinned }
    val groups = listOf("Flagged" to flagged, "Upcoming" to upcoming, "Starred" to starred, "Others" to others)
        .filter { it.second.isNotEmpty() }
    PredictiveBackHandler(enabled = searching && backEnabled) { events ->
        try {
            events.collect { backProgress = it.progress }
            searching = false
            query = ""
            backProgress = 0f
        } catch (_: CancellationException) {
            backProgress = 0f
        }
    }
    LaunchedEffect(searching) {
        if (searching) searchFocus.requestFocus()
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                modifier = Modifier.graphicsLayer {
                    alpha = 1f - backProgress * 0.12f
                    translationX = -size.width * 0.08f * backProgress
                },
                title = {
                    if (searching) {
                        TextField(
                            query,
                            { query = it },
                            Modifier.fillMaxWidth().focusRequester(searchFocus),
                            singleLine = true,
                            placeholder = { Text("Search notes") },
                            shape = MaterialTheme.shapes.extraLarge,
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                autoCorrectEnabled = true,
                                imeAction = ImeAction.Search,
                            ),
                        )
                    } else {
                        Text("Notes")
                    }
                },
                navigationIcon = {
                    if (searching) {
                        IconButton(
                            onClick = {
                                searching = false
                                query = ""
                            },
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close search")
                        }
                    }
                },
                actions = {
                    if (!searching) {
                        IconButton(onClick = { searching = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search notes")
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onOpen(Note().id) }) {
                Icon(Icons.Default.Add, contentDescription = "New note")
            }
        },
    ) { pad ->
        Column(Modifier.padding(pad)) {
            if (shown.isEmpty()) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    Text(
                        if (q.isEmpty()) "No notes yet" else "No matching notes",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                ) {
                    groups.forEach { (label, notes) ->
                        if (groups.size > 1) item(key = "label-$label") { SectionLabel(label) }
                        itemsIndexed(notes, key = { _, note -> note.id }) { index, note ->
                            val accent = when (label) {
                                "Flagged" -> FlagAccent
                                "Upcoming" -> MaterialTheme.colorScheme.tertiary
                                "Starred" -> MaterialTheme.colorScheme.primary
                                else -> null
                            }
                            val dismissState = androidx.compose.material3.rememberSwipeToDismissBoxState()
                            LaunchedEffect(dismissState.currentValue) {
                                when (dismissState.currentValue) {
                                    androidx.compose.material3.SwipeToDismissBoxValue.EndToStart ->
                                        onDelete(store.get(note.id) ?: note)
                                    androidx.compose.material3.SwipeToDismissBoxValue.StartToEnd ->
                                        dismissState.reset()
                                    androidx.compose.material3.SwipeToDismissBoxValue.Settled -> Unit
                                }
                            }
                            androidx.compose.material3.SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    Box(
                                        Modifier.fillMaxSize()
                                            .padding(horizontal = 4.dp)
                                            .clip(MaterialTheme.shapes.extraLarge)
                                            .background(MaterialTheme.colorScheme.errorContainer),
                                        contentAlignment = androidx.compose.ui.Alignment.CenterEnd,
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            modifier = Modifier.padding(end = 24.dp),
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }
                                },
                                modifier = Modifier.clip(MaterialTheme.shapes.medium),
                            ) {
                                NoteRow(
                                    note = note,
                                    onOpen = onOpen,
                                    onFlag = onFlag,
                                    onStar = onStar,
                                    accent = accent,
                                    selected = note.id == selectedId,
                                    index = index,
                                    count = notes.size,
                                )
                            }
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

private fun humanStart(atMs: Long): String =
    if (atMs <= System.currentTimeMillis()) "starts now" else humanDeadline(atMs).replaceFirst("until ", "starts in ")

/** Stripe on flagged notes; same red as Light Home's notification badge (BadgeRed). */
private val FlagAccent = Color(0xFFE5484D)

@Composable
private fun SectionLabel(text: String) =
    Text(
        text,
        // Aligned with the row text (16dp list padding + 16dp ListItem content padding).
        Modifier.padding(start = 32.dp, top = 12.dp, bottom = 4.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

/** M3 list row: title (two lines max so more of a long title fits), flag/deadline in the supporting line. */
@Composable
private fun NoteRow(
    note: Note,
    onOpen: (String) -> Unit,
    onFlag: (String) -> Unit,
    onStar: (String) -> Unit,
    accent: Color?,
    selected: Boolean,
    index: Int,
    count: Int,
) {
    SegmentedListItem(
        selected = selected,
        onClick = { onOpen(note.id) },
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.semantics { this.selected = selected },
        leadingContent = if (accent != null) {
            { Box(Modifier.width(4.dp).height(40.dp).background(accent, MaterialTheme.shapes.small)) }
        } else null,
        supportingContent = when {
            note.flagAt > 0 || note.flagUntil > 0 -> {
                {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.Flag, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            if (note.flagAt > 0) humanStart(note.flagAt) else humanDeadline(note.flagUntil),
                            Modifier.padding(start = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            note.title.isNotBlank() && note.body.isNotBlank() -> {
                {
                    Text(
                        note.body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            else -> null
        },
        trailingContent = {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                IconButton(
                    onClick = { onStar(note.id) },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        if (note.pinned) Icons.Default.Star else Icons.Outlined.Star,
                        contentDescription = if (note.pinned) "Unstar note" else "Star note",
                        tint = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { onFlag(note.id) },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        if (note.flagged) Icons.Default.Flag else Icons.Default.Notifications,
                        contentDescription = when {
                            note.flagged -> "Change or clear flag"
                            note.flagAt > 0 -> "Change scheduled flag"
                            else -> "Flag note"
                        },
                        tint = if (note.flagged || note.flagAt > 0) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        },
    ) {
        Text(
            note.title.ifBlank { note.body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty() },
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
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
    onTextLayout: (TextLayoutResult) -> Unit,
    empty: Boolean,
    bottomContentInset: Dp,
    onToggleCheckbox: (Int) -> Unit,
) {
    val currentText by rememberUpdatedState(value.text)
    val currentLayout by rememberUpdatedState(layoutHolder())
    val currentToggle by rememberUpdatedState(onToggleCheckbox)
    BoxWithConstraints(Modifier.fillMaxSize().padding(bottom = bottomContentInset)) {
        val minH = maxHeight
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            BasicTextField(
                value, onValueChange,
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = minH)
                    .focusRequester(focus)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .semantics {
                        var lineStart = 0
                        customActions = buildList {
                            value.text.split('\n').forEachIndexed { index, line ->
                                val marker = line.firstOrNull()
                                if (lineStart > 0 && line.length >= 2 && line[1] == ' ' &&
                                    (marker == CHECK_OFF || marker == CHECK_ON)
                                ) {
                                    val item = line.drop(2).ifBlank { "item ${index + 1}" }.take(80)
                                    val checked = marker == CHECK_ON
                                    val start = lineStart
                                    add(
                                        CustomAccessibilityAction(
                                            label = "${if (checked) "Uncheck" else "Check"}: $item",
                                        ) {
                                            onToggleCheckbox(start)
                                            true
                                        },
                                    )
                                }
                                lineStart += line.length + 1
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        // Tapping a checkbox marker toggles it instead of moving the cursor.
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            val l = currentLayout ?: return@awaitEachGesture
                            val t = currentText
                            val offset = l.getOffsetForPosition(down.position).coerceIn(0, t.length)
                            val lineStart = t.lastIndexOf('\n', offset - 1) + 1
                            if (lineStart == 0 || lineStart >= t.length || (t[lineStart] != CHECK_OFF && t[lineStart] != CHECK_ON)) return@awaitEachGesture
                            val box = l.getBoundingBox(lineStart)
                            val row = l.getLineForOffset(lineStart)
                            if (down.position.x > box.right + 28.dp.toPx() || down.position.y < l.getLineTop(row) || down.position.y > l.getLineBottom(row)) return@awaitEachGesture
                            down.consume()
                            val up = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
                            up.consume()
                            currentToggle(lineStart)
                        }
                    },
                textStyle = bodyStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                visualTransformation = transformation,
                onTextLayout = onTextLayout,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, autoCorrectEnabled = true),
                decorationBox = { inner ->
                    Box {
                        if (empty) Column {
                            Text(
                                "Title",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = EditorMono,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = MaterialTheme.typography.headlineSmall.fontSize * 1.6,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "Type your note here",
                                Modifier.padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        inner()
                    }
                },
            )
        }
    }
}

private val BackEasing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Editor(
    store: NoteStore,
    id: String,
    onClose: () -> Unit,
    onFlag: (String) -> Unit,
    onScheduleFlag: (String, Long) -> Unit,
    onDelete: (Note) -> Unit,
    backEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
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
    val pending = saved?.flagAt?.let { it > 0L } == true
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { if (existing == null) focus.requestFocus() }

    fun save() = store.upsert((store.get(id) ?: Note(id = id)).copy(title = title, body = body))
    // Debounced autosave while typing.
    LaunchedEffect(text) { delay(500); save() }
    val backProgress = remember { Animatable(0f) }
    var backFromLeft by remember { mutableStateOf(true) }
    val backScope = rememberCoroutineScope()
    val cancelSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    // Reopening a note while it is still animating out must not keep the back transform.
    LaunchedEffect(backEnabled) { if (backEnabled) backProgress.snapTo(0f) }
    PredictiveBackHandler(enabled = backEnabled) { events ->
        try {
            events.collect {
                backFromLeft = it.swipeEdge == BackEventCompat.EDGE_LEFT
                backProgress.snapTo(BackEasing.transform(it.progress))
            }
            save()
            // Progress is kept so the exit transition starts from where the finger let go.
            onClose()
        } catch (e: CancellationException) {
            // This coroutine is already cancelled, so settle back from another one.
            backScope.launch { backProgress.animateTo(0f, cancelSpec) }
            throw e
        }
    }
    val scrim = MaterialTheme.colorScheme.scrim

    val onSurface = MaterialTheme.colorScheme.onSurface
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
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val transformation = remember(titleStyle, titleLineHeight, primary, onSurfaceVariant) {
        noteTransformation(titleStyle, titleLineHeight, primary, onSurfaceVariant)
    }
    val currentValue by rememberUpdatedState(value)
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Box(
        modifier
            .fillMaxSize()
            // Dims what is behind so the shrinking surface stands out, even in dark theme.
            .drawBehind { drawRect(scrim, alpha = (backProgress.value * 4f).coerceIn(0f, 1f) * 0.32f) }
            .graphicsLayer {
                val p = backProgress.value
                scaleX = 1f - p * 0.1f
                scaleY = scaleX
                translationX = (size.width / 20f - 8.dp.toPx()) * p * if (backFromLeft) 1f else -1f
                shape = RoundedCornerShape(32.dp)
                clip = p > 0f
            }
            .background(MaterialTheme.colorScheme.surface)
            // Keeps touches on empty areas from reaching the list underneath.
            .pointerInput(Unit) {}
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(title.ifBlank { "New note" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = { save(); onClose() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { store.togglePin(id) }) {
                        Icon(
                            if (pinned) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = if (pinned) "Unstar note" else "Star note",
                            tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
            EditorField(
                value = value,
                onValueChange = { value = applyListRules(value, it) },
                focus = focus,
                bodyStyle = bodyStyle,
                transformation = transformation,
                layoutHolder = { layout },
                onTextLayout = { layout = it },
                empty = text.isEmpty(),
                bottomContentInset = 104.dp,
                onToggleCheckbox = { lineStart ->
                    toggleCheckboxAt(currentValue.text, lineStart)?.let { value = currentValue.copy(text = it) }
                },
            )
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
        HorizontalFloatingToolbar(
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(bottom = 16.dp),
            expanded = true,
            contentPadding = PaddingValues(horizontal = 20.dp),
            floatingActionButton = {
                Box {
                    FloatingToolbarDefaults.VibrantFloatingActionButton(
                        onClick = { flagMenu = !flagMenu },
                    ) {
                        Icon(
                            when {
                                flagMenu -> Icons.Default.Close
                                flagged -> Icons.Default.Flag
                                pending -> Icons.Default.Today
                                else -> Icons.Outlined.Flag
                            },
                            contentDescription = when {
                                flagMenu -> "Close flag menu"
                                flagged -> "Flag set"
                                pending -> "Flag scheduled"
                                else -> "Flag"
                            },
                        )
                    }
                    DropdownMenu(
                        expanded = flagMenu,
                        onDismissRequest = { flagMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    when {
                                        flagged -> "Clear flag"
                                        pending -> "Cancel scheduled flag"
                                        else -> "Flag today"
                                    },
                                )
                            },
                            leadingIcon = {
                                Icon(if (flagged) Icons.Default.Flag else Icons.Default.Today, null)
                            },
                            onClick = {
                                flagMenu = false
                                when {
                                    flagged || pending -> clearFlag(store, id)
                                    else -> onScheduleFlag(id, System.currentTimeMillis())
                                }
                            },
                        )
                        if (!flagged) {
                            DropdownMenuItem(
                                text = { Text("Flag tomorrow") },
                                leadingIcon = { Icon(Icons.Default.WbSunny, null) },
                                onClick = {
                                    flagMenu = false
                                    onScheduleFlag(
                                        id,
                                        LocalDate.now().plusDays(1).atTime(9, 0)
                                            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                                    )
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Flag next week") },
                                leadingIcon = { Icon(Icons.Default.DateRange, null) },
                                onClick = {
                                    flagMenu = false
                                    onScheduleFlag(
                                        id,
                                        LocalDate.now().plusWeeks(1).atTime(9, 0)
                                            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                                    )
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("More options…") },
                            leadingIcon = { Icon(Icons.Default.Edit, null) },
                            onClick = { flagMenu = false; onFlag(id) },
                        )
                    }
                }
            },
        ) {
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
                ) {
                    Icon(icon, contentDescription = label)
                }
            }
            FormatButton(
                activeFormat == SUBTITLE_MARKER,
                { line(SUBTITLE_PREFIX) },
                Icons.Default.TextFields,
                "Subtitle",
            )
            FormatButton(
                activeFormat == BULLET,
                { line("$BULLET ") },
                Icons.AutoMirrored.Filled.FormatListBulleted,
                "List",
            )
            FormatButton(
                activeFormat == CHECK_OFF || activeFormat == CHECK_ON,
                { line("$CHECK_OFF ") },
                Icons.Default.CheckBoxOutlineBlank,
                "Checkbox",
            )
            IconButton(
                onClick = { save(); onDelete(store.get(id) ?: Note(id = id, title = title, body = body)) },
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Clears the flag and cancels its expiry reminder. */
private fun clearFlag(store: NoteStore, id: String) {
    store.setFlag(id, false, 0L)
}

