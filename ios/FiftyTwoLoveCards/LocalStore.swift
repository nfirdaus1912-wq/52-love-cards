import Foundation

enum LocalStore {
    private static let defaults = UserDefaults.standard

    static var nameA: String {
        get { defaults.string(forKey: "name_a") ?? "" }
        set { defaults.set(newValue, forKey: "name_a") }
    }
    static var nameB: String {
        get { defaults.string(forKey: "name_b") ?? "" }
        set { defaults.set(newValue, forKey: "name_b") }
    }
    static var used: Set<String> {
        get { Set(defaults.stringArray(forKey: "used_ids") ?? []) }
        set { defaults.set(Array(newValue), forKey: "used_ids") }
    }
    static func addUsed(_ id: String) {
        var s = used
        s.insert(id)
        used = s
    }
    static func clearUsed() {
        used = []
    }
    static var completedGames: Int {
        get { defaults.integer(forKey: "completed_games") }
        set { defaults.set(newValue, forKey: "completed_games") }
    }
    static var lastReviewPromptAt: TimeInterval {
        get { defaults.double(forKey: "last_review_prompt_at") }
        set { defaults.set(newValue, forKey: "last_review_prompt_at") }
    }
    static var subscribed: Bool {
        get { defaults.bool(forKey: "subscribed") }
        set { defaults.set(newValue, forKey: "subscribed") }
    }
    static var seenOnboarding: Bool {
        get { defaults.bool(forKey: "seen_onboard") }
        set { defaults.set(newValue, forKey: "seen_onboard") }
    }
    static var seenPlayGuide: Bool {
        get { defaults.bool(forKey: "seen_play_guide") }
        set { defaults.set(newValue, forKey: "seen_play_guide") }
    }
    static var seenPaywall: Bool {
        get { defaults.bool(forKey: "seen_paywall") }
        set { defaults.set(newValue, forKey: "seen_paywall") }
    }
    static var favorites: Set<String> {
        get { Set(defaults.stringArray(forKey: "favorite_ids") ?? []) }
        set { defaults.set(Array(newValue), forKey: "favorite_ids") }
    }

    static var custom: [CustomCard] {
        get {
            guard let data = defaults.data(forKey: "custom_json") else { return [] }
            do {
                return try JSONDecoder().decode([CustomCard].self, from: data)
            } catch {
                AppAnalytics.failure("custom_cards", error)
                return []
            }
        }
        set {
            defaults.set(try? JSONEncoder().encode(newValue), forKey: "custom_json")
        }
    }
}
