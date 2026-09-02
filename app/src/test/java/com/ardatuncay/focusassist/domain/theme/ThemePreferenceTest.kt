package com.ardatuncay.focusassist.domain.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePreferenceTest {

    @Test
    fun `fromStorageValue maps known names back to the enum`() {
        assertEquals(ThemePreference.LIGHT, ThemePreference.fromStorageValue("LIGHT"))
        assertEquals(ThemePreference.DARK, ThemePreference.fromStorageValue("DARK"))
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromStorageValue("SYSTEM"))
    }

    @Test
    fun `fromStorageValue falls back to SYSTEM for null or unknown values`() {
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromStorageValue(null))
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromStorageValue("nonsense"))
        assertEquals(ThemePreference.DEFAULT, ThemePreference.fromStorageValue(null))
    }

    @Test
    fun `LIGHT always resolves to light regardless of system setting`() {
        assertFalse(resolveDarkTheme(ThemePreference.LIGHT, systemInDarkTheme = true))
        assertFalse(resolveDarkTheme(ThemePreference.LIGHT, systemInDarkTheme = false))
    }

    @Test
    fun `DARK always resolves to dark regardless of system setting`() {
        assertTrue(resolveDarkTheme(ThemePreference.DARK, systemInDarkTheme = true))
        assertTrue(resolveDarkTheme(ThemePreference.DARK, systemInDarkTheme = false))
    }

    @Test
    fun `SYSTEM follows whatever the system reports`() {
        assertTrue(resolveDarkTheme(ThemePreference.SYSTEM, systemInDarkTheme = true))
        assertFalse(resolveDarkTheme(ThemePreference.SYSTEM, systemInDarkTheme = false))
    }
}
