package com.masroofati

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

object Prefs {
    private const val FILE = "masroofati_prefs"
    const val KEY_LANG = "lang"
    const val KEY_CURRENCY = "currency"

    fun get(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun language(context: Context): String =
        get(context).getString(KEY_LANG, "ar") ?: "ar"

    fun setLanguage(context: Context, lang: String) {
        get(context).edit().putString(KEY_LANG, lang).apply()
    }

    fun currency(context: Context): String =
        get(context).getString(KEY_CURRENCY, null) ?: context.getString(R.string.default_currency)

    fun setCurrency(context: Context, value: String) {
        get(context).edit().putString(KEY_CURRENCY, value).apply()
    }
}

object LocaleHelper {
    fun wrap(context: Context): Context {
        val locale = Locale(Prefs.language(context))
        Locale.setDefault(locale)
        val config = android.content.res.Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
