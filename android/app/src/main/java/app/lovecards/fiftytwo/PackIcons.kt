package app.lovecards.fiftytwo

import androidx.compose.ui.graphics.Color

object PackIcons {
    fun accent(id: String?): Color = when (id) {
        "soulmates" -> Color(0xFFD7655B)
        "deep" -> Color(0xFF2F3A8F)
        "long_distance" -> Color(0xFFE0528A)
        "spicy" -> Color(0xFFF2542D)
        "wyr" -> Color(0xFFB8804F)
        "dares" -> Color(0xFFD61F7A)
        else -> Color(0xFFE8336B)
    }

    fun mascot(id: String?): Int = when (id) {
        "soulmates" -> R.drawable.mascot_soulmates
        "deep" -> R.drawable.mascot_deep
        "long_distance" -> R.drawable.mascot_long_distance
        "spicy" -> R.drawable.mascot_spicy
        "wyr" -> R.drawable.mascot_wyr
        "dares" -> R.drawable.mascot_dares
        "our_cards" -> R.drawable.mascot_our_cards
        else -> R.drawable.mascot_couple
    }

    fun emoji(id: String?): String = when (id) {
        "soulmates" -> "♾️"
        "deep" -> "🌙"
        "long_distance" -> "✈️"
        "spicy" -> "🔥"
        "wyr" -> "❓"
        "dares" -> "🎯"
        "our_cards" -> "✏️"
        else -> "❤️"
    }
}
