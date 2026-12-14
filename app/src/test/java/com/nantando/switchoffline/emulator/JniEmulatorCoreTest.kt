package com.nantando.switchoffline.emulator

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JniEmulatorCoreTest {
    @Test
    fun reportsCoreUnavailableInsteadOfClaimingCompatibility() {
        val core = JniEmulatorCore()

        assertTrue(core.state == EmulatorState.UNAVAILABLE)
        assertFalse(core.compatibility().compatible)
        assertTrue(core.compatibility().message.startsWith("unavailable:"))
        assertTrue(core.initialize() is CoreResult.Failure)
    }
}
