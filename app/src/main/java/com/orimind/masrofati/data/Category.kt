package com.orimind.masrofati.data

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.orimind.masrofati.R

enum class Category(
    val id: String,
    @StringRes val labelRes: Int,
    val emoji: String,
    val color: Color
) {
    FOOD("food", R.string.cat_food, "🍽️", Color(0xFFEF5350)),
    TRANSPORT("transport", R.string.cat_transport, "🚗", Color(0xFF42A5F5)),
    BILLS("bills", R.string.cat_bills, "🧾", Color(0xFFFFA726)),
    SHOPPING("shopping", R.string.cat_shopping, "🛍️", Color(0xFFAB47BC)),
    HEALTH("health", R.string.cat_health, "💊", Color(0xFF26A69A)),
    HOME("home", R.string.cat_home, "🏠", Color(0xFF8D6E63)),
    FUN("fun", R.string.cat_fun, "🎉", Color(0xFFEC407A)),
    OTHER("other", R.string.cat_other, "📌", Color(0xFF78909C));

    companion object {
        fun from(id: String): Category = entries.firstOrNull { it.id == id } ?: OTHER
    }
}
