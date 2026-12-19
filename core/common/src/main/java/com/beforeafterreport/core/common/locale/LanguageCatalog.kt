package com.beforeafterreport.core.common.locale

data class AppLanguage(
    val tag: String,
    val nativeName: String,
    val englishName: String,
    val region: String,
    val rtl: Boolean = false,
)

object LanguageCatalog {
    val all: List<AppLanguage> = listOf(
        AppLanguage("en", "English", "English", "United States"),
        AppLanguage("ur", "اردو", "Urdu", "Pakistan", rtl = true),
        AppLanguage("ar", "العربية", "Arabic", "Saudi Arabia", rtl = true),
        AppLanguage("es", "Español", "Spanish", "Spain"),
        AppLanguage("fr", "Français", "French", "France"),
        AppLanguage("de", "Deutsch", "German", "Germany"),
        AppLanguage("pt", "Português", "Portuguese", "Brazil"),
        AppLanguage("hi", "हिन्दी", "Hindi", "India"),
        AppLanguage("zh", "中文", "Chinese", "China"),
        AppLanguage("ja", "日本語", "Japanese", "Japan"),
        AppLanguage("ko", "한국어", "Korean", "Korea"),
        AppLanguage("it", "Italiano", "Italian", "Italy"),
        AppLanguage("nl", "Nederlands", "Dutch", "Netherlands"),
        AppLanguage("pl", "Polski", "Polish", "Poland"),
        AppLanguage("tr", "Türkçe", "Turkish", "Turkey"),
        AppLanguage("ru", "Русский", "Russian", "Russia"),
        AppLanguage("bn", "বাংলা", "Bengali", "Bangladesh"),
        AppLanguage("id", "Bahasa Indonesia", "Indonesian", "Indonesia"),
        AppLanguage("ms", "Bahasa Melayu", "Malay", "Malaysia"),
        AppLanguage("th", "ไทย", "Thai", "Thailand"),
        AppLanguage("vi", "Tiếng Việt", "Vietnamese", "Vietnam"),
        AppLanguage("fa", "فارسی", "Persian", "Iran", rtl = true),
        AppLanguage("he", "עברית", "Hebrew", "Israel", rtl = true),
        AppLanguage("sw", "Kiswahili", "Swahili", "Kenya"),
        AppLanguage("ta", "தமிழ்", "Tamil", "India"),
        AppLanguage("te", "తెలుగు", "Telugu", "India"),
        AppLanguage("mr", "मराठी", "Marathi", "India"),
        AppLanguage("gu", "ગુજરાતી", "Gujarati", "India"),
        AppLanguage("pa", "ਪੰਜਾਬੀ", "Punjabi", "India"),
        AppLanguage("uk", "Українська", "Ukrainian", "Ukraine"),
        AppLanguage("ro", "Română", "Romanian", "Romania"),
        AppLanguage("cs", "Čeština", "Czech", "Czechia"),
    )

    fun find(tag: String): AppLanguage =
        all.firstOrNull { it.tag.equals(tag, ignoreCase = true) } ?: all.first()

    fun search(query: String): List<AppLanguage> {
        if (query.isBlank()) return all
        val q = query.trim()
        return all.filter {
            it.nativeName.contains(q, true) ||
                it.englishName.contains(q, true) ||
                it.region.contains(q, true) ||
                it.tag.contains(q, true)
        }
    }

    fun isRtl(tag: String): Boolean = find(tag).rtl
}
