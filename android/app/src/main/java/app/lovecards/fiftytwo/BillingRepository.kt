package app.lovecards.fiftytwo

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

sealed class PurchaseNotice {
    data object Idle : PurchaseNotice()
    data object Working : PurchaseNotice()
    data class Success(val title: String, val message: String) : PurchaseNotice()
    data class Failed(val title: String, val message: String) : PurchaseNotice()
}

data class StoreProduct(
    val id: String,
    val label: String,
    val price: String,
    val note: String,
    val badge: String?,
    val oneTime: Boolean,
    val adsOnly: Boolean,
    val details: ProductDetails?,
)

class BillingRepository(
    context: Context,
    private val local: LocalStore,
) : PurchasesUpdatedListener {

    private val _products = MutableStateFlow(fallback())
    val products: StateFlow<List<StoreProduct>> = _products
    private val _premium = MutableStateFlow(false)
    val premium: StateFlow<Boolean> = _premium
    private val _adsRemoved = MutableStateFlow(false)
    val adsRemoved: StateFlow<Boolean> = _adsRemoved
    private val _notice = MutableStateFlow<PurchaseNotice>(PurchaseNotice.Idle)
    val notice: StateFlow<PurchaseNotice> = _notice

    private val detailsById = ConcurrentHashMap<String, ProductDetails>()
    @Volatile private var subPurchases: List<Purchase> = emptyList()
    @Volatile private var inappPurchases: List<Purchase> = emptyList()
    @Volatile private var subsReady = false
    @Volatile private var inappReady = false
    @Volatile private var subsQueryOk = false
    @Volatile private var inappQueryOk = false
    private var pending: Pending? = null
    private var watch: Job? = null

    private enum class Pending { Buy, Restore }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .build()

    suspend fun start() {
        _premium.value = local.isPremium()
        _adsRemoved.value = local.adsRemoved() || _premium.value
        connect()
        queryProducts()
        refreshPurchases()
    }

    private suspend fun connect() {
        if (client.isReady) return
        withTimeoutOrNull(8_000) {
            suspendCancellableCoroutine { cont ->
                var resumed = false
                client.startConnection(object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (!resumed && cont.isActive) {
                            resumed = true
                            cont.resume(Unit)
                        }
                    }
                    override fun onBillingServiceDisconnected() {}
                })
            }
        }
    }

    private fun queryProducts() {
        query(BillingClient.ProductType.SUBS, AppConfig.plans.filter { !it.oneTime }.map { it.id })
        query(BillingClient.ProductType.INAPP, AppConfig.plans.filter { it.oneTime }.map { it.id })
    }

    fun ensureProductsLoaded() {
        if (detailsById.size >= AppConfig.plans.size && client.isReady) return
        scope.launch {
            connect()
            if (client.isReady) {
                queryProducts()
                refreshPurchases()
            }
        }
    }

    private fun query(type: String, ids: List<String>) {
        val productList = ids.filter { it.isNotBlank() }.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(type)
                .build()
        }
        if (productList.isEmpty() || !client.isReady) return
        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(productList).build()
        ) { _, result ->
            result.productDetailsList.orEmpty().forEach { detailsById[it.productId] = it }
            publishProducts()
        }
    }

    private fun publishProducts() {
        _products.value = AppConfig.plans.map { plan ->
            val details = detailsById[plan.id]
            val live = details?.let { priceOf(it) }
            StoreProduct(
                id = plan.id,
                label = plan.label,
                price = live ?: plan.price,
                note = plan.note,
                badge = plan.badge,
                oneTime = plan.oneTime,
                adsOnly = plan.adsOnly,
                details = details,
            )
        }
    }

    private fun preferredOffer(details: ProductDetails): ProductDetails.SubscriptionOfferDetails? {
        val offers = details.subscriptionOfferDetails.orEmpty()
        return offers.firstOrNull { (it.pricingPhases.pricingPhaseList.size) > 1 } ?: offers.firstOrNull()
    }

    private fun priceOf(details: ProductDetails): String? {
        val sub = preferredOffer(details)
            ?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice
        if (sub != null) return sub
        return details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice
    }

    private fun fallback() = AppConfig.plans.map {
        StoreProduct(it.id, it.label, it.price, it.note, it.badge, it.oneTime, it.adsOnly, null)
    }

    fun clearNotice() {
        watch?.cancel()
        if (_notice.value !is PurchaseNotice.Working) _notice.value = PurchaseNotice.Idle
    }

    fun launch(activity: Activity, product: StoreProduct): Boolean {
        val details = product.details ?: detailsById[product.id]
        if (details == null) {
            ensureProductsLoaded()
            finish(PurchaseNotice.Failed("Plan not available", "This plan isn't live in the Play Store yet. Check your connection and try again."))
            return false
        }
        if (!client.isReady) {
            ensureProductsLoaded()
            finish(PurchaseNotice.Failed("Couldn't reach Google Play", "Check your connection and try again."))
            return false
        }
        val params = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details)
        if (!product.oneTime) {
            val offer = preferredOffer(details)
            if (offer == null) {
                finish(PurchaseNotice.Failed("Plan not available", "This plan isn't live in the Play Store yet."))
                return false
            }
            params.setOfferToken(offer.offerToken)
        }
        val flow = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(params.build()))
            .build()
        begin(Pending.Buy)
        val code = client.launchBillingFlow(activity, flow).responseCode
        if (code != BillingClient.BillingResponseCode.OK) {
            finish(failedFor(code))
            return false
        }
        return true
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val bought = purchases.orEmpty()
                acknowledge(bought)
                val pendingPayment = bought.any { it.purchaseState == Purchase.PurchaseState.PENDING } &&
                    bought.none { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                if (pendingPayment) {
                    finish(
                        PurchaseNotice.Failed(
                            "Payment pending",
                            "Google Play has not confirmed the payment yet. It unlocks when the payment finishes. If it stays locked, restart the app and tap Restore purchases.",
                        ),
                    )
                } else {
                    refreshPurchases()
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> finish(
                PurchaseNotice.Failed("Purchase cancelled", "No charge was made."),
            )
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> refreshPurchases()
            else -> finish(failedFor(result.responseCode))
        }
    }

    private fun acknowledge(purchases: List<Purchase>) {
        purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { p ->
                client.acknowledgePurchase(
                    AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()
                ) { }
            }
    }

    fun refreshPurchases() {
        if (!client.isReady) {
            if (pending != null) {
                scope.launch {
                    connect()
                    if (client.isReady) {
                        queryProducts()
                        refreshPurchases()
                    } else {
                        finish(
                            PurchaseNotice.Failed(
                                "Google Play isn't ready",
                                "Check your connection and try again.",
                            ),
                        )
                    }
                }
            }
            return
        }
        subsReady = false
        inappReady = false
        subsQueryOk = false
        inappQueryOk = false
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        ) { result, list ->
            subsQueryOk = result.responseCode == BillingClient.BillingResponseCode.OK
            if (subsQueryOk) subPurchases = list
            subsReady = true
            if (subsQueryOk) acknowledge(list)
            publishEntitlements()
        }
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        ) { result, list ->
            inappQueryOk = result.responseCode == BillingClient.BillingResponseCode.OK
            if (inappQueryOk) inappPurchases = list
            inappReady = true
            if (inappQueryOk) acknowledge(list)
            publishEntitlements()
        }
    }

    private fun publishEntitlements() {
        if (!subsReady || !inappReady) return
        if (!subsQueryOk || !inappQueryOk) {
            if (pending != null) {
                finish(PurchaseNotice.Failed("Couldn't reach Google Play", "Check your connection and try again."))
            }
            return
        }
        val owned = (subPurchases + inappPurchases)
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            .flatMap { it.products }
            .toSet()
        val premium = AppConfig.plans.any { !it.adsOnly && it.id in owned }
        val ads = premium || AppConfig.plans.any { it.adsOnly && it.id in owned }
        _premium.value = premium
        _adsRemoved.value = ads
        scope.launch {
            local.setPremium(premium)
            local.setAdsRemoved(ads)
        }
        val waiting = pending ?: return
        pending = null
        watch?.cancel()
        _notice.value = if (premium || ads) {
            val restored = waiting == Pending.Restore
            PurchaseNotice.Success(
                title = if (restored) "Purchases restored" else "Purchase successful",
                message = when {
                    premium && restored -> "Premium is unlocked on this account."
                    premium -> "Premium is unlocked. Ads and locks are gone."
                    restored -> "Ads are removed on this account. Card locks stay until you get Premium."
                    else -> "Ads are removed. Card locks stay until you get Premium."
                },
            )
        } else {
            PurchaseNotice.Failed(
                title = if (waiting == Pending.Restore) "Nothing to restore" else "Purchase not confirmed",
                message = "No purchase was found for this Google account. If you were charged, restart the app and tap Restore purchases.",
            )
        }
    }

    fun restore() {
        begin(Pending.Restore)
        refreshPurchases()
    }

    fun close() {
        watch?.cancel()
        if (client.isReady) client.endConnection()
    }

    private fun begin(kind: Pending) {
        pending = kind
        _notice.value = PurchaseNotice.Working
        watch?.cancel()
        watch = scope.launch {
            delay(25_000)
            if (_notice.value is PurchaseNotice.Working) {
                pending = null
                _notice.value = PurchaseNotice.Failed(
                    "Still waiting",
                    "Google Play didn't confirm the purchase. If you were charged, restart the app and tap Restore purchases.",
                )
            }
        }
    }

    private fun finish(notice: PurchaseNotice) {
        watch?.cancel()
        pending = null
        _notice.value = notice
    }

    private fun failedFor(code: Int) = when (code) {
        BillingClient.BillingResponseCode.ITEM_UNAVAILABLE,
        BillingClient.BillingResponseCode.DEVELOPER_ERROR,
        -> PurchaseNotice.Failed("Plan not available", "This plan isn't live in the Play Store yet.")
        BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
        BillingClient.BillingResponseCode.NETWORK_ERROR,
        -> PurchaseNotice.Failed("Couldn't reach Google Play", "Check your connection and try again.")
        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> PurchaseNotice.Failed(
            "Billing unavailable",
            "Google Play billing isn't available on this device.",
        )
        else -> PurchaseNotice.Failed(
            "Purchase didn't finish",
            "If you were charged, restart the app and tap Restore purchases.",
        )
    }
}
