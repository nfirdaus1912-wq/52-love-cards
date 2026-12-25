import Foundation

enum AppConfig {
    struct PlanInfo: Identifiable {
        var id: String
        var label: String
        var price: String
        var note: String
        var period: String
        var badge: String?
        var oneTime: Bool
    }

    static func value(_ key: String) -> String {
        ((Bundle.main.object(forInfoDictionaryKey: key) as? String) ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }

    static func valueOr(_ key: String, _ fallback: String) -> String {
        let v = value(key)
        return v.isEmpty ? fallback : v
    }

    static var packsURL: String { value("PACKS_URL") }
    static var termsURL: String { valueOr("TERMS_URL", "https://dashing-llama-bed5cc.netlify.app/terms.html") }
    static var privacyURL: String { valueOr("PRIVACY_URL", "https://dashing-llama-bed5cc.netlify.app/privacy.html") }
    static var supportEmail: String { valueOr("SUPPORT_EMAIL", "support@52lovecards.app") }

    static var weeklyId: String { valueOr("IAP_PRODUCT_7DAY", "app.lovecards.fiftytwo.sub.weekly") }
    static var monthlyId: String { valueOr("IAP_PRODUCT_MONTHLY", "app.lovecards.fiftytwo.sub.monthly") }
    static var yearlyId: String { valueOr("IAP_PRODUCT_YEARLY", "app.lovecards.fiftytwo.sub.yearly") }
    static var lifetimeId: String { valueOr("IAP_PRODUCT_LIFETIME", "app.lovecards.fiftytwo.lifetime") }

    static var plans: [PlanInfo] {
        [
            PlanInfo(id: weeklyId, label: "Weekly", price: "₹69", note: "2 days for ₹10, then ₹69 / week", period: "/ week", badge: nil, oneTime: false),
            PlanInfo(id: monthlyId, label: "Monthly", price: "₹200", note: "₹200 / month", period: "/ month", badge: "Save 33%", oneTime: false),
            PlanInfo(id: yearlyId, label: "Yearly", price: "₹1,000", note: "₹1,000 / year", period: "/ year", badge: "Save 72%", oneTime: false),
            PlanInfo(id: lifetimeId, label: "Lifetime", price: "₹2,000", note: "One payment, forever", period: "One-time", badge: "Save 81%", oneTime: true),
        ]
    }

    static var productIds: [String] { plans.map(\.id).filter { !$0.isEmpty } }

    static let freePreviewCards = 5
    static let openPacks: Set<String> = ["couple", "soulmates", "our_cards"]
}
