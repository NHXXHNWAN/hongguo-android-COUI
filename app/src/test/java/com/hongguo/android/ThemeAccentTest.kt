package com.hongguo.android

import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.theme.COUIThemeColors
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme
import io.github.suqi8.coui.kmp.theme.withThemeColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** 第二十七轮主题色：持久化 key 稳定、存取往返、COUI 色族解析与浅/深色生效。 */
class ThemeAccentTest {
    @Test fun persistedKeysAreStableAndUnknownFallsBackToBlue() {
        assertEquals(listOf("dynamic", "blue", "green", "red", "orange", "yellow", "purple", "pink"), ThemeAccent.entries.map { it.key })
        ThemeAccent.entries.forEach { assertEquals(it, ThemeAccent.fromKey(it.key)) }
        assertEquals(ThemeAccent.BLUE, ThemeAccent.fromKey(null))
        assertEquals(ThemeAccent.BLUE, ThemeAccent.fromKey("removed-color"))
    }

    @Test fun saveAndReadBackEveryAccent() {
        val preferences = MemoryPreferences()
        assertEquals(ThemeAccent.BLUE, ThemeAccent.read(preferences))
        ThemeAccent.entries.forEach { accent ->
            ThemeAccent.write(preferences, accent)
            assertEquals(accent.key, preferences.getString(ThemePreferences.ACCENT, null))
            assertEquals(accent, ThemeAccent.read(preferences))
        }
        // 其它外观设置不受影响。
        assertNull(preferences.getString(ThemePreferences.MODE, null))
    }

    @Test fun defaultBlueAddsNoOverlaySoUpgradesLookIdentical() {
        assertNull(ThemeAccent.BLUE.resolveFamily(null, null))
        assertNull(ThemeAccent.BLUE.resolveFamily(Color.Red, Color.Red))
    }

    @Test fun presetsAreOfficialCouiFamilies() {
        assertEquals(COUIThemeColors.Green, ThemeAccent.GREEN.resolveFamily(null, null))
        assertEquals(COUIThemeColors.Red, ThemeAccent.RED.resolveFamily(null, null))
        assertEquals(COUIThemeColors.Orange, ThemeAccent.ORANGE.resolveFamily(null, null))
        assertEquals(COUIThemeColors.Yellow, ThemeAccent.YELLOW.resolveFamily(null, null))
        assertEquals(COUIThemeColors.SingleEighth, ThemeAccent.PURPLE.resolveFamily(null, null))
        assertEquals(COUIThemeColors.RedThird, ThemeAccent.PINK.resolveFamily(null, null))
    }

    @Test fun followSystemUsesSystemAccentAndFallsBackToBlue() {
        assertNull(ThemeAccent.DYNAMIC.resolveFamily(null, null))
        val light = Color(0xFF6750A4); val dark = Color(0xFFD0BCFF)
        val family = ThemeAccent.DYNAMIC.resolveFamily(light, dark)
        assertNotNull(family)
        assertEquals(light, family!!.light.primary)
        assertEquals(dark, family.dark.primary)
        assertEquals(light, ThemeAccent.DYNAMIC.resolveFamily(light, null)!!.dark.primary)
    }

    @Test fun accentReachesPrimaryInLightAndDark() {
        val green = ThemeAccent.GREEN.resolveFamily(null, null)!!
        val lightGreen = lightColorScheme().withThemeColor(green)
        val darkGreen = darkColorScheme().withThemeColor(green)
        assertEquals(Color(0xFF00BD13), lightGreen.primary)
        assertEquals(green.dark.primary, darkGreen.primary)
        assertNotEquals(lightColorScheme().primary, lightGreen.primary)
        // 中性色不变。
        assertEquals(lightColorScheme().backgroundWithCard, lightGreen.backgroundWithCard)
        // 页面读的 HongguoPalette 的强调色跟着变。
        assertEquals(lightGreen.primary, couiHongguoPalette(lightGreen).accent)
    }

    private class MemoryPreferences : SharedPreferences {
        private val values = linkedMapOf<String, Any>()
        override fun getAll(): MutableMap<String, *> = values.toMutableMap()
        override fun contains(key: String?): Boolean = values.containsKey(key)
        override fun getString(key: String?, defValue: String?): String? = values[key] as? String ?: defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            (values[key] as? Set<String>)?.toMutableSet() ?: defValues
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
        override fun getInt(key: String?, defValue: Int): Int = values[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = values[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = values[key] as? Float ?: defValue
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = linkedMapOf<String, Any?>()
            private var clearFirst = false
            private fun put(key: String?, value: Any?): SharedPreferences.Editor = apply { if (key != null) pending[key] = value }
            override fun putString(key: String?, value: String?) = put(key, value)
            override fun putStringSet(key: String?, values: MutableSet<String>?) = put(key, values?.toSet())
            override fun putBoolean(key: String?, value: Boolean) = put(key, value)
            override fun putInt(key: String?, value: Int) = put(key, value)
            override fun putLong(key: String?, value: Long) = put(key, value)
            override fun putFloat(key: String?, value: Float) = put(key, value)
            override fun remove(key: String?) = put(key, null)
            override fun clear(): SharedPreferences.Editor = apply { clearFirst = true }
            override fun commit(): Boolean {
                if (clearFirst) values.clear()
                pending.forEach { (key, value) -> if (value == null) values.remove(key) else values[key] = value }
                return true
            }
            override fun apply() { commit() }
        }
    }
}
