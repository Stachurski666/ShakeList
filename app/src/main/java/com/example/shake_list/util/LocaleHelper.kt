package com.example.shake_list.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    // Ograniczamy język tylko do PL/EN.
    private fun normalize(tag: String): String {
        return if (tag.lowercase() == "en") "en" else "pl"
    }

    // Zwraca Context z podmienionym Locale, używany w attachBaseContext() w MainActivity.
    fun wrapContext(base: Context, languageTag: String): Context {
        val lang = normalize(languageTag)
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)

        return base.createConfigurationContext(config)
    }
}
