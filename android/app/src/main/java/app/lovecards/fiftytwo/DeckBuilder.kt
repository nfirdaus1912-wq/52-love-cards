package app.lovecards.fiftytwo

object DeckBuilder {
    fun session(
        all: List<Card>,
        packId: String?,
        mode: Mode,
        count: Int,
        used: Set<String>,
    ): List<PlayCard> {
        val n = count.coerceIn(2, 20)
        val scoped = all.filter { packId == null || it.packId == packId }
        val pool = when (mode) {
            Mode.Romantic -> scoped.filter { it.mood == "romantic" }
            Mode.Challenge -> scoped.filter { it.mood == "challenge" }
            Mode.Mix -> scoped
        }.ifEmpty { scoped }.ifEmpty { all }
        val fresh = pool.filter { it.id !in used }.shuffled()
        val seen = pool.filter { it.id in used }.shuffled()
        val combined = fresh + seen
        if (combined.isEmpty()) return emptyList()
        val cards = if (combined.size >= n) combined.take(n) else {
            buildList {
                while (size < n) addAll(combined)
            }.take(n)
        }
        return cards.mapIndexed { i, c -> PlayCard(c, holderIsA = i % 2 == 0) }
    }
}
