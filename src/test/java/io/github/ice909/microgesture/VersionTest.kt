package io.github.ice909.microgesture

import org.junit.Assert.*
import org.junit.Test

class VersionTest {
    @Test fun comparesStableReleaseNumbers() {
        assertTrue(isNewerVersion("v1.10.0", "1.9.9"))
        assertFalse(isNewerVersion("v1.2.0", "1.2.0"))
        assertFalse(isNewerVersion("v1.1.9", "1.2.0"))
        assertNull(versionParts("v1.2.0-rc1"))
    }
}
