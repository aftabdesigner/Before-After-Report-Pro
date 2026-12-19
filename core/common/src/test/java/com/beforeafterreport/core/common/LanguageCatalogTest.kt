package com.beforeafterreport.core.common

import com.beforeafterreport.core.common.locale.LanguageCatalog
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LanguageCatalogTest {
    @Test
    fun catalog_hasThirtyTwoLanguagesIncludingUrduRtl() {
        assertThat(LanguageCatalog.all).hasSize(32)
        assertThat(LanguageCatalog.isRtl("ur")).isTrue()
        assertThat(LanguageCatalog.isRtl("ar")).isTrue()
        assertThat(LanguageCatalog.isRtl("en")).isFalse()
    }

    @Test
    fun search_matchesNativeAndEnglishNames() {
        val urdu = LanguageCatalog.search("urdu")
        assertThat(urdu.map { it.tag }).contains("ur")
        val spanish = LanguageCatalog.search("Español")
        assertThat(spanish.map { it.tag }).contains("es")
    }
}
