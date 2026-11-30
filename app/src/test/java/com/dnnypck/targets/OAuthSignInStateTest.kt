package com.dnnypck.capacitiesquicknotepro

import android.content.Intent
import com.dnnypck.capacitiesquicknotepro.data.oauth.OAuthBrowser
import com.dnnypck.capacitiesquicknotepro.data.oauth.TokenStore
import com.dnnypck.targets.data.model.PendingOAuthSession
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OAuthSignInStateTest {
    @Test
    fun pendingSessionSurvivesStoreReload() {
        val prefs = MapSharedPreferences()
        val first = TokenStore(prefs)
        first.savePendingSession(
            PendingOAuthSession(state = "st", codeVerifier = "ver", createdAtEpochMs = 42)
        )

        val reloaded = TokenStore(prefs)
        val pending = reloaded.getPendingSession()
        assertNotNull(pending)
        assertEquals("st", pending!!.state)
        assertEquals("ver", pending.codeVerifier)
        assertEquals(42L, pending.createdAtEpochMs)
    }

    @Test
    fun signInBrowserKeepsHistorySoEmailCodePageCanSurviveLeavingTheApp() {
        val fromActivity = OAuthBrowser.launchFlags(fromActivity = true)
        val fromService = OAuthBrowser.launchFlags(fromActivity = false)
        assertEquals(0, fromActivity and Intent.FLAG_ACTIVITY_NO_HISTORY)
        assertEquals(0, fromService and Intent.FLAG_ACTIVITY_NO_HISTORY)
        assertEquals(Intent.FLAG_ACTIVITY_NEW_TASK, fromService)
        assertEquals(0, fromActivity)
    }

    @Test
    fun noHistoryFlagWouldFinishTheTabWhenUserOpensMail() {
        assertTrue(Intent.FLAG_ACTIVITY_NO_HISTORY != 0)
        assertFalse(
            OAuthBrowser.launchFlags(true) and Intent.FLAG_ACTIVITY_NO_HISTORY != 0
        )
    }

    @Test
    fun coordinatorDoesNotAttachNoHistoryToTheSignInTab() {
        val candidates = listOf(
            File("src/main/java/com/dnnypck/targets/data/oauth/OAuthCoordinator.kt"),
            File("app/src/main/java/com/dnnypck/targets/data/oauth/OAuthCoordinator.kt")
        )
        val source = candidates.first { it.exists() }.readText()
        assertTrue(source.contains("OAuthBrowser.launchFlags"))
        assertFalse(source.contains("FLAG_ACTIVITY_NO_HISTORY"))
    }
}
