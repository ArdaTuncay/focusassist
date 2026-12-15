package com.ardatuncay.focusassist.domain.breakdown

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalRuleBreakdownProviderTest {

    @Test
    fun `uppercase Turkish shopping keyword matches the lowercase template`() = runTest {
        val expected = LocalRuleBreakdownProvider.breakDown("alışveriş yap")
        assertEquals(expected, LocalRuleBreakdownProvider.breakDown("ALIŞVERİŞ YAP"))
    }

    @Test
    fun `cleaning keyword returns cleaning template`() = runTest {
        val result = LocalRuleBreakdownProvider.breakDown("Mutfağı temizle")

        assertEquals(BreakdownSource.LOCAL, result.source)
        assertTrue(result.steps.first().text.contains("köşe"))
    }

    @Test
    fun `email keyword returns email template`() = runTest {
        val result = LocalRuleBreakdownProvider.breakDown("Hocaya e-posta yaz")

        assertTrue(result.steps.any { it.text.contains("konu satırı") })
    }

    @Test
    fun `call keyword returns call template`() = runTest {
        val result = LocalRuleBreakdownProvider.breakDown("Doktoru ara randevu al")

        assertTrue(result.steps.any { it.text.contains("numara") || it.text.contains("Numara") })
    }

    @Test
    fun `shopping keyword returns shopping template`() = runTest {
        val result = LocalRuleBreakdownProvider.breakDown("Market alışverişi yap")

        assertTrue(result.steps.any { it.text.contains("buzdolabı") })
    }

    @Test
    fun `paperwork keyword returns paperwork template`() = runTest {
        val result = LocalRuleBreakdownProvider.breakDown("Vergi evrakını doldur")

        assertTrue(result.steps.any { it.text.contains("belge") })
    }

    @Test
    fun `unknown task falls back to generic safe default`() = runTest {
        val result = LocalRuleBreakdownProvider.breakDown("Kozmik bilinç genişletme ritüeli")

        assertEquals(3, result.steps.size)
        assertEquals("Göreve başlamak için gereken tek bir şeyi hazırla", result.steps.first().text)
    }

    @Test
    fun `steps are ordered starting from one`() = runTest {
        val result = LocalRuleBreakdownProvider.breakDown("Bulaşıkları yıka")

        assertEquals((1..result.steps.size).toList(), result.steps.map { it.order })
    }
}
