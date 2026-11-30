package com.dnnypck.capacitiesquicknotepro

import com.dnnypck.targets.data.model.DemoMigration
import com.dnnypck.targets.data.model.Space
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoMigrationTest {
    private val real = Space(id = "space-real", nickname = "Work")
    private val demo = Space(id = DemoMigration.DEMO_SPACE_ID, nickname = "Demo Space")

    @Test
    fun demoFlagWithRealSpaceClearsFlagAndKeepsRealSpace() {
        val result = DemoMigration.apply(
            spaces = listOf(demo, real),
            selectedSpaceId = real.id,
            demoMode = true
        )
        assertTrue(result.clearedDemo)
        assertEquals(listOf(real), result.spaces)
        assertEquals("space-real", result.selectedSpaceId)
    }

    @Test
    fun selectingDemoSpaceFallsBackToRealSpace() {
        val result = DemoMigration.apply(
            spaces = listOf(demo, real),
            selectedSpaceId = DemoMigration.DEMO_SPACE_ID,
            demoMode = true
        )
        assertEquals("space-real", result.selectedSpaceId)
        assertFalse(result.spaces.any { it.id == DemoMigration.DEMO_SPACE_ID })
    }

    @Test
    fun demoOnlyInstallBecomesEmptyNormalState() {
        val result = DemoMigration.apply(
            spaces = listOf(demo),
            selectedSpaceId = DemoMigration.DEMO_SPACE_ID,
            demoMode = true
        )
        assertTrue(result.spaces.isEmpty())
        assertNull(result.selectedSpaceId)
        assertTrue(result.clearedDemo)
    }

    @Test
    fun alreadyNormalStateIsUnchanged() {
        val result = DemoMigration.apply(
            spaces = listOf(real),
            selectedSpaceId = real.id,
            demoMode = false
        )
        assertFalse(result.clearedDemo)
        assertEquals(listOf(real), result.spaces)
        assertEquals("space-real", result.selectedSpaceId)
    }
}
