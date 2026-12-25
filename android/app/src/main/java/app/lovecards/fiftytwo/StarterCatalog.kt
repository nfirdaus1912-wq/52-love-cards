package app.lovecards.fiftytwo

object StarterCatalog {
    val catalog = RemoteCatalog(
        version = 0,
        packs = listOf(
            RemotePack(
                id = "couple",
                name = "Couple",
                blurb = "Questions that leave you feeling closer.",
                cards = listOf(
                    RemoteCard("couple-1", "What ordinary weekday moment with them would you replay if you could?", "romantic", "know_me", "light", "weekday moment"),
                    RemoteCard("couple-2", "Which of their laughs is your favorite, and what usually causes it?", "romantic", "know_me", "light", "their laughs"),
                    RemoteCard("couple-3", "What is one thing they do that makes you feel chosen, not just included?", "romantic", "know_me", "medium", "feel chosen"),
                    RemoteCard("couple-4", "If you planned a perfect nothing-day together, how would it start?", "romantic", "know_me", "light", "perfect nothing-day"),
                    RemoteCard("couple-5", "What compliment from them do you still remember word for word?", "romantic", "know_me", "medium", "word for word"),
                    RemoteCard("couple-6", "Hold their hand and name three things you noticed about them this week.", "challenge", "your_turn", "light", "Hold their hand"),
                    RemoteCard("couple-7", "Tell them a story about the first time you felt proud to be theirs.", "challenge", "your_turn", "medium", "proud to be theirs"),
                    RemoteCard("couple-8", "What small ritual would you like to start as a pair this month?", "romantic", "know_me", "light", "small ritual"),
                    RemoteCard("couple-9", "What is a tiny way they take care of you that they might not notice?", "romantic", "know_me", "light", "take care of you"),
                    RemoteCard("couple-10", "Say one thing you want more of together, without blaming anyone.", "challenge", "your_turn", "medium", "more of together"),
                    RemoteCard("couple-11", "What song would you put on if you wanted them to come sit closer?", "romantic", "know_me", "light", "come sit closer"),
                    RemoteCard("couple-12", "Name a habit of theirs you secretly hope never changes.", "romantic", "know_me", "light", "never changes"),
                ),
            ),
            RemotePack(
                id = "soulmates",
                name = "Soulmates",
                blurb = "Get real and go a little deeper.",
                cards = listOf(
                    RemoteCard("soul-1", "When do they feel most like home to you?", "romantic", "know_me", "medium", "most like home"),
                    RemoteCard("soul-2", "What part of their inner world do you still want more time inside?", "romantic", "know_me", "medium", "inner world"),
                    RemoteCard("soul-3", "If you had to describe their kindness in one scene, what would it be?", "romantic", "know_me", "light", "their kindness"),
                    RemoteCard("soul-4", "What fear of yours do they already know how to sit with?", "romantic", "know_me", "medium", "fear of yours"),
                    RemoteCard("soul-5", "Look at them for ten seconds, then say the first true thing you feel.", "challenge", "your_turn", "medium", "first true thing"),
                    RemoteCard("soul-6", "Name a future version of the two of you that you actually want, not a fantasy.", "challenge", "your_turn", "medium", "future version"),
                    RemoteCard("soul-7", "What would you protect in this relationship even on a hard week?", "romantic", "know_me", "medium", "protect"),
                    RemoteCard("soul-8", "Where do you still need to be braver with them?", "romantic", "know_me", "medium", "be braver"),
                    RemoteCard("soul-9", "What do you trust them with that you do not trust easily?", "romantic", "know_me", "medium", "do not trust easily"),
                    RemoteCard("soul-10", "Finish this sentence out loud: I feel closest to you when…", "challenge", "your_turn", "light", "I feel closest to you"),
                    RemoteCard("soul-11", "What part of their personality still surprises you?", "romantic", "know_me", "medium", "still surprises you"),
                    RemoteCard("soul-12", "When did you first think: this person gets me?", "romantic", "know_me", "medium", "this person gets me"),
                ),
            ),
        ),
    )
}
