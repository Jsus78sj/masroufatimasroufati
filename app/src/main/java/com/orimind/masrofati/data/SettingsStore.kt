package com.orimind.masrofati.data

import android.content.Context

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("masrofati_settings", Context.MODE_PRIVATE)

    var currency: String
        get() = prefs.getString("currency", "ر.ي") ?: "ر.ي"
        set(value) = prefs.edit().putString("currency", value).apply()
}
