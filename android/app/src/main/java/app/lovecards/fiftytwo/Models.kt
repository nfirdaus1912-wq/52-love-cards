package app.lovecards.fiftytwo

data class RemoteCatalog(val version: Int = 1, val packs: List<RemotePack> = emptyList())
data class RemotePack(
    val id: String = "",
    val name: String = "",
    val blurb: String = "",
    val cards: List<RemoteCard> = emptyList(),
)
data class RemoteCard(
    val id: String,
    val text: String,
    val mood: String,
    val roundType: String,
    val intensity: String,
    val highlight: String? = null,
    val options: List<String>? = null,
)

data class Card(
    val id: String,
    val packId: String,
    val packName: String,
    val text: String,
    val mood: String,
    val roundType: String,
    val intensity: String,
    val source: String = "remote",
    val highlight: String? = null,
    val options: List<String>? = null,
)

enum class Mode { Romantic, Challenge, Mix }

data class PlayCard(
    val card: Card,
    val holderIsA: Boolean,
)

data class CustomCard(
    val id: String,
    val packId: String,
    val text: String,
    val mood: String,
    val roundType: String,
    val intensity: String,
)
