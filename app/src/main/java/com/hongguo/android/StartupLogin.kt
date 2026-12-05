package com.hongguo.android

import android.content.Context
import com.hongguo.account.AccountSessionStatus

internal enum class StartupLoginRoute { LOADING, LOGIN, HOME }

internal fun startupLoginRoute(completed: Boolean, session: AccountSessionStatus, hasLocalProfile: Boolean): StartupLoginRoute = when {
    completed || hasLocalProfile || session == AccountSessionStatus.LOGGED_IN ||
        session == AccountSessionStatus.WEBSITE_ONLY -> StartupLoginRoute.HOME
    // The repository starts in RESTORING without a profile until the local store is read.
    session == AccountSessionStatus.RESTORING -> StartupLoginRoute.LOADING
    else -> StartupLoginRoute.LOGIN
}

internal class StartupLoginPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    val completed: Boolean get() = preferences.getBoolean(COMPLETED, false)
    fun complete() = preferences.edit().putBoolean(COMPLETED, true).apply()

    companion object {
        const val FILE = "startup_login"
        const val COMPLETED = "completed"
    }
}
