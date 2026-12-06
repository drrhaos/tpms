package com.tpms.app.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageTest {

    @Test
    fun plainLanguageTags() {
        assertEquals(AppLanguage.RUSSIAN, AppLanguage.fromTag("ru"))
        assertEquals(AppLanguage.GERMAN, AppLanguage.fromTag("de-AT"))
        assertEquals(AppLanguage.UKRAINIAN, AppLanguage.fromTag("uk-UA"))
    }

    @Test
    fun regionalTagsMatchByLanguage() {
        assertEquals(AppLanguage.PORTUGUESE_BR, AppLanguage.fromTag("pt-BR"))
        assertEquals(AppLanguage.PORTUGUESE_BR, AppLanguage.fromTag("pt"))
        assertEquals(AppLanguage.CHINESE_SIMPLIFIED, AppLanguage.fromTag("zh-Hans-CN"))
        assertEquals(AppLanguage.CHINESE_SIMPLIFIED, AppLanguage.fromTag("zh_CN"))
    }

    @Test
    fun indonesianLegacyCode() {
        // Java's Locale still says "in" for Indonesian; the resources are values-in.
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromTag("in"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromTag("id-ID"))
    }

    @Test
    fun unknownOrEmpty_isSystem() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("ja"))
    }

    @Test
    fun everyLanguageRoundTripsAndHasItsOwnName() {
        AppLanguage.entries.filter { it != AppLanguage.SYSTEM }.forEach {
            assertEquals(it, AppLanguage.fromTag(it.tag))
            assertTrue(it.name, it.nativeName.isNotBlank())
        }
    }
}
