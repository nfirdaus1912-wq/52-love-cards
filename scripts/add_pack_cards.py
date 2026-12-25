import json
from pathlib import Path

path = Path(__file__).resolve().parents[1] / "netlify" / "public" / "packs.json"
data = json.loads(path.read_text(encoding="utf-8"))

new_by_pack = {
    "couple": [
        ("What is one quiet habit of theirs that still softens your whole day?", "quiet habit", "romantic", "know_me", "light"),
        ("When do you feel most like a team instead of two people managing life?", "most like a team", "romantic", "know_me", "medium"),
        ("What recent small kindness from them do you want them to know landed?", "small kindness", "romantic", "know_me", "light"),
        ("If tonight had one rule for closeness, what would you choose?", "one rule for closeness", "romantic", "know_me", "medium"),
        ("What do you hope they never stop asking you about?", "never stop asking", "romantic", "know_me", "medium"),
        ("Tell them one thing you noticed they got better at this year.", "got better at", "challenge", "your_turn", "light"),
        ("Hold eye contact and say the first good memory that comes up.", "first good memory", "challenge", "your_turn", "light"),
        ("What ordinary errand becomes better when they are with you?", "ordinary errand", "romantic", "know_me", "light"),
        ("Which of your moods do they handle with the most care?", "handle with the most care", "romantic", "know_me", "medium"),
        ("What would a perfect lazy morning look like for both of you?", "perfect lazy morning", "romantic", "know_me", "light"),
        ("Name one way they make hard days feel less heavy.", "less heavy", "romantic", "know_me", "medium"),
        ("What compliment about your relationship still makes you shy?", "makes you shy", "romantic", "know_me", "medium"),
        ("Trade phones for one minute and show each other a favorite photo of you two.", "favorite photo", "challenge", "your_turn", "light"),
        ("What is something you want more of from them that is not expensive?", "want more of", "romantic", "know_me", "medium"),
        ("When did they last surprise you in a gentle way?", "surprise you", "romantic", "know_me", "light"),
        ("Say out loud one thing you are proud of in how you love them.", "proud of in how you love", "challenge", "your_turn", "medium"),
        ("What shared joke still works no matter how tired you both are?", "shared joke", "romantic", "know_me", "light"),
        ("If your week had a highlight reel of them, which moment makes the cut?", "highlight reel", "romantic", "know_me", "light"),
        ("What do you want them to feel when they walk into a room you are in?", "walk into a room", "romantic", "know_me", "medium"),
        ("Write a one-line love note and read it to them now.", "one-line love note", "challenge", "your_turn", "light"),
    ],
    "soulmates": [
        ("What part of them feels oldest and most familiar to you?", "oldest and most familiar", "romantic", "know_me", "medium"),
        ("When did you first think, this person is rare?", "this person is rare", "romantic", "know_me", "medium"),
        ("What do they understand about you without needing a full explanation?", "without needing", "romantic", "know_me", "medium"),
        ("Which shared silence feels intimate instead of empty?", "shared silence", "romantic", "know_me", "light"),
        ("What dream of yours do they protect even when you doubt it?", "dream of yours", "romantic", "know_me", "medium"),
        ("Tell them one way your soul feels safer with them than alone.", "soul feels safer", "challenge", "your_turn", "medium"),
        ("What would you want them to know if words were suddenly limited today?", "words were suddenly limited", "romantic", "know_me", "medium"),
        ("Which of their values made you fall harder, not just faster?", "fall harder", "romantic", "know_me", "medium"),
        ("What future chapter already feels written with them in it?", "future chapter", "romantic", "know_me", "light"),
        ("When do they feel most like destiny and least like coincidence?", "most like destiny", "romantic", "know_me", "spicy"),
        ("Hold their face gently and say one true thing about who they are to you.", "who they are to you", "challenge", "your_turn", "medium"),
        ("What wound of yours do they meet with patience instead of panic?", "meet with patience", "romantic", "know_me", "medium"),
        ("What ordinary phrase from them sounds like home?", "sounds like home", "romantic", "know_me", "light"),
        ("If love had a fingerprint, what detail of theirs would be on it?", "detail of theirs", "romantic", "know_me", "medium"),
        ("Name one way they changed your definition of forever.", "definition of forever", "romantic", "know_me", "medium"),
        ("Tell them a moment you felt spiritually aligned with them.", "spiritually aligned", "challenge", "your_turn", "medium"),
        ("What do you trust them with that you rarely trust anyone else with?", "rarely trust anyone", "romantic", "know_me", "medium"),
        ("When do you feel most chosen by them in a quiet way?", "most chosen", "romantic", "know_me", "light"),
        ("What would you protect about this bond at any cost?", "protect about this bond", "romantic", "know_me", "medium"),
        ("Say the sentence you hope they never forget hearing from you.", "never forget hearing", "challenge", "your_turn", "medium"),
    ],
    "deep": [
        ("What truth about yourself are you still learning to say out loud?", "still learning to say", "romantic", "know_me", "medium"),
        ("Where do you go emotionally when you feel misunderstood?", "feel misunderstood", "romantic", "know_me", "medium"),
        ("What fear about closeness still visits you sometimes?", "fear about closeness", "romantic", "know_me", "medium"),
        ("Which apology from your past still needs a better ending?", "better ending", "romantic", "know_me", "medium"),
        ("What does emotional safety look like for you in this season?", "emotional safety", "romantic", "know_me", "medium"),
        ("Tell them one story you usually edit before sharing.", "usually edit", "challenge", "your_turn", "medium"),
        ("What belief about deserving love are you rewriting right now?", "deserving love", "romantic", "know_me", "medium"),
        ("When do you feel most invisible, and what would help?", "most invisible", "romantic", "know_me", "medium"),
        ("What grief still lives in your body more than your words?", "still lives in your body", "romantic", "know_me", "spicy"),
        ("Which childhood need still shows up in your adult relationships?", "childhood need", "romantic", "know_me", "medium"),
        ("Ask them to listen for one minute while you speak without interrupting.", "listen for one minute", "challenge", "your_turn", "light"),
        ("What do you want forgiveness for that you have never asked?", "never asked", "romantic", "know_me", "spicy"),
        ("Where do you still abandon yourself to keep the peace?", "abandon yourself", "romantic", "know_me", "medium"),
        ("What would honest loneliness look like if you named it today?", "honest loneliness", "romantic", "know_me", "medium"),
        ("Which compliment do you struggle to receive, and why?", "struggle to receive", "romantic", "know_me", "light"),
        ("Share one insecurity and one strength in the same breath.", "same breath", "challenge", "your_turn", "medium"),
        ("What part of growing up still feels unfinished?", "still feels unfinished", "romantic", "know_me", "medium"),
        ("When did silence between you two feel heavy instead of soft?", "feel heavy", "romantic", "know_me", "medium"),
        ("What do you need people to stop assuming about you?", "stop assuming", "romantic", "know_me", "medium"),
        ("Tell them one truth you are ready to stop carrying alone.", "stop carrying alone", "challenge", "your_turn", "medium"),
    ],
    "long_distance": [
        ("What part of missing them is hardest to explain to other people?", "hardest to explain", "romantic", "know_me", "medium"),
        ("Which time zone moment feels most unfair right now?", "most unfair", "romantic", "know_me", "light"),
        ("What do you want your next reunion day to protect first?", "reunion day", "romantic", "know_me", "medium"),
        ("How do you want to be checked on when the distance feels loud?", "distance feels loud", "romantic", "know_me", "medium"),
        ("What digital ritual still makes you feel near them?", "feel near them", "romantic", "know_me", "light"),
        ("Send a voice note right now describing the room you are in.", "voice note", "challenge", "your_turn", "light"),
        ("What do you wish people understood about loving from afar?", "loving from afar", "romantic", "know_me", "medium"),
        ("Which shared countdown are you most attached to?", "shared countdown", "romantic", "know_me", "light"),
        ("What small package or letter would mean more than a big gift?", "more than a big gift", "romantic", "know_me", "light"),
        ("When the call ends, what feeling do you want to leave each other with?", "call ends", "romantic", "know_me", "medium"),
        ("Plan one tiny surprise they can open on a hard day.", "tiny surprise", "challenge", "your_turn", "light"),
        ("What local place do you want to show them first when they visit?", "show them first", "romantic", "know_me", "light"),
        ("How do you keep desire alive when touch is delayed?", "desire alive", "romantic", "know_me", "spicy"),
        ("What do you miss about their physical presence the most?", "physical presence", "romantic", "know_me", "medium"),
        ("Which long-distance boundary has actually helped you?", "boundary has actually helped", "romantic", "know_me", "medium"),
        ("Start a shared note titled After We Meet and add one line.", "After We Meet", "challenge", "your_turn", "light"),
        ("What fear about distance do you want them to reassure gently?", "reassure gently", "romantic", "know_me", "medium"),
        ("When do you feel closest even while apart?", "feel closest", "romantic", "know_me", "light"),
        ("What would make the next stretch apart feel more intentional?", "more intentional", "romantic", "know_me", "medium"),
        ("End this turn by saying one thing you are holding for them until you meet.", "holding for them", "challenge", "your_turn", "medium"),
    ],
    "spicy": [
        ("What look from them still flips a switch in you?", "flips a switch", "romantic", "know_me", "spicy"),
        ("Where do you want more tension that is playful, not pressured?", "more tension", "romantic", "know_me", "spicy"),
        ("What kind of teasing feels hot instead of annoying?", "feels hot", "romantic", "know_me", "spicy"),
        ("Which compliment about your body do you secretly want more of?", "about your body", "romantic", "know_me", "spicy"),
        ("What slow moment turns you on more than a rush?", "slow moment", "romantic", "know_me", "spicy"),
        ("Whisper one desire you have been too polite to say.", "too polite to say", "challenge", "your_turn", "spicy"),
        ("What outfit or detail of theirs distracts you the most?", "distracts you", "romantic", "know_me", "spicy"),
        ("Where do you want their attention to linger longer?", "linger longer", "romantic", "know_me", "spicy"),
        ("What aftercare makes intimacy feel safer for you?", "aftercare", "romantic", "know_me", "medium"),
        ("What fantasy is soft enough to share tonight?", "soft enough to share", "romantic", "know_me", "spicy"),
        ("Hold their hand and name one place you want to be kissed.", "want to be kissed", "challenge", "your_turn", "spicy"),
        ("What mood lighting or music changes everything for you?", "changes everything", "romantic", "know_me", "light"),
        ("What boundary around spice makes you feel freer, not smaller?", "feel freer", "romantic", "know_me", "medium"),
        ("Which everyday touch could become more intentional?", "more intentional", "romantic", "know_me", "spicy"),
        ("What do you want them to initiate more often?", "initiate more often", "romantic", "know_me", "spicy"),
        ("Describe one scene from a date night that stays private and honest.", "stays private", "challenge", "your_turn", "spicy"),
        ("What makes you feel desired without needing a performance?", "feel desired", "romantic", "know_me", "spicy"),
        ("When does confidence from them feel magnetic?", "feel magnetic", "romantic", "know_me", "spicy"),
        ("What is one yes you are curious about exploring together?", "curious about exploring", "romantic", "know_me", "spicy"),
        ("Say one sentence that would make tonight feel charged.", "feel charged", "challenge", "your_turn", "spicy"),
    ],
    "wyr": [
        ("Would they rather a rainy cabin weekend or a sunny city wander?", "rainy cabin weekend", "romantic", "know_me", "light"),
        ("Would they rather cook together in silence or talk through every step?", "cook together", "romantic", "know_me", "light"),
        ("Would they rather spontaneous road trips or carefully planned getaways?", "spontaneous road trips", "romantic", "know_me", "light"),
        ("Would they rather be spoiled with words or spoiled with gestures?", "spoiled with words", "romantic", "know_me", "light"),
        ("Would they rather a packed social Saturday or a locked-in couple day?", "locked-in couple day", "romantic", "know_me", "light"),
        ("Ask them to pick: breakfast in bed or dessert before dinner, then explain why.", "breakfast in bed", "challenge", "your_turn", "light"),
        ("Would they rather deep talks at midnight or soft talks at sunrise?", "deep talks at midnight", "romantic", "know_me", "light"),
        ("Would they rather matching outfits or totally opposite styles?", "matching outfits", "romantic", "know_me", "light"),
        ("Would they rather a surprise party for you or a private celebration for two?", "private celebration", "romantic", "know_me", "light"),
        ("Would they rather fix a problem immediately or sit with feelings first?", "sit with feelings first", "romantic", "know_me", "medium"),
        ("Have them choose: playlist of old songs or brand-new discoveries tonight.", "playlist of old songs", "challenge", "your_turn", "light"),
        ("Would they rather be known as funny or as deeply loyal?", "deeply loyal", "romantic", "know_me", "light"),
        ("Would they rather a lifetime of tiny adventures or a few huge ones?", "tiny adventures", "romantic", "know_me", "light"),
        ("Would they rather text all day or save everything for one long call?", "one long call", "romantic", "know_me", "light"),
        ("Would they rather be surprised with flowers or with a handwritten plan?", "handwritten plan", "romantic", "know_me", "light"),
        ("Make them pick: museum date or picnic date, then describe the first hour.", "museum date", "challenge", "your_turn", "light"),
        ("Would they rather win an argument or protect the connection?", "protect the connection", "romantic", "know_me", "medium"),
        ("Would they rather comfort first or solutions first when you are upset?", "comfort first", "romantic", "know_me", "medium"),
        ("Would they rather a quiet forever or a dramatic love story?", "quiet forever", "romantic", "know_me", "light"),
        ("Ask: one perfect week abroad or twelve perfect Sundays at home?", "twelve perfect Sundays", "challenge", "your_turn", "light"),
    ],
    "dares": [
        ("Do your best dramatic movie trailer voice about your relationship.", "movie trailer voice", "challenge", "your_turn", "light"),
        ("Stand up and give them a 20-second award speech.", "award speech", "challenge", "your_turn", "light"),
        ("Mimic how they look when they are concentrating.", "when they are concentrating", "challenge", "your_turn", "light"),
        ("Send a compliment to them in a fake news-anchor voice.", "news-anchor voice", "challenge", "your_turn", "light"),
        ("Recreate your first awkward hello for ten seconds.", "first awkward hello", "challenge", "your_turn", "light"),
        ("Let them style your hair for thirty seconds without judging.", "style your hair", "challenge", "your_turn", "light"),
        ("Speak only in compliments for one full minute.", "only in compliments", "challenge", "your_turn", "light"),
        ("Act out how you walk when you are late to meet them.", "when you are late", "challenge", "your_turn", "light"),
        ("Do a silent slow-motion celebration of something good they did.", "slow-motion celebration", "challenge", "your_turn", "light"),
        ("Draw their smile in the air and narrate why it works on you.", "draw their smile", "challenge", "your_turn", "light"),
        ("Whisper a secret compliment like it is classified information.", "classified information", "challenge", "your_turn", "light"),
        ("Pose like a magazine cover couple for five seconds.", "magazine cover couple", "challenge", "your_turn", "light"),
        ("Tell a two-sentence bedtime story starring both of you.", "bedtime story", "challenge", "your_turn", "light"),
        ("Do a runway walk of how confidence looks on them.", "runway walk", "challenge", "your_turn", "light"),
        ("Hum the song that reminds you of them until they guess it.", "song that reminds you", "challenge", "your_turn", "light"),
        ("Give them a fake fortune-cookie prophecy about your next date.", "fortune-cookie prophecy", "challenge", "your_turn", "light"),
        ("Speak in rhymes for three lines about why you like them.", "speak in rhymes", "challenge", "your_turn", "light"),
        ("Reenact how you look when they text something sweet.", "text something sweet", "challenge", "your_turn", "light"),
        ("Create a tiny handshake that only the two of you know.", "tiny handshake", "challenge", "your_turn", "light"),
        ("End with a dramatic bow and thank them for being your favorite person.", "dramatic bow", "challenge", "your_turn", "light"),
    ],
}

if not all(len(v) == 20 for v in new_by_pack.values()):
    raise SystemExit("Each pack must gain exactly 20 cards")

for pack in data["packs"]:
    pid = pack["id"]
    existing_ids = {c["id"] for c in pack["cards"]}
    # Skip if already extended in a previous run
    if f"{pid}-101" in existing_ids:
        print(f"{pid}: already has 101+, skipping append")
        continue
    start = len(pack["cards"]) + 1
    for i, (text, highlight, mood, round_type, intensity) in enumerate(new_by_pack[pid], start=start):
        card_id = f"{pid}-{i}"
        pack["cards"].append(
            {
                "id": card_id,
                "text": text,
                "highlight": highlight,
                "mood": mood,
                "roundType": round_type,
                "intensity": intensity,
            }
        )
    print(f"{pid}: now {len(pack['cards'])}")

data["version"] = int(data.get("version") or 0) + 1
path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(f"version {data['version']} wrote {path}")
