package com.dnnypck.capacitiesquicknotepro.data.oauth

import android.content.Intent

/**
 * Flags for the Capacities sign-in browser. Must NOT use FLAG_ACTIVITY_NO_HISTORY:
 * Capacities emails a login code, and that flag destroys the tab when the user
 * switches to their mail app.
 */
object OAuthBrowser {
    fun launchFlags(fromActivity: Boolean): Int {
        return if (fromActivity) 0 else Intent.FLAG_ACTIVITY_NEW_TASK
    }
}
