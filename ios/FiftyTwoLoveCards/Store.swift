import Foundation
import StoreKit

enum PurchaseNotice: Equatable {
    case idle
    case working
    case success(title: String, message: String)
    case failed(title: String, message: String)
}

@MainActor
final class Store: ObservableObject {
    struct Item: Identifiable {
        var id: String
        var label: String
        var price: String
        var note: String
        var period: String
        var badge: String?
        var oneTime: Bool
        var product: Product?
    }

    @Published var items: [Item] = AppConfig.plans.map {
        Item(id: $0.id, label: $0.label, price: $0.price, note: $0.note, period: $0.period, badge: $0.badge, oneTime: $0.oneTime, product: nil)
    }
    @Published var subscribed = LocalStore.subscribed
    @Published var notice: PurchaseNotice = .idle

    private var listenTask: Task<Void, Never>?

    func start() async {
        subscribed = LocalStore.subscribed
        if listenTask == nil {
            listenTask = Task { await listen() }
        }
        await loadProducts()
        await refresh()
    }

    func loadProducts() async {
        let ids = Set(AppConfig.productIds)
        guard !ids.isEmpty else {
            items = AppConfig.plans.map {
                Item(id: $0.id, label: $0.label, price: $0.price, note: $0.note, period: $0.period, badge: $0.badge, oneTime: $0.oneTime, product: nil)
            }
            return
        }
        do {
            let products = try await Product.products(for: ids)
            items = AppConfig.plans.map { plan in
                let p = products.first { $0.id == plan.id }
                return Item(
                    id: plan.id,
                    label: plan.label,
                    price: p?.displayPrice ?? plan.price,
                    note: plan.note,
                    period: plan.period,
                    badge: plan.badge,
                    oneTime: plan.oneTime,
                    product: p
                )
            }
        } catch {
            AppAnalytics.failure("store_products", error)
            items = AppConfig.plans.map {
                Item(id: $0.id, label: $0.label, price: $0.price, note: $0.note, period: $0.period, badge: $0.badge, oneTime: $0.oneTime, product: nil)
            }
        }
    }

    func clearNotice() {
        if case .working = notice { return }
        notice = .idle
    }

    func dismissNotice() {
        if case .working = notice { return }
        notice = .idle
    }

    func buy(_ item: Item) async {
        if case .working = notice { return }
        notice = .working
        AppAnalytics.event("purchase_start", ["product": item.id, "plan": item.label, "ads_only": "false"])

        var targetProduct = item.product
        if targetProduct == nil {
            await loadProducts()
            targetProduct = items.first { $0.id == item.id }?.product
        }
        guard let product = targetProduct else {
            AppAnalytics.event("purchase_fail", ["kind": "buy", "product": item.id, "reason": "Plan not available"])
            AppAnalytics.record("purchase_fail", "Plan not available")
            notice = .failed(title: "Plan not available", message: "This plan isn't live in the App Store yet.")
            return
        }

        do {
            let result = try await product.purchase()
            switch result {
            case .success(let verification):
                if case .verified(let transaction) = verification {
                    await transaction.finish()
                    await refresh()
                    AppAnalytics.event("purchase_success", ["product": item.id, "title": "Purchase successful"])
                    notice = .success(title: "Purchase successful", message: "Premium is unlocked. Every pack and feature is ready.")
                } else {
                    AppAnalytics.event("purchase_fail", ["kind": "buy", "product": item.id, "reason": "Unverified transaction"])
                    AppAnalytics.record("purchase_fail", "Unverified transaction")
                    notice = .failed(title: "Purchase not verified", message: "The App Store couldn't verify this purchase.")
                }
            case .userCancelled:
                AppAnalytics.event("purchase_fail", ["kind": "buy", "product": item.id, "reason": "Purchase cancelled"])
                notice = .failed(title: "Purchase cancelled", message: "No charge was made.")
            case .pending:
                AppAnalytics.event("purchase_fail", ["kind": "buy", "product": item.id, "reason": "Payment pending"])
                AppAnalytics.record("purchase_fail", "Payment pending")
                notice = .failed(title: "Payment pending", message: "The App Store hasn't confirmed the payment yet. It unlocks automatically when approved.")
            @unknown default:
                AppAnalytics.record("purchase_fail", "Unknown purchase result")
                notice = .failed(title: "Purchase didn't finish", message: "If you were charged, tap Restore purchases.")
            }
        } catch {
            AppAnalytics.failure("purchase", error)
            AppAnalytics.event("purchase_fail", ["kind": "buy", "product": item.id, "reason": error.localizedDescription])
            notice = .failed(title: "Couldn't complete purchase", message: error.localizedDescription)
        }
    }

    func restore(source: String = "settings") async {
        if case .working = notice { return }
        notice = .working
        AppAnalytics.event("purchase_restore", ["screen": source])
        do {
            try await AppStore.sync()
            await refresh()
            if subscribed {
                AppAnalytics.event("purchase_restored", ["product": "", "title": "Purchases restored"])
                notice = .success(title: "Purchases restored", message: "Premium is unlocked on this Apple account.")
            } else {
                AppAnalytics.event("purchase_fail", ["kind": "restore", "product": "", "reason": "Nothing to restore"])
                AppAnalytics.record("purchase_restore", "Nothing to restore")
                notice = .failed(title: "Nothing to restore", message: "No active purchase was found for this Apple account.")
            }
        } catch {
            AppAnalytics.failure("purchase_restore", error)
            AppAnalytics.event("purchase_fail", ["kind": "restore", "product": "", "reason": error.localizedDescription])
            notice = .failed(title: "Couldn't reach App Store", message: error.localizedDescription)
        }
    }

    func refresh() async {
        var active = false
        let validIds = Set(AppConfig.productIds)
        for await result in Transaction.currentEntitlements {
            if case .verified(let tx) = result, tx.revocationDate == nil {
                if validIds.isEmpty || validIds.contains(tx.productID) {
                    active = true
                }
            }
        }
        LocalStore.subscribed = active
        subscribed = active
    }

    private func listen() async {
        for await result in Transaction.updates {
            if case .verified(let tx) = result {
                await tx.finish()
            }
            await refresh()
        }
    }
}
