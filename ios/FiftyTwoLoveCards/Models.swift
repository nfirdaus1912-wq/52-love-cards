import Foundation

struct RemoteCatalog: Codable {
    var version: Int
    var packs: [RemotePack]
}

struct RemotePack: Codable, Identifiable {
    var id: String
    var name: String
    var blurb: String?
    var cards: [RemoteCard]
}

struct RemoteCard: Codable, Identifiable {
    var id: String
    var text: String
    var mood: String
    var roundType: String
    var intensity: String
    var highlight: String?
    var options: [String]?
}

struct Card: Identifiable {
    var id: String
    var packId: String
    var packName: String
    var text: String
    var mood: String
    var roundType: String
    var intensity: String
    var source: String
    var highlight: String? = nil
    var options: [String]? = nil
}

enum Mode: String, CaseIterable, Identifiable {
    case romantic = "Romantic"
    case challenge = "Challenge"
    case mix = "Mix"
    var id: String { rawValue }
}

struct PlayCard: Identifiable {
    var id: String { card.id }
    var card: Card
    var holderIsA: Bool
}

struct CustomCard: Codable, Identifiable {
    var id: String
    var packId: String
    var text: String
    var mood: String
    var roundType: String
    var intensity: String
}

enum Screen {
    case splash, onboarding, home, settings, privacy, terms, howTo, packDetail, create, setup, play, recap, paywall

    var label: String {
        switch self {
        case .splash: return "splash"
        case .onboarding: return "onboarding"
        case .home: return "home"
        case .settings: return "settings"
        case .privacy: return "privacy"
        case .terms: return "terms"
        case .howTo: return "how_to"
        case .packDetail: return "pack"
        case .create: return "create"
        case .setup: return "setup"
        case .play: return "play"
        case .recap: return "recap"
        case .paywall: return "paywall"
        }
    }
}
