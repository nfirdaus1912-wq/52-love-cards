import SwiftUI

enum PackIcons {
    static func accent(_ id: String?) -> Color {
        let hex: UInt32
        switch id {
        case "soulmates": hex = 0xD7655B
        case "deep": hex = 0x2F3A8F
        case "long_distance": hex = 0xE0528A
        case "spicy": hex = 0xF2542D
        case "wyr": hex = 0xB8804F
        case "dares": hex = 0xD61F7A
        default: hex = 0xE8336B
        }
        return Color(red: Double((hex >> 16) & 0xFF) / 255, green: Double((hex >> 8) & 0xFF) / 255, blue: Double(hex & 0xFF) / 255)
    }

    static func mascot(_ id: String?) -> String {
        switch id {
        case "soulmates": return "mascot-soulmates"
        case "deep": return "mascot-deep"
        case "long_distance": return "mascot-long-distance"
        case "spicy": return "mascot-spicy"
        case "wyr": return "mascot-wyr"
        case "dares": return "mascot-dares"
        case "our_cards": return "mascot-our-cards"
        default: return "mascot-couple"
        }
    }

    static func emoji(_ id: String?) -> String {
        switch id {
        case "soulmates": return "♾️"
        case "deep": return "🌙"
        case "long_distance": return "✈️"
        case "spicy": return "🔥"
        case "wyr": return "❓"
        case "dares": return "🎯"
        case "our_cards": return "✏️"
        default: return "❤️"
        }
    }
}
