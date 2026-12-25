package app.lovecards.fiftytwo

object AppConfig {
    val packsUrl: String get() = BuildConfig.PACKS_URL
    val termsUrl: String get() = BuildConfig.TERMS_URL
    val privacyUrl: String get() = BuildConfig.PRIVACY_URL
    val supportEmail: String get() = BuildConfig.SUPPORT_EMAIL
    val interstitialAdId: String get() = BuildConfig.ADMOB_INTERSTITIAL
    val rewardedAdId: String get() = BuildConfig.ADMOB_REWARDED

    data class Plan(
        val id: String,
        val label: String,
        val price: String,
        val note: String,
        val badge: String?,
        val oneTime: Boolean,
        val adsOnly: Boolean,
    )

    val plans: List<Plan>
        get() = listOf(
            Plan(BuildConfig.IAP_PRODUCT_7DAY, "Weekly", "₹69", "2 days for ₹10, then ₹69 / week", null, false, false),
            Plan(BuildConfig.IAP_PRODUCT_MONTHLY, "Monthly", "₹200", "₹200 / month", "Save 33%", false, false),
            Plan(BuildConfig.IAP_PRODUCT_YEARLY, "Yearly", "₹1,000", "₹1,000 / year", "Save 72%", false, false),
            Plan(BuildConfig.IAP_PRODUCT_LIFETIME, "Lifetime", "₹2,000", "One payment, forever", "Save 81%", true, false),
            Plan(BuildConfig.IAP_PRODUCT_REMOVE_ADS, "Remove ads", "₹50", "Ads gone forever. Card locks stay.", null, true, true),
        )

    const val FREE_CARDS = 30
    const val FREE_CUSTOM = 2
    val openPacks = setOf("couple", "soulmates", "our_cards")
}
