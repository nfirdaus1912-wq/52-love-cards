import Foundation
import SwiftUI

private let maxPlayerNameLength = 24

private func clampPlayerName(_ value: String) -> String {
    String(value.replacingOccurrences(of: "\n", with: " ").prefix(maxPlayerNameLength))
}

@MainActor
final class AppModel: ObservableObject {
    @Published var screen: Screen = .splash
    @Published var onboardPage = 0
    @Published var catalog = RemoteCatalog(version: 1, packs: [])
    @Published var cards: [Card] = []
    @Published var custom: [CustomCard] = []
    @Published var tab: Mode = .mix
    @Published var cardCount = 8
    @Published var nameA = clampPlayerName(LocalStore.nameA)
    @Published var nameB = clampPlayerName(LocalStore.nameB)
    @Published var selectedPackId: String?
    @Published var packIndex = 0
    @Published var packOrder: [String] = []
    @Published var deck: [PlayCard] = []
    @Published var index = 0
    @Published var scoreA = 0
    @Published var scoreB = 0
    @Published var skips = 0
    @Published var playAnswer = ""
    @Published var pickedOption: Int? = nil
    @Published var showPlayGuide = false
    @Published var createText = ""
    @Published var createMood = "romantic"
    @Published var createRound = "know_me"
    @Published var catalogLive = false
    @Published var loading = false
    @Published var error: String?
    @Published var favorites: Set<String> = LocalStore.favorites
    @Published var usedIds: Set<String> = LocalStore.used
    @Published var shouldPromptReview = false
    @Published var paywallHard = false
    @Published var paywallFrom: Screen = .home
    @Published var legalReturnTo: Screen = .settings

    let ourPack = RemotePack(id: "our_cards", name: "Our cards", blurb: "Cards you wrote together.", cards: [])

    func bootstrap(subscribed: Bool) async {
        let started = Date()
        custom = LocalStore.custom
        favorites = LocalStore.favorites
        catalog = PackRepository.cached()
        cards = PackRepository.flatten(catalog, custom: custom)
        loading = true
        applyRemote(await PackRepository.fetchRemote())
        let wait = 1.2 - Date().timeIntervalSince(started)
        if wait > 0 { try? await Task.sleep(nanoseconds: UInt64(wait * 1_000_000_000)) }
        let isSubscribed = subscribed || LocalStore.subscribed
        if !LocalStore.seenOnboarding {
            screen = .onboarding
        } else if !isSubscribed && !LocalStore.seenPaywall {
            paywallHard = false
            paywallFrom = .home
            AppAnalytics.event("paywall_view", ["source": "launch", "gate": "soft"])
            screen = .paywall
        } else {
            screen = .home
        }
    }

    func refreshCatalog(fromError: Bool = false) async {
        if fromError {
            AppAnalytics.event("error_click", ["button": "try_again", "where": "catalog"])
        }
        loading = true
        applyRemote(await PackRepository.fetchRemote())
    }

    private func applyRemote(_ remote: RemoteCatalog?) {
        if let remote { catalog = remote }
        cards = PackRepository.flatten(catalog, custom: custom)
        catalogLive = remote != nil
        loading = false
    }

    func goHome() {
        screen = .home
        error = nil
        playAnswer = ""
        pickedOption = nil
    }

    func openLegal(_ s: Screen) {
        legalReturnTo = screen
        screen = s
        error = nil
    }

    func backFromSettings() {
        if screen == .privacy || screen == .terms {
            go(legalReturnTo)
        } else if screen == .howTo {
            go(.settings)
        } else {
            goHome()
        }
    }

    func clearPersonalData() {
        LocalStore.nameA = ""
        LocalStore.nameB = ""
        LocalStore.custom = []
        LocalStore.clearUsed()
        nameA = ""
        nameB = ""
        custom = []
        usedIds = []
        cards = PackRepository.flatten(catalog, custom: [])
        goHome()
    }

    func resetSeenCards() {
        LocalStore.clearUsed()
        usedIds = []
    }

    func consumeReviewPrompt() {
        shouldPromptReview = false
    }

    func displayPacks() -> [RemotePack] {
        custom.isEmpty ? catalog.packs : catalog.packs + [ourPack]
    }

    func cardsInPack(_ id: String?) -> [Card] {
        guard let id else { return cards }
        if id == "our_cards" { return cards.filter { $0.packId == "our_cards" || $0.source == "custom" } }
        if id == "favourites" { return cards.filter { favorites.contains($0.id) } }
        return cards.filter { $0.packId == id }
    }

