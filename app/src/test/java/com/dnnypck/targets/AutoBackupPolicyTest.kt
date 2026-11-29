package com.dnnypck.capacitiesquicknotepro

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoBackupPolicyTest {
    @Test
    fun androidAutoBackupIsDisabledSoUninstallDoesNotRestoreDemoOrPrefs() {
        val manifest = readSource("src/main/AndroidManifest.xml")
        assertTrue(
            "allowBackup must be false so Google backup cannot restore leftover demo/sign-in state",
            Regex("""android:allowBackup\s*=\s*"false"""").containsMatchIn(manifest)
        )
        assertFalse(Regex("""android:allowBackup\s*=\s*"true"""").containsMatchIn(manifest))
    }

    @Test
    fun backupRulesExcludeAppPreferencesAndNoteBodies() {
        val backup = readSource("src/main/res/xml/backup_rules.xml")
        val extraction = readSource("src/main/res/xml/data_extraction_rules.xml")
        for (xml in listOf(backup, extraction)) {
            assertTrue(xml.contains("capacities_preferences.xml"))
            assertTrue(xml.contains("capacities_secure_prefs.xml"))
            assertTrue(xml.contains("note_outbox.json"))
        }
    }

    private fun readSource(relativeToApp: String): String {
        val candidates = listOf(
            File(relativeToApp),
            File("app/$relativeToApp")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Missing $relativeToApp (cwd=${File(".").canonicalPath})")
        return file.readText()
    }
}
