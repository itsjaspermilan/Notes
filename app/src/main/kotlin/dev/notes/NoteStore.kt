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
)

class NoteStore private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = context.applicationContext.getSharedPreferences("notes", Context.MODE_PRIVATE)
    val notes = mutableStateListOf<Note>().apply { addAll(load()) }

    private fun load(): List<Note> {
        val arr = JSONArray(prefs.getString("notes", "[]"))
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Note(o.getString("id"), o.getString("title"), o.getString("body"), o.getBoolean("pinned"), o.optBoolean("flagged", false), o.getLong("edited"))
        }
    }

    private fun save() {
        val arr = JSONArray()
        notes.forEach {
            arr.put(JSONObject().put("id", it.id).put("title", it.title).put("body", it.body).put("pinned", it.pinned).put("flagged", it.flagged).put("edited", it.edited))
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
        if (old.title == note.title && old.body == note.body && old.pinned == note.pinned && old.flagged == note.flagged) return
        val textChanged = old.title != note.title || old.body != note.body
        notes[i] = note.copy(edited = if (textChanged) System.currentTimeMillis() else old.edited)
        save()
    }

    fun togglePin(id: String) { get(id)?.let { upsert(it.copy(pinned = !it.pinned)) } }

    fun toggleFlag(id: String) { get(id)?.let { upsert(it.copy(flagged = !it.flagged)) } }

    fun remove(id: String) { notes.removeAll { it.id == id }; save() }

    fun restore(note: Note) { if (get(note.id) == null) { notes.add(note); save() } }

    companion object {
        @Volatile private var instance: NoteStore? = null
        fun get(context: Context): NoteStore =
            instance ?: synchronized(this) { instance ?: NoteStore(context).also { instance = it } }
    }
}
