package app.lovecards.fiftytwo

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class Screen {
    data object Splash : Screen()
    data object Onboarding : Screen()
    data object Home : Screen()
    data object Settings : Screen()
    data object Privacy : Screen()
    data object Terms : Screen()
    data object HowTo : Screen()
    data object PackDetail : Screen()
    data object Create : Screen()
    data object Setup : Screen()
    data object Play : Screen()
    data object Recap : Screen()
    data object Paywall : Screen()

    fun label() = when (this) {
        Splash -> "splash"
        Onboarding -> "onboarding"
        Home -> "home"
        Settings -> "settings"
        Privacy -> "privacy"
        Terms -> "terms"
        HowTo -> "how_to"
        PackDetail -> "pack"
        Create -> "create"
        Setup -> "setup"
        Play -> "play"
        Recap -> "recap"
        Paywall -> "paywall"
    }
}

data class UiState(
    val screen: Screen = Screen.Splash,
    val onboardPage: Int = 0,
    val catalog: RemoteCatalog = RemoteCatalog(),
    val cards: List<Card> = emptyList(),
    val custom: List<CustomCard> = emptyList(),
    val tab: Mode = Mode.Mix,
    val cardCount: Int = 4,
    val nameA: String = "",
    val nameB: String = "",
    val selectedPackId: String? = null,
    val packIndex: Int = 0,
    val deck: List<PlayCard> = emptyList(),
    val index: Int = 0,
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val skips: Int = 0,
    val playAnswer: String = "",
    val showPlayGuide: Boolean = false,
    val loading: Boolean = true,
    val catalogLive: Boolean = false,
    val error: String? = null,
    val createText: String = "",
    val createMood: String = "romantic",
    val createRound: String = "know_me",
    val createIntensity: String = "light",
    val premium: Boolean = false,
    val adsRemoved: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val usedIds: Set<String> = emptySet(),
    val packOrder: List<String> = emptyList(),
    val paywallHard: Boolean = false,
    val paywallFrom: Screen = Screen.Home,
    val legalReturnTo: Screen = Screen.Settings,
    val adOnPaywallClose: Boolean = false,
    val adNote: String? = null,
    val pickedOption: Int? = null,
    val products: List<StoreProduct> = emptyList(),
    val packUnlocks: Map<String, Long> = emptyMap(),
    val unlockPrompt: String? = null,
    val unlockThenPlay: Boolean = false,
    val purchaseNotice: PurchaseNotice = PurchaseNotice.Idle,
    val museGender: String = "female",
    val museEmotion: MuseEmotion = MuseEmotion.IDLE,
    val showExitDialog: Boolean = false,
    val shouldPromptReview: Boolean = false,
) {
    val noAds: Boolean get() = premium || adsRemoved
}

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val local = LocalStore(app)
    private val packs = PackRepository(app)
    private val billing = BillingRepository(app, local)
    private var purchaseKind = "buy"
    private var purchaseProduct = ""
    private val ads = AdsController(app)
    private var adJob: Job? = null
    private var museJob: Job? = null
    private var lastInterstitialAt = 0L
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    val ourPack = RemotePack("our_cards", "Our cards", "Cards you wrote together.")

    init {
        _state.value = UiState(loading = true, screen = Screen.Splash)
        viewModelScope.launch {
            val started = System.currentTimeMillis()
            val catalog = withContext(Dispatchers.IO) {
                Analytics.catching("catalog_cache", RemoteCatalog()) { packs.cached() }
            }
            val onboard = Analytics.catching("onboarding_flag", false) { !local.seenOnboarding() }
            val custom = Analytics.catching("custom_cards", emptyList()) { local.customCards() }
            val names = Analytics.catching("names", "" to "") { local.names() }
            val gender = Analytics.catching("muse_gender", "female") { local.museGender() }
            val premiumNow = Analytics.catching("premium_flag", false) { local.isPremium() }
            val removedNow = Analytics.catching("ads_flag", false) { local.adsRemoved() }
            val favs = Analytics.catching("favorites", emptySet()) { local.favorites() }
            val used = Analytics.catching("used_ids", emptySet()) { local.usedIds() }
            val unlocks = Analytics.catching("pack_unlocks", emptyMap()) { local.packUnlocks() }
            val seenPay = Analytics.catching("paywall_flag", false) { local.seenPaywall() }
            _state.update { s ->
                s.copy(
                    catalog = catalog,
                    cards = packs.flatten(catalog, custom),
                    custom = custom,
                    nameA = names.first.take(24),
                    nameB = names.second.take(24),
                    museGender = gender,
                    premium = premiumNow,
                    adsRemoved = removedNow,
                    favorites = favs,
                    usedIds = used,
                    packUnlocks = unlocks,
                )
            }
            val remote = Analytics.catching("catalog_refresh", null) { packs.refreshRemote() }
            val wait = 1200L - (System.currentTimeMillis() - started)
            if (wait > 0) delay(wait)
            applyRemote(remote)
            _state.update { s ->
                val hasNoAds = s.premium || s.adsRemoved
                val next = when {
                    onboard -> Screen.Onboarding
                    !s.premium && !seenPay -> Screen.Paywall
                    else -> Screen.Home
                }
                s.copy(
                    screen = next,
                    paywallHard = false,
                    paywallFrom = Screen.Home,
                    adOnPaywallClose = next == Screen.Paywall && !hasNoAds,
                )
            }
        }
        viewModelScope.launch {
            Analytics.catching("billing_start", Unit) { billing.start() }
        }
        ads.start()
        viewModelScope.launch {
            billing.products.collect { list -> _state.update { it.copy(products = list) } }
        }
        viewModelScope.launch {
            billing.premium.collect { premium ->
                _state.update { s ->
                    val screen = leavePaywall(s, premium, s.adsRemoved)
                    s.copy(premium = premium, screen = screen, adOnPaywallClose = keepPaywallAd(s, screen))
                }
            }
        }
        viewModelScope.launch {
            billing.adsRemoved.collect { removed ->
                _state.update { s ->
                    val screen = leavePaywall(s, s.premium, removed)
                    s.copy(adsRemoved = removed, screen = screen, adOnPaywallClose = keepPaywallAd(s, screen))
                }
            }
        }
        viewModelScope.launch {
            billing.notice.collect { notice ->
                when (notice) {
                    is PurchaseNotice.Success -> Analytics.event(
                        if (purchaseKind == "restore") "purchase_restored" else "purchase_success",
                        "product" to purchaseProduct,
                        "title" to notice.title,
                    )
                    is PurchaseNotice.Failed -> {
                        Analytics.event(
                            "purchase_fail",
                            "kind" to purchaseKind,
                            "product" to purchaseProduct,
                            "reason" to notice.title,
                        )
                        Analytics.record("purchase_fail", "${notice.title}. ${notice.message}")
                    }
                    else -> Unit
                }
                _state.value = _state.value.copy(purchaseNotice = notice, error = null)
                if (notice is PurchaseNotice.Success) {
                    viewModelScope.launch {
                        delay(1700)
                        if (_state.value.purchaseNotice is PurchaseNotice.Success) finishPurchaseNotice(closeIfUnlocked = true)
                    }
                }
            }
        }
    }

    private fun keepPaywallAd(s: UiState, screen: Screen): Boolean =
        if (s.screen == Screen.Paywall && screen != Screen.Paywall) false else s.adOnPaywallClose

    private fun leavePaywall(s: UiState, premium: Boolean, removed: Boolean): Screen {
        if (s.screen != Screen.Paywall) return s.screen
        if (s.purchaseNotice is PurchaseNotice.Working || s.purchaseNotice is PurchaseNotice.Success) return s.screen
        val unlocked = if (s.paywallHard) premium else premium || removed
        return if (unlocked) s.paywallFrom.takeUnless { it == Screen.Paywall } ?: Screen.Home else s.screen
    }

    fun refreshCatalog(fromError: Boolean = false) {
        if (fromError) Analytics.event("error_click", "button" to "try_again", "where" to "catalog")
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            applyRemote(Analytics.catching("catalog_refresh", null) { packs.refreshRemote() })
        }
    }

    private fun applyRemote(remote: RemoteCatalog?) {
        val catalog = remote ?: _state.value.catalog
        _state.value = _state.value.copy(
            catalog = catalog,
            cards = packs.flatten(catalog, _state.value.custom),
            catalogLive = remote != null,
            loading = false,
        )
    }

    private suspend fun reload() {
        val custom = local.customCards()
        _state.value = _state.value.copy(
            cards = packs.flatten(_state.value.catalog, custom),
            custom = custom,
        )
    }

    fun displayPacks(): List<RemotePack> {
        val s = _state.value
        return if (s.custom.isEmpty()) s.catalog.packs else s.catalog.packs + ourPack
    }

    fun cardsInPack(id: String?): List<Card> {
        val s = _state.value
        return when (id) {
            null -> s.cards
            "our_cards" -> s.cards.filter { it.packId == "our_cards" || it.source == "custom" }
            "favourites" -> s.cards.filter { it.id in s.favorites }
            else -> s.cards.filter { it.packId == id }
        }
    }

    fun orderedPackCards(): List<Card> {
        val s = _state.value
        val base = cardsInPack(s.selectedPackId)
        if (s.packOrder.isEmpty()) return base
        val byId = base.associateBy { it.id }
        val ordered = s.packOrder.mapNotNull { byId[it] }
        val extra = base.filter { it.id !in s.packOrder.toSet() }
        return ordered + extra
    }

    fun packName(id: String?): String = when (id) {
        null -> "Mix"
        "our_cards" -> "Our cards"
        "favourites" -> "Favourites"
        else -> _state.value.catalog.packs.find { it.id == id }?.name ?: "Pack"
    }

    fun goHome() {
        adJob?.cancel()
        val leavingRound = _state.value.screen == Screen.Play || _state.value.screen == Screen.Recap
        _state.value = _state.value.copy(
            screen = Screen.Home,
            error = null,
            playAnswer = "",
            adNote = null,
            showExitDialog = false,
            museEmotion = if (leavingRound) MuseEmotion.SAD else _state.value.museEmotion,
        )
        if (leavingRound) pulseMuse(MuseEmotion.SAD, 1_200L)
    }

    fun backFromSettings() {
        val s = _state.value.screen
        if (s == Screen.Privacy || s == Screen.Terms) {
            _state.update { it.copy(screen = it.legalReturnTo, error = null) }
        } else if (s == Screen.HowTo) {
            go(Screen.Settings)
        } else {
            goHome()
        }
    }

    fun openLegal(screen: Screen) {
        _state.update { it.copy(legalReturnTo = it.screen, screen = screen, error = null) }
    }

    fun clearPersonalData() {
        viewModelScope.launch {
            local.clearPersonalData()
            val catalog = _state.value.catalog
            _state.update { s ->
                s.copy(
                    custom = emptyList(),
                    usedIds = emptySet(),
                    nameA = "",
                    nameB = "",
                    cards = packs.flatten(catalog, emptyList()),
                    screen = Screen.Home,
                    error = null,
                )
            }
        }
    }

    fun resetSeenCards() {
        viewModelScope.launch {
            local.clearUsed()
            _state.update { it.copy(usedIds = emptySet()) }
        }
    }

    fun consumeReviewPrompt() {
        _state.update { it.copy(shouldPromptReview = false) }
        viewModelScope.launch { local.setLastReviewPromptAt(System.currentTimeMillis()) }
    }

    fun go(screen: Screen) {
        _state.value = _state.value.copy(screen = screen, error = null)
    }

    fun nextOnboard() {
        _state.value = _state.value.copy(onboardPage = _state.value.onboardPage + 1)
    }

    fun prevOnboard() {
        _state.value = _state.value.copy(onboardPage = (_state.value.onboardPage - 1).coerceAtLeast(0))
    }

    fun skipOnboard() = finishOnboard(null)

    fun finishOnboard(packId: String?, keepNames: Boolean = true) {
        viewModelScope.launch {
            val s = _state.value
            val a = if (keepNames) s.nameA.trim() else ""
            val b = if (keepNames) s.nameB.trim() else ""
            if (a.isNotEmpty() || b.isNotEmpty()) local.saveNames(a, b)
            local.setSeenOnboarding()
            val premium = _state.value.premium
            if (!premium) Analytics.event("paywall_view", "source" to "onboarding", "gate" to "soft")
            val showPaywall = !premium
            if (showPaywall) billing.ensureProductsLoaded()
            _state.update { current ->
                current.copy(
                    screen = if (showPaywall) Screen.Paywall else Screen.Home,
                    paywallHard = false,
                    paywallFrom = Screen.Home,
                    adOnPaywallClose = showPaywall && !current.noAds,
                    onboardPage = 0,
                    nameA = a,
                    nameB = b,
                    selectedPackId = packId ?: current.selectedPackId,
                )
            }
        }
    }

    fun openPaywall(hard: Boolean, source: String) {
        val gate = if (hard) "hard" else "soft"
        Analytics.event("premium_click", "source" to source, "gate" to gate)
        Analytics.event("paywall_view", "source" to source, "gate" to gate)
        billing.ensureProductsLoaded()
        _state.update { s ->
            val from = if (s.screen == Screen.Paywall) s.paywallFrom else s.screen
            s.copy(
                screen = Screen.Paywall,
                paywallHard = hard,
                paywallFrom = from,
                adOnPaywallClose = !s.noAds,
                error = null,
            )
        }
    }

    fun closePaywall(activity: Activity) {
        val s = _state.value
        if (s.adNote != null || s.purchaseNotice is PurchaseNotice.Working) return
        Analytics.event("paywall_dismiss", "source" to s.paywallFrom.label(), "gate" to if (s.paywallHard) "hard" else "soft")
        val dest = if (s.paywallFrom == Screen.Paywall) Screen.Home else s.paywallFrom
        val showAd = !s.noAds && s.adOnPaywallClose
        viewModelScope.launch { local.setSeenPaywall() }
        if (!showAd || (!ads.hasInterstitial() && !ads.isInterstitialLoading())) {
            if (!s.noAds) ads.loadInterstitial()
            _state.update { it.copy(screen = dest, adOnPaywallClose = false, error = null) }
            return
        }
        _state.update { it.copy(adOnPaywallClose = false, adNote = "Ad loading", error = null) }
        viewModelScope.launch {
            val deadline = System.currentTimeMillis() + 2_000L
            while (!ads.hasInterstitial() && ads.isInterstitialLoading() && System.currentTimeMillis() < deadline) {
                delay(150)
            }
            _state.update { it.copy(adNote = null) }
            val current = _state.value
            if (current.screen != Screen.Paywall || current.purchaseNotice !is PurchaseNotice.Idle || current.noAds) {
                return@launch
            }
            ads.showInterstitial(activity) {
                _state.update { now ->
                    if (now.screen == Screen.Paywall) now.copy(screen = dest, adNote = null) else now
                }
            }
        }
    }

    fun setMuseGender(value: String) {
        val gender = if (value.equals("male", true)) "male" else "female"
        _state.value = _state.value.copy(museGender = gender)
        viewModelScope.launch { local.setMuseGender(gender) }
    }

    fun pulseMuse(emotion: MuseEmotion, holdMs: Long = 1_500L) {
        museJob?.cancel()
        museJob = viewModelScope.launch {
            _state.value = _state.value.copy(museEmotion = emotion)
            if (emotion == MuseEmotion.IDLE) return@launch
            delay(holdMs)
            if (_state.value.museEmotion == emotion) {
                _state.value = _state.value.copy(museEmotion = MuseEmotion.IDLE)
            }
        }
    }

    fun openExitDialog() {
        museJob?.cancel()
        _state.value = _state.value.copy(showExitDialog = true, museEmotion = MuseEmotion.SAD)
    }

    fun dismissExitDialog() {
        _state.value = _state.value.copy(showExitDialog = false, museEmotion = MuseEmotion.IDLE)
    }

    fun confirmExitApp(activity: Activity) {
        val s = _state.value
        if (s.adNote != null) return
        if (s.noAds || (!ads.hasInterstitial() && !ads.isInterstitialLoading())) {
            _state.update { it.copy(showExitDialog = false, museEmotion = MuseEmotion.SAD, adNote = null) }
            if (s.noAds) {
                activity.finish()
            } else {
                ads.showInterstitial(activity) { activity.finish() }
            }
            return
        }
        _state.update { it.copy(showExitDialog = false, museEmotion = MuseEmotion.SAD, adNote = "Ad loading") }
        viewModelScope.launch {
            val deadline = System.currentTimeMillis() + 2_000L
            while (!ads.hasInterstitial() && ads.isInterstitialLoading() && System.currentTimeMillis() < deadline) {
                delay(150)
            }
            _state.update { it.copy(adNote = null) }
            ads.showInterstitial(activity) { activity.finish() }
        }
    }

    fun buy(activity: Activity, product: StoreProduct) {
        if (_state.value.purchaseNotice is PurchaseNotice.Working) return
        purchaseKind = "buy"
        purchaseProduct = product.id
        Analytics.event(
            "purchase_start",
            "product" to product.id,
            "plan" to product.label,
            "ads_only" to product.adsOnly.toString(),
        )
        billing.launch(activity, product)
    }

    fun restorePurchases() {
        if (_state.value.purchaseNotice is PurchaseNotice.Working) return
        purchaseKind = "restore"
        purchaseProduct = ""
        Analytics.event("purchase_restore", "screen" to _state.value.screen.label())
        billing.restore()
    }

    fun dismissPurchaseNotice() {
        val notice = _state.value.purchaseNotice
        if (notice is PurchaseNotice.Failed) {
            Analytics.event("error_click", "button" to "ok", "where" to "purchase", "message" to notice.title)
        }
        finishPurchaseNotice(notice is PurchaseNotice.Success)
    }

    private fun finishPurchaseNotice(closeIfUnlocked: Boolean) {
        val now = _state.value
        val unlocked = if (now.paywallHard) now.premium else now.noAds
        val screen = if (closeIfUnlocked && now.screen == Screen.Paywall && unlocked) {
            now.paywallFrom.takeUnless { it == Screen.Paywall } ?: Screen.Home
        } else {
            now.screen
        }
        if (screen != now.screen) viewModelScope.launch { local.setSeenPaywall() }
        billing.clearNotice()
        _state.value = _state.value.copy(
            screen = screen,
            purchaseNotice = PurchaseNotice.Idle,
            adOnPaywallClose = if (screen != now.screen) false else now.adOnPaywallClose,
        )
    }

    fun openPlayGuide() { _state.value = _state.value.copy(showPlayGuide = true) }

    fun closePlayGuide() {
        _state.value = _state.value.copy(showPlayGuide = false)
        viewModelScope.launch { local.setSeenPlayGuide() }
    }

    fun setTab(mode: Mode) { _state.value = _state.value.copy(tab = mode) }
    fun setCardCount(n: Int) { _state.value = _state.value.copy(cardCount = n) }
    fun setNameA(v: String) { _state.update { it.copy(nameA = v.replace("\n", " ").take(24)) } }
    fun setNameB(v: String) { _state.update { it.copy(nameB = v.replace("\n", " ").take(24)) } }
    fun setPlayAnswer(v: String) {
        val digits = v.filter { it.isDigit() }.take(2)
        val next = when {
            digits.isEmpty() -> ""
            digits.toInt() in 1..10 -> digits.toInt().toString()
            digits == "1" -> "1"
            else -> _state.value.playAnswer
        }
        _state.value = _state.value.copy(playAnswer = next)
    }
    fun pickPackType(id: String?) { _state.value = _state.value.copy(selectedPackId = id) }

    fun cyclePack(dir: Int) {
        val ids = listOf<String?>(null) + displayPacks().map { it.id }
        val i = ids.indexOf(_state.value.selectedPackId).let { if (it < 0) 0 else it }
        pickPackType(ids[(i + dir).mod(ids.size)])
    }

    fun startGame() {
        _state.value = _state.value.copy(screen = Screen.Setup)
    }

    fun isPackOpen(id: String?): Boolean {
        val s = _state.value
        if (id == "favourites") return s.premium
        if (id == null || id in AppConfig.openPacks) return true
        if (s.premium || s.adsRemoved) return true
        return (s.packUnlocks[id] ?: 0L) > System.currentTimeMillis()
    }

    fun openPack(id: String) {
        if (id == "favourites" && !_state.value.premium) {
            openPaywall(true, "favourites")
            return
        }
        if (!isPackOpen(id)) {
            _state.value = _state.value.copy(unlockPrompt = id, unlockThenPlay = false, error = null)
            return
        }
        revealPack(id)
    }

    fun dismissUnlock() {
        _state.value = _state.value.copy(unlockPrompt = null, unlockThenPlay = false)
    }

    fun confirmUnlock(activity: Activity) {
        val id = _state.value.unlockPrompt ?: return
        val playAfter = _state.value.unlockThenPlay
        ads.showRewarded(
            activity,
            onReward = {
                val until = System.currentTimeMillis() + 30 * 60 * 1000L
                viewModelScope.launch { local.setPackUnlock(id, until) }
                _state.value = _state.value.copy(
                    packUnlocks = _state.value.packUnlocks + (id to until),
                    unlockPrompt = null,
                    unlockThenPlay = false,
                    error = null,
                )
                if (playAfter) startWithGameAd(activity) else revealPack(id)
            },
            onSkip = { showError("unlock_ad", "Watch the ad to open this pack for 30 minutes.") },
            onNotReady = { showError("unlock_ad", "The ad is still loading. Try again in a moment.") },
        )
    }

    private fun revealPack(id: String) {
        val order = cardsInPack(id).map { it.id }.shuffled()
        _state.value = _state.value.copy(
            selectedPackId = id,
            packIndex = 0,
            packOrder = order,
            pickedOption = null,
            screen = Screen.PackDetail,
        )
    }

    fun advancePack(activity: Activity) {
        val s = _state.value
        if (s.adNote != null) return
        val cards = orderedPackCards()
        if (s.packIndex >= cards.lastIndex) return
        val next = s.packIndex + 1
        val pack = s.selectedPackId
        val open = pack in AppConfig.openPacks || pack == "our_cards" || pack == "favourites"
        if (!s.premium && !open && next >= AppConfig.FREE_CARDS) {
            openPaywall(true, "card_limit")
            return
        }
        val showAd = !s.noAds && (s.packIndex + 1) % 5 == 0
        if (showAd) countdownThen(activity) { stepPack() } else stepPack()
    }

    private fun stepPack() {
        _state.value = _state.value.copy(packIndex = _state.value.packIndex + 1, pickedOption = null, adNote = null)
    }

    fun onHeart(cardId: String) {
        if (!_state.value.premium) {
            openPaywall(true, "favourite")
            return
        }
        viewModelScope.launch {
            val now = _state.value.favorites
            val adding = cardId !in now
            val next = if (adding) now + cardId else now - cardId
            local.setFavorites(next)
            _state.value = _state.value.copy(favorites = next)
            if (adding) pulseMuse(MuseEmotion.HAPPY)
        }
    }

    fun pickOption(index: Int) {
        _state.value = _state.value.copy(pickedOption = index)
    }

    private fun countdownThen(activity: Activity, then: () -> Unit) {
        adJob?.cancel()
        adJob = viewModelScope.launch {
            for (n in 3 downTo 1) {
                _state.value = _state.value.copy(adNote = "Ad in $n")
                delay(800)
            }
            _state.value = _state.value.copy(adNote = "Ad loading")
            ads.showInterstitial(activity) { then() }
        }
    }

    fun prevPackCard() {
        _state.value = _state.value.copy(packIndex = (_state.value.packIndex - 1).coerceAtLeast(0))
    }

    fun backFromPack() {
        if (_state.value.packIndex > 0) prevPackCard() else goHome()
    }

    fun beginSession(activity: Activity) {
        val s = _state.value
        val pack = s.selectedPackId
        if (pack == "favourites" && !s.premium) {
            openPaywall(true, "play_favourites")
            return
        }
        if (pack != null && !isPackOpen(pack)) {
            _state.value = s.copy(unlockPrompt = pack, unlockThenPlay = true, error = null)
            return
        }
        startWithGameAd(activity)
    }

    private fun startWithGameAd(activity: Activity) {
        if (_state.value.noAds) {
            startSession(activity, openingAd = false)
            return
        }
        ads.showRewarded(
            activity,
            onReward = { startSession(activity, openingAd = false) },
            onSkip = { showError("start_ad", "Watch the ad to start the game.") },
            onNotReady = { showError("start_ad", "The ad is still loading. Try again in a moment.") },
        )
    }

    private fun startSession(activity: Activity, openingAd: Boolean) {
        viewModelScope.launch {
            val s = _state.value
            local.saveNames(s.nameA.ifBlank { "You" }, s.nameB.ifBlank { "Them" })
            val used = local.usedIds()
            val guide = !Analytics.catching("play_guide", true) { local.seenPlayGuide() }
            val pool = when {
                s.selectedPackId == "favourites" -> s.cards.filter { it.id in s.favorites }
                s.premium || s.adsRemoved || s.selectedPackId != null -> s.cards
                else -> s.cards.filter { isPackOpen(it.packId) }
            }
            val deck = DeckBuilder.session(pool, s.selectedPackId?.takeUnless { it == "favourites" }, s.tab, s.cardCount, used)
            if (deck.isEmpty()) {
                Analytics.event("error_shown", "where" to "empty_deck", "message" to "No cards to play yet.", "screen" to "setup")
                Analytics.record("empty_deck", "No cards to play yet.")
                _state.value = s.copy(error = "No cards to play yet.", screen = Screen.Setup)
                return@launch
            }
            val go = {
                _state.value = _state.value.copy(
                    showPlayGuide = guide,
                    nameA = s.nameA.ifBlank { "You" },
                    nameB = s.nameB.ifBlank { "Them" },
                    deck = deck,
                    index = 0,
                    scoreA = 0,
                    scoreB = 0,
                    skips = 0,
                    playAnswer = "",
                    pickedOption = null,
                    error = null,
                    screen = Screen.Play,
                    museEmotion = MuseEmotion.IDLE,
                )
            }
            if (openingAd) showSpacedInterstitial(activity, go) else go()
        }
    }

    private fun showSpacedInterstitial(activity: Activity, then: () -> Unit) {
        val now = System.currentTimeMillis()
        if (now - lastInterstitialAt < 180_000L) {
            then()
            return
        }
        lastInterstitialAt = now
        ads.showInterstitial(activity, then)
    }

    fun currentMark(): Int? = _state.value.playAnswer.toIntOrNull()?.takeIf { it in 1..10 }

    fun submitMark(activity: Activity) {
        val s = _state.value
        val card = s.deck.getOrNull(s.index)?.card
        val mark = if (!card?.options.isNullOrEmpty()) {
            if (s.pickedOption == null) return
            5
        } else {
            currentMark() ?: return
        }
        finishTurn(activity, mark)
    }

    fun skipCard(activity: Activity) {
        pulseMuse(MuseEmotion.SAD)
        finishTurn(activity, 0)
    }

    private fun finishTurn(activity: Activity, mark: Int) {
        val s = _state.value
        if (mark in 1..10) pulseMuse(MuseEmotion.HAPPY)
        val recap = s.index + 1 >= s.deck.size
        if (recap && !s.noAds) ads.showInterstitial(activity) { settle(mark) } else settle(mark)
    }

    private fun settle(mark: Int) {
        val s = _state.value
        val current = s.deck.getOrNull(s.index) ?: return
        viewModelScope.launch { local.addUsed(current.card.id) }
        var a = s.scoreA
        var b = s.scoreB
        if (mark in 1..10) {
            if (current.holderIsA) a += mark else b += mark
        }
        val skips = s.skips + if (mark == 0) 1 else 0
        val next = s.index + 1
        if (next >= s.deck.size) {
            museJob?.cancel()
            _state.update { cur ->
                cur.copy(
                    usedIds = cur.usedIds + current.card.id,
                    scoreA = a,
                    scoreB = b,
                    skips = skips,
                    playAnswer = "",
                    pickedOption = null,
                    screen = Screen.Recap,
                    museEmotion = MuseEmotion.SAD,
                )
            }
            viewModelScope.launch {
                val games = local.incrementCompletedGames()
                val lastPrompt = local.lastReviewPromptAt()
                val thirtyDays = 30L * 24L * 60L * 60L * 1000L
                val happy = games >= 2 && skips < s.deck.size && (System.currentTimeMillis() - lastPrompt >= thirtyDays)
                if (happy) {
                    _state.update { cur ->
                        if (cur.screen == Screen.Recap) cur.copy(shouldPromptReview = true) else cur
                    }
                }
            }
        } else {
            _state.update { cur ->
                cur.copy(
                    usedIds = cur.usedIds + current.card.id,
                    index = next,
                    scoreA = a,
                    scoreB = b,
                    skips = skips,
                    playAnswer = "",
                    pickedOption = null,
                )
            }
        }
    }

    fun backCard() {
        val s = _state.value
        if (s.index > 0) _state.value = s.copy(index = s.index - 1, playAnswer = "", pickedOption = null)
    }

    fun playAgain(activity: Activity) = beginSession(activity)

    fun setCreateText(v: String) { _state.value = _state.value.copy(createText = v.take(200), error = null) }
    fun setCreateMood(v: String) { _state.value = _state.value.copy(createMood = v) }
    fun setCreateRound(v: String) { _state.value = _state.value.copy(createRound = v) }

    fun saveCustom(activity: Activity) {
        val s = _state.value
        val text = s.createText.trim()
        if (text.isEmpty()) return
        if (s.cards.any { it.text.equals(text, true) }) {
            showError("custom_card", "That question already exists")
            return
        }
        if (s.noAds) writeCustom(s, text) else ads.showRewarded(
            activity,
            onReward = { writeCustom(_state.value, text) },
            onSkip = { showError("save_ad", "Watch the ad to save this card, or get Premium.") },
            onNotReady = { showError("save_ad", "The ad is still loading. Try again in a moment.") },
        )
    }

    private fun writeCustom(s: UiState, text: String) {
        viewModelScope.launch {
            local.addCustom(
                CustomCard(
                    id = local.newCustomId(),
                    packId = "our_cards",
                    text = text,
                    mood = s.createMood,
                    roundType = s.createRound,
                    intensity = s.createIntensity,
                ),
            )
            reload()
            _state.value = _state.value.copy(
                createText = "",
                error = null,
                selectedPackId = "our_cards",
                packIndex = 0,
                screen = Screen.PackDetail,
            )
        }
    }

    private fun showError(where: String, message: String) {
        Analytics.event(
            "error_shown",
            "where" to where,
            "message" to message,
            "screen" to _state.value.screen.label(),
        )
        Analytics.record(where, message)
        _state.value = _state.value.copy(error = message)
    }

    override fun onCleared() {
        billing.close()
        super.onCleared()
    }
}
