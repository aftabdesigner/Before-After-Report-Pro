package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.locale.LanguageCatalog
import com.beforeafterreport.core.common.locale.LanguageFlags
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LanguageCatalogTest {
    @Test
    fun catalog_hasOneHundredEightyFourLanguagesIncludingUrduRtl() {
        assertThat(LanguageCatalog.all).hasSize(184)
        assertThat(LanguageCatalog.all.map { it.tag }.toSet()).hasSize(184)
        assertThat(LanguageCatalog.isRtl("ur")).isTrue()
        assertThat(LanguageCatalog.isRtl("ar")).isTrue()
        assertThat(LanguageCatalog.isRtl("he")).isTrue()
        assertThat(LanguageCatalog.isRtl("en")).isFalse()
        assertThat(LanguageCatalog.all.count { it.translated }).isEqualTo(32)
    }

    @Test
    fun search_matchesNativeAndEnglishNames() {
        val urdu = LanguageCatalog.search("urdu")
        assertThat(urdu.map { it.tag }).contains("ur")
        val spanish = LanguageCatalog.search("Español")
        assertThat(spanish.map { it.tag }).contains("es")
        val afar = LanguageCatalog.search("Afar")
        assertThat(afar.map { it.tag }).contains("aa")
    }

    @Test
    fun flags_resolveForCatalogTags() {
        LanguageCatalog.all.forEach { language ->
            assertThat(LanguageFlags.drawableRes(language.tag)).isNotEqualTo(0)
        }
        assertThat(LanguageFlags.drawableRes("en")).isEqualTo(LanguageFlags.drawableRes("EN"))
    }
}
