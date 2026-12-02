package dev.spen.diagnostic

import org.junit.Assert.*
import org.junit.Test

class PhoneCommandTest {
    @Test fun requiresAnArmedFocusedWindow() {
        for (command in PhoneCommand.entries) {
            assertFalse(command.available(false, true, true))
            assertFalse(command.available(true, false, true))
        }
    }

    @Test fun systemNavigationRequiresAccessibility() {
        assertFalse(PhoneCommand.RECENTS.available(true, true, false))
        assertFalse(PhoneCommand.QUICK_SETTINGS.available(true, true, false))
        assertTrue(PhoneCommand.RECENTS.available(true, true, true))
        assertTrue(PhoneCommand.VOLUME_UP.available(true, true, false))
    }
}
