package com.example.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.data.ClutchConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class RewardedAdManager(private val appContext: Context) {

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false
    private var initialized = false
    private var currentAdUnitId: String = ClutchConfig.ADMOB_REWARDED_AD_UNIT_ID

    fun initialize() {
        if (initialized) return
        initialized = true
        try {
            MobileAds.initialize(appContext) {
                loadAd()
            }
        } catch (e: Exception) {
            Log.w(TAG, "AdMob init skipped: ${e.message}")
        }
    }

    fun updateAdUnitId(remoteUnitId: String) {
        val clean = remoteUnitId.trim()
        val resolved = if (com.example.ui.components.isValidAdMobUnitId(clean)) {
            clean
        } else {
            ClutchConfig.ADMOB_REWARDED_AD_UNIT_ID
        }
        if (resolved == currentAdUnitId) return
        currentAdUnitId = resolved
        rewardedAd = null
        isLoading = false
        if (initialized) loadAd()
    }

    fun loadAd() {
        if (isLoading || rewardedAd != null) return
        isLoading = true
        try {
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                currentAdUnitId,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isLoading = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        isLoading = false
                    }
                }
            )
        } catch (e: Exception) {
            rewardedAd = null
            isLoading = false
            Log.w(TAG, "AdMob load skipped: ${e.message}")
        }
    }

    /**
     * Shows a real Google AdMob Rewarded Ad if loaded; otherwise invokes [onUnavailable]
     * so the app gracefully falls back to the countdown modal.
     */
    fun showAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null || activity == null || activity.isFinishing || activity.isDestroyed) {
            loadAd()
            onUnavailable()
            return
        }

        rewardedAd = null
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadAd()
                if (earned) onRewardEarned()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                loadAd()
                onUnavailable()
            }
        }

        ad.show(activity) {
            earned = true
        }
    }

    companion object {
        private const val TAG = "RewardedAdManager"
    }
}
