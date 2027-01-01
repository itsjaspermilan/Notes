package dev.notes

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

/** Mirrors active flags as silent notifications so launchers can show a badge. */
object NoteNotifier {
    const val EXTRA_NOTE_ID = "note_id"
    private const val CHANNEL = "flagged"
    private const val NOTIFICATION_ID = 1

    /** Schedules the alarm that clears an expiring flag; 0 cancels it. */
    fun scheduleExpiry(context: Context, noteId: String, atMs: Long) {
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            context, noteId.hashCode(),
            Intent(context, FlagExpireReceiver::class.java).putExtra(EXTRA_NOTE_ID, noteId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        if (atMs <= 0) {
            am.cancel(pi)
        } else {
            // Exact alarms need a user-granted special permission; a minute or two of drift is fine here.
            runCatching { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi) }
                .recoverCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi) }
                .onFailure { android.util.Log.w("NoteNotifier", "could not schedule flag expiry", it) }
        }
    }

    /** Schedules activation of a pending flag; pending flags must not notify before this alarm. */
    fun scheduleActivation(context: Context, noteId: String, atMs: Long) {
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            context, noteId.hashCode(),
            Intent(context, FlagActivateReceiver::class.java).putExtra(EXTRA_NOTE_ID, noteId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        if (atMs <= 0) {
            am.cancel(pi)
        } else {
            runCatching { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi) }
                .recoverCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi) }
                .onFailure { android.util.Log.w("NoteNotifier", "could not schedule flag activation", it) }
        }
    }

    fun cancelFlagAlarms(context: Context, noteId: String) {
        scheduleExpiry(context, noteId, 0)
        scheduleActivation(context, noteId, 0)
    }

    fun sync(context: Context, notes: List<Note>) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Flagged notes", NotificationManager.IMPORTANCE_LOW).apply { setShowBadge(true) },
        )
        notes.forEach { note ->
            if (note.flagged) {
                scheduleExpiry(context, note.id, note.flagUntil)
                scheduleActivation(context, note.id, 0)
            } else {
                scheduleExpiry(context, note.id, 0)
                scheduleActivation(context, note.id, note.flagAt)
            }
        }
        val flagged = notes.filter { it.isNotificationActive() }
        val keep = flagged.mapTo(HashSet()) { it.id }
        nm.activeNotifications.filter { it.id == NOTIFICATION_ID && it.tag !in keep }.forEach { nm.cancel(it.tag, it.id) }
        if (!nm.areNotificationsEnabled()) return
        flagged.forEach { note ->
            val open = PendingIntent.getActivity(
                context, note.id.hashCode(),
                Intent(context, MainActivity::class.java).putExtra(EXTRA_NOTE_ID, note.id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val dismissed = PendingIntent.getBroadcast(
                context, note.id.hashCode(),
                Intent(context, FlagDismissReceiver::class.java).putExtra(EXTRA_NOTE_ID, note.id),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            nm.notify(
                note.id, NOTIFICATION_ID,
                NotificationCompat.Builder(context, CHANNEL)
                    .setSmallIcon(R.drawable.ic_stat_note)
                    .setContentTitle(note.title.ifBlank { "Flagged note" })
                    .setContentIntent(open)
                    .setDeleteIntent(dismissed)
                    .setOnlyAlertOnce(true)
                    .setSilent(true)
                    .build(),
            )
        }
    }
}

/** Swiping a flag notification away clears the flag. */
class FlagDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(NoteNotifier.EXTRA_NOTE_ID) ?: return
        val store = NoteStore.get(context)
        store.get(id)?.takeIf { it.flagged }?.let { store.setFlag(id, false) }
    }
}

/** Fires when a flag's user-set expiry is reached; clears the flag and the notification. */
class FlagExpireReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(NoteNotifier.EXTRA_NOTE_ID) ?: return
        NoteStore.get(context).setFlag(id, false)
    }
}

/** Activates a pending flag when its scheduled start time arrives. */
class FlagActivateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(NoteNotifier.EXTRA_NOTE_ID) ?: return
        NoteStore.get(context).activateScheduledFlag(id)
    }
}

/** Rebuilds pending activation/expiry alarms after the device restarts. */
class FlagRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val store = NoteStore.get(context)
        store.expireFlags()
        NoteNotifier.sync(context, store.notes)
    }
}
