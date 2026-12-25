package app.lovecards.fiftytwo

import android.app.Activity
import android.app.Application
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class AdsController(private val app: Application) {
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    @Volatile private var loadingInterstitial = false
    @Volatile private var loadingRewarded = false

    fun start() {
        MobileAds.initialize(app) {
            loadInterstitial()
            loadRewarded()
        }
    }

    fun loadInterstitial() {
        if (interstitial != null || loadingInterstitial) return
        loadingInterstitial = true
        InterstitialAd.load(
            app,
            AppConfig.interstitialAdId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loadingInterstitial = false
                    interstitial = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingInterstitial = false
                    interstitial = null
                }
            },
        )
    }

    fun loadRewarded() {
        if (rewarded != null || loadingRewarded) return
        loadingRewarded = true
        RewardedAd.load(
            app,
            AppConfig.rewardedAdId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    loadingRewarded = false
                    rewarded = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingRewarded = false
                    rewarded = null
                }
            },
        )
    }

    fun hasInterstitial(): Boolean = interstitial != null
    fun isInterstitialLoading(): Boolean = loadingInterstitial

    fun showInterstitial(activity: Activity, onDone: () -> Unit) {
        val done = once(onDone)
        val ad = interstitial
        if (ad == null || showing || !activity.isUsable()) {
            if (ad == null) loadInterstitial()
            done()
            return
        }
        showing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                showing = false
                interstitial = null
                loadInterstitial()
                done()
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                showing = false
                interstitial = null
                loadInterstitial()
                done()
            }
        }
        try {
            ad.show(activity)
        } catch (error: RuntimeException) {
            Analytics.failure("interstitial_ad", error)
            showing = false
            interstitial = null
            loadInterstitial()
            done()
        }
    }

    fun showRewarded(activity: Activity, onReward: () -> Unit, onSkip: () -> Unit, onNotReady: () -> Unit) {
        val ad = rewarded
        if (ad == null || showing || !activity.isUsable()) {
            if (ad == null) loadRewarded()
            if (showing || !activity.isUsable()) onSkip() else onNotReady()
            return
        }
        var earned = false
        val finish = once { if (earned) onReward() else onSkip() }
        showing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                showing = false
                rewarded = null
                loadRewarded()
                finish()
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                showing = false
                rewarded = null
                loadRewarded()
                finish()
            }
        }
        try {
            ad.show(activity) { earned = true }
        } catch (error: RuntimeException) {
            Analytics.failure("rewarded_ad", error)
            showing = false
            rewarded = null
            loadRewarded()
            finish()
        }
    }

    private var showing = false

    private fun once(block: () -> Unit): () -> Unit {
        var called = false
        return {
            if (!called) {
                called = true
                block()
            }
        }
    }

    private fun Activity.isUsable() = !isFinishing && !isDestroyed
}