    func orderedPackCards() -> [Card] {
        let base = cardsInPack(selectedPackId)
        if packOrder.isEmpty { return base }
        let byId = Dictionary(uniqueKeysWithValues: base.map { ($0.id, $0) })
        let ordered = packOrder.compactMap { byId[$0] }
        let orderSet = Set(packOrder)
        let extra = base.filter { !orderSet.contains($0.id) }
        return ordered + extra
    }

    func packName(_ id: String?) -> String {
        switch id {
        case nil: return "Mix"
        case "our_cards": return "Our cards"
        case "favourites": return "Favourites"
        default: return catalog.packs.first { $0.id == id }?.name ?? "Pack"
        }
    }

    func setTab(_ mode: Mode) { tab = mode }
    func go(_ s: Screen) { screen = s; error = nil }

    func backFromPack() {
        if packIndex > 0 { prevPackCard() } else { goHome() }
    }

    func nextOnboard() { onboardPage += 1 }

    func prevOnboard() { onboardPage = max(onboardPage - 1, 0) }

    func skipOnboard(subscribed: Bool) { finishOnboard(pack: nil, subscribed: subscribed) }

    func finishOnboard(pack packId: String?, keepNames: Bool = true, subscribed: Bool) {
        let a = keepNames ? clampPlayerName(nameA.trimmingCharacters(in: .whitespaces)) : ""
        let b = keepNames ? clampPlayerName(nameB.trimmingCharacters(in: .whitespaces)) : ""
        if !a.isEmpty || !b.isEmpty {
            LocalStore.nameA = a
            LocalStore.nameB = b
        }
        nameA = a
        nameB = b
        if let packId { selectedPackId = packId }
        LocalStore.seenOnboarding = true
        onboardPage = 0
        if subscribed {
            screen = .home
        } else {
            paywallHard = false
            paywallFrom = .home
            AppAnalytics.event("paywall_view", ["source": "onboarding", "gate": "soft"])
            screen = .paywall
        }
    }

    func openPaywall(hard: Bool, source: String) {
        let gate = hard ? "hard" : "soft"
        AppAnalytics.event("premium_click", ["source": source, "gate": gate])
        AppAnalytics.event("paywall_view", ["source": source, "gate": gate])
        paywallHard = hard
        if screen != .paywall { paywallFrom = screen }
        error = nil
        screen = .paywall
    }

    func closePaywall() {
        AppAnalytics.event("paywall_dismiss", ["source": paywallFrom.label, "gate": paywallHard ? "hard" : "soft"])
        LocalStore.seenPaywall = true
        error = nil
        screen = paywallFrom == .paywall ? .home : paywallFrom
    }

    func leavePaywallIfUnlocked(subscribed: Bool) {
        if screen == .paywall && subscribed {
            LocalStore.seenPaywall = true
            screen = paywallFrom == .paywall ? .home : paywallFrom
            error = nil
        }
    }

    func openPlayGuide() { showPlayGuide = true }

    func closePlayGuide() {
        showPlayGuide = false
        LocalStore.seenPlayGuide = true
    }

    func startGame() { screen = .setup; error = nil }

    func isPackOpen(_ id: String?, subscribed: Bool) -> Bool {
        if subscribed { return true }
        guard let id else { return true }
        if id == "favourites" { return false }
        return AppConfig.openPacks.contains(id)
    }

    func openPack(_ id: String, subscribed: Bool) {
        if id == "favourites" && !subscribed {
            openPaywall(hard: true, source: "favourites")
            return
        }
        selectedPackId = id
        packIndex = 0
        packOrder = cardsInPack(id).map(\.id).shuffled()
        pickedOption = nil
        error = nil
        screen = .packDetail
    }

    func nextPackCard(subscribed: Bool) {
        let n = orderedPackCards().count
        guard n > 0, packIndex < n - 1 else { return }
        let next = packIndex + 1
        let open = isPackOpen(selectedPackId, subscribed: subscribed)
        if !subscribed && !open && next >= AppConfig.freePreviewCards {
            openPaywall(hard: true, source: "card_limit")
            return
        }
        packIndex = next
        pickedOption = nil
    }

    func prevPackCard() {
        packIndex = max(packIndex - 1, 0)
        pickedOption = nil
    }

    func onHeart(_ cardId: String, subscribed: Bool) {
        guard subscribed else {
            openPaywall(hard: true, source: "favourite")
            return
        }
        var next = favorites
        if next.contains(cardId) {
            next.remove(cardId)
        } else {
            next.insert(cardId)
        }
        favorites = next
        LocalStore.favorites = next
    }

