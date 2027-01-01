package dev.notes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlagSchedulingTest {
    @Test
    fun pendingFlagsDoNotNotifyAndActivateOnlyWhenDue() {
        val pending = Note(flagged = true, flagUntil = 500)
            .scheduleFlagAt(at = 200, now = 100)

        assertFalse(pending.flagged)
        assertEquals(200L, pending.flagAt)
        assertFalse(pending.isNotificationActive())
        assertNull(pending.activateIfDue(now = 199))

        val active = pending.activateIfDue(now = 200)

        assertNotNull(active)
        assertTrue(active!!.flagged)
        assertEquals(0L, active.flagAt)
        assertEquals(0L, active.flagUntil)
        assertTrue(active.isNotificationActive())
    }

    @Test
    fun activeFlagsRemainNotificationEligibleUntilCleared() {
        val active = Note(flagged = true, flagUntil = 500)

        assertTrue(active.isNotificationActive())
        assertNull(active.activateIfDue(now = 600))
    }
}
