package dev.notes

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val body: String = "",
    val pinned: Boolean = false,
    val flagged: Boolean = false,
    val edited: Long = System.currentTimeMillis(),
    /** Epoch ms when the flag should expire; 0 = no end (manual unflag only). */
    val flagUntil: Long = 0L,
    /** Epoch ms when a pending flag should become active; 0 = not scheduled. */
    val flagAt: Long = 0L,
)

internal fun Note.isNotificationActive(): Boolean = flagged && flagAt == 0L

internal fun Note.scheduleFlagAt(at: Long, now: Long): Note =
    if (at <= now) {
        copy(flagged = true, flagUntil = 0, flagAt = 0)
    } else {
        copy(flagged = false, flagUntil = 0, flagAt = at)
    }

internal fun Note.activateIfDue(now: Long): Note? =
    if (flagged || flagAt <= 0 || flagAt > now) null
    else copy(flagged = true, flagUntil = 0, flagAt = 0)

class NoteStore private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = context.applicationContext.getSharedPreferences("notes", Context.MODE_PRIVATE)
    val notes = mutableStateListOf<Note>().apply { addAll(load()) }

    private fun load(): List<Note> {
        val arr = JSONArray(prefs.getString("notes", "[]"))
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Note(
                o.getString("id"),
                o.getString("title"),
                o.getString("body"),
                o.getBoolean("pinned"),
                o.optBoolean("flagged", false),
                o.getLong("edited"),
                o.optLong("flagUntil", 0),
                o.optLong("flagAt", 0),
            )
        }
    }

    private fun save() {
        val arr = JSONArray()
        notes.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title)
                    .put("body", it.body)
                    .put("pinned", it.pinned)
                    .put("flagged", it.flagged)
                    .put("edited", it.edited)
                    .put("flagUntil", it.flagUntil)
                    .put("flagAt", it.flagAt),
            )
        }
        prefs.edit().putString("notes", arr.toString()).commit()
        NoteNotifier.sync(appContext, notes)
    }

    fun get(id: String) = notes.firstOrNull { it.id == id }

    /** Inserts or updates; blank notes are removed instead. Only bumps the edit time when the text changed. */
    fun upsert(note: Note) {
        val i = notes.indexOfFirst { it.id == note.id }
        if (note.title.isBlank() && note.body.isBlank()) {
            if (i >= 0) { notes.removeAt(i); save() }
            return
        }
        if (i < 0) { notes.add(note); save(); return }
        val old = notes[i]
        if (old.title == note.title && old.body == note.body && old.pinned == note.pinned &&
            old.flagged == note.flagged && old.flagUntil == note.flagUntil && old.flagAt == note.flagAt
        ) return
        val textChanged = old.title != note.title || old.body != note.body
        notes[i] = note.copy(edited = if (textChanged) System.currentTimeMillis() else old.edited)
        save()
    }

    fun togglePin(id: String) { get(id)?.let { upsert(it.copy(pinned = !it.pinned)) } }

    fun toggleFlag(id: String) { get(id)?.let { setFlag(id, !it.flagged) } }

    /** Flags (or re-flags) a note with a user-set expiry; unflag resets it. */
    fun setFlag(id: String, flagged: Boolean, flagUntil: Long = 0) {
        get(id)?.let {
            upsert(
                it.copy(
                    flagged = flagged,
                    flagUntil = if (flagged) flagUntil else 0,
                    flagAt = 0,
                ),
            )
        }
    }

    /** Schedules a flag to activate later without posting its notification early. */
    fun scheduleFlag(id: String, at: Long) {
        get(id)?.let { upsert(it.scheduleFlagAt(at, System.currentTimeMillis())) }
    }

    fun activateScheduledFlag(id: String, now: Long = System.currentTimeMillis()): Boolean {
        val note = get(id) ?: return false
        val activated = note.activateIfDue(now) ?: return false
        upsert(activated)
        return true
    }

    /** Activates due pending flags and clears expired active flags; call on startup/resume. */
    fun expireFlags(now: Long = System.currentTimeMillis()): Boolean {
        val dueToActivate = notes.filter { !it.flagged && it.flagAt in 1..now }
        val dueToExpire = notes.filter { it.flagged && it.flagUntil in 1 until now }
        if (dueToActivate.isEmpty() && dueToExpire.isEmpty()) return false
        dueToActivate.forEach { note ->
            val idx = notes.indexOfFirst { it.id == note.id }
            if (idx >= 0) notes[idx] = note.copy(flagged = true, flagUntil = 0, flagAt = 0)
        }
        dueToExpire.forEach { note ->
            val idx = notes.indexOfFirst { it.id == note.id }
            if (idx >= 0) notes[idx] = note.copy(flagged = false, flagUntil = 0, flagAt = 0)
        }
        save()
        return true
    }

    fun remove(id: String) {
        NoteNotifier.cancelFlagAlarms(appContext, id)
        notes.removeAll { it.id == id }
        save()
    }

    fun restore(note: Note) { if (get(note.id) == null) { notes.add(note); save() } }

    companion object {
        @Volatile private var instance: NoteStore? = null
        fun get(context: Context): NoteStore =
            instance ?: synchronized(this) { instance ?: NoteStore(context).also { instance = it } }
    }
}
