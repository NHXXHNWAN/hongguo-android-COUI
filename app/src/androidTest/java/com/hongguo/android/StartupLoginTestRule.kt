package com.hongguo.android

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.TestRule
import org.junit.runners.model.Statement

internal fun startupLoginCompletedRule() = TestRule { base, _ ->
    object : Statement() {
        override fun evaluate() = withStartupLoginPreference(true) { base.evaluate() }
    }
}

internal fun <T> withStartupLoginPreference(completed: Boolean?, block: () -> T): T {
    val preferences = InstrumentationRegistry.getInstrumentation().targetContext
        .getSharedPreferences(StartupLoginPreferences.FILE, Context.MODE_PRIVATE)
    val key = StartupLoginPreferences.COMPLETED
    val previous = preferences.getBoolean(key, false).takeIf { preferences.contains(key) }
    fun write(value: Boolean?) {
        val edit = preferences.edit()
        if (value == null) edit.remove(key) else edit.putBoolean(key, value)
        check(edit.commit())
    }
    try {
        write(completed)
        return block()
    } finally {
        write(previous)
    }
}
