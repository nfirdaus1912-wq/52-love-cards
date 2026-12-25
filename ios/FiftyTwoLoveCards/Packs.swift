import Foundation

enum PackRepository {
    static func cached() -> RemoteCatalog {
        loadCache() ?? StarterCatalog.catalog
    }

    static func fetchRemote() async -> RemoteCatalog? {
        let raw = AppConfig.packsURL.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !raw.isEmpty else { return nil }
        let sep = raw.contains("?") ? "&" : "?"
        guard let url = URL(string: "\(raw)\(sep)t=\(Int(Date().timeIntervalSince1970 * 1000))") else { return nil }
        var request = URLRequest(url: url, cachePolicy: .reloadIgnoringLocalCacheData, timeoutInterval: 12)
        request.setValue("no-cache", forHTTPHeaderField: "Cache-Control")
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            if let http = response as? HTTPURLResponse, !(200..<300).contains(http.statusCode) {
                AppAnalytics.record("catalog_fetch", "HTTP \(http.statusCode)")
                return nil
            }
            let catalog = try JSONDecoder().decode(RemoteCatalog.self, from: data)
            guard !catalog.packs.isEmpty else { return nil }
            saveCache(catalog)
            return catalog
        } catch {
            AppAnalytics.failure("catalog_fetch", error)
            return nil
        }
    }

    private static var cacheURL: URL {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0].appendingPathComponent("packs-cache.json")
    }

    private static func saveCache(_ catalog: RemoteCatalog) {
        if let data = try? JSONEncoder().encode(catalog) {
            try? data.write(to: cacheURL)
        }
    }

    private static func loadCache() -> RemoteCatalog? {
        guard let data = try? Data(contentsOf: cacheURL) else { return nil }
        do {
            return try JSONDecoder().decode(RemoteCatalog.self, from: data)
        } catch {
            AppAnalytics.failure("catalog_parse", error)
            return nil
        }
    }

    static func flatten(_ catalog: RemoteCatalog, custom: [CustomCard]) -> [Card] {
        let remote = catalog.packs.flatMap { pack in
            pack.cards.map {
                Card(id: $0.id, packId: pack.id, packName: pack.name, text: $0.text, mood: $0.mood, roundType: $0.roundType, intensity: $0.intensity, source: "remote", highlight: $0.highlight, options: $0.options)
            }
        }
        let ours = custom.map { c in
            Card(id: c.id, packId: "our_cards", packName: "Our cards", text: c.text, mood: c.mood, roundType: c.roundType, intensity: c.intensity, source: "custom")
        }
        return remote + ours
    }
}

enum DeckBuilder {
    static func session(all: [Card], packId: String?, mode: Mode, count: Int, used: Set<String>) -> [PlayCard] {
        let n = min(max(count, 2), 20)
        let scoped = all.filter { packId == nil || $0.packId == packId }
        let pool: [Card]
        switch mode {
        case .romantic: pool = scoped.filter { $0.mood == "romantic" }
        case .challenge: pool = scoped.filter { $0.mood == "challenge" }
        case .mix: pool = scoped
        }
        let sourcePool = (pool.isEmpty ? scoped : pool).isEmpty ? all : (pool.isEmpty ? scoped : pool)
        if sourcePool.isEmpty { return [] }
        let fresh = sourcePool.filter { !used.contains($0.id) }.shuffled()
        let seen = sourcePool.filter { used.contains($0.id) }.shuffled()
        let ordered = fresh + seen
        var cards: [Card] = []
        while cards.count < n {
            cards.append(contentsOf: ordered)
        }
        cards = Array(cards.prefix(n))
        return cards.enumerated().map { PlayCard(card: $1, holderIsA: $0 % 2 == 0) }
    }
}