    func pickOption(_ i: Int) {
        pickedOption = i
    }

    func setPlayAnswer(_ raw: String) {
        let digits = String(raw.filter(\.isNumber).prefix(2))
        if digits.isEmpty { playAnswer = ""; return }
        if let n = Int(digits), (1...10).contains(n) { playAnswer = String(n); return }
        if digits == "1" { playAnswer = "1" }
    }

    var currentMark: Int? {
        guard let n = Int(playAnswer), (1...10).contains(n) else { return nil }
        return n
    }

    func submitMark() {
        let card = deck.indices.contains(index) ? deck[index].card : nil
        let mark: Int
        if let opts = card?.options, !opts.isEmpty {
            guard pickedOption != nil else { return }
            mark = 5
        } else {
            guard let m = currentMark else { return }
            mark = m
        }
        settle(mark)
    }

    func skipCard() { settle(0) }

    func beginSession(subscribed: Bool) {
        if selectedPackId == "favourites" && !subscribed {
            openPaywall(hard: true, source: "play_favourites")
            return
        }
        if let pack = selectedPackId, !isPackOpen(pack, subscribed: subscribed) {
            openPaywall(hard: true, source: "play_pack")
            return
        }
        let cleanA = clampPlayerName(nameA)
        let cleanB = clampPlayerName(nameB)
        LocalStore.nameA = cleanA.isEmpty ? "You" : cleanA
        LocalStore.nameB = cleanB.isEmpty ? "Them" : cleanB
        nameA = LocalStore.nameA
        nameB = LocalStore.nameB
        let pool: [Card]
        if selectedPackId == "favourites" {
            pool = cards.filter { favorites.contains($0.id) }
        } else if subscribed || selectedPackId != nil {
            pool = cards
        } else {
            pool = cards.filter { isPackOpen($0.packId, subscribed: false) }
        }
        let deckScope = selectedPackId == "favourites" ? nil : selectedPackId
        deck = DeckBuilder.session(all: pool, packId: deckScope, mode: tab, count: cardCount, used: LocalStore.used)
        if deck.isEmpty {
            showError("empty_deck", "No cards to play yet.")
            screen = .setup
            return
        }
        index = 0
        scoreA = 0
        scoreB = 0
        skips = 0
        playAnswer = ""
        pickedOption = nil
        showPlayGuide = !LocalStore.seenPlayGuide
        screen = .play
    }

    private func settle(_ mark: Int) {
        guard deck.indices.contains(index) else { return }
        let current = deck[index]
        LocalStore.addUsed(current.card.id)
        usedIds.insert(current.card.id)
        if (1...10).contains(mark) {
            if current.holderIsA { scoreA += mark } else { scoreB += mark }
        } else {
            skips += 1
        }
        playAnswer = ""
        pickedOption = nil
        let next = index + 1
        if next >= deck.count {
            let games = LocalStore.completedGames + 1
            LocalStore.completedGames = games
            let now = Date().timeIntervalSince1970
            let lastPrompt = LocalStore.lastReviewPromptAt
            let thirtyDays: TimeInterval = 30 * 24 * 60 * 60
            if games >= 2 && skips < deck.count && (lastPrompt == 0 || now - lastPrompt >= thirtyDays) {
                LocalStore.lastReviewPromptAt = now
                shouldPromptReview = true
            }
            screen = .recap
        } else {
            index = next
        }
    }

    func backCard() {
        if index > 0 { index -= 1; playAnswer = ""; pickedOption = nil }
    }

    func saveCustom() {
        let text = createText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        if cards.contains(where: { $0.text.caseInsensitiveCompare(text) == .orderedSame }) {
            showError("custom_card", "That question already exists")
            return
        }
        let card = CustomCard(id: "custom-\(UUID().uuidString)", packId: "our_cards", text: text, mood: createMood, roundType: createRound, intensity: "light")
        LocalStore.custom = LocalStore.custom + [card]
        custom = LocalStore.custom
        cards = PackRepository.flatten(catalog, custom: custom)
        createText = ""
        error = nil
        selectedPackId = "our_cards"
        packIndex = 0
        packOrder = cardsInPack("our_cards").map(\.id)
        screen = .packDetail
    }

    private func showError(_ whereName: String, _ message: String) {
        AppAnalytics.event("error_shown", [
            "where": whereName,
            "message": message,
            "screen": screen.label,
        ])
        AppAnalytics.record(whereName, message)
        error = message
    }
}
