package ui.screens

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class InterstitialAdManage(
    private val activity: Activity
) {
    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var isShowing = false

    // Google official test interstitial ad unit ID
    private val adUnitId =
        "ca-app-pub-3940256099942544/1033173712"

    fun loadAd(onAdLoaded: () -> Unit = {}) {
        if (isLoading || isShowing || interstitialAd != null) {
            if (interstitialAd != null) {
                onAdLoaded()
            }
            return
        }

        isLoading = true

        InterstitialAd.load(
            activity,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {
                    isLoading = false
                    interstitialAd = ad
                    Log.d("INTERSTITIAL", "Ad loaded")
                    onAdLoaded()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    interstitialAd = null
                    Log.e(
                        "INTERSTITIAL",
                        "Load failed: ${error.code} ${error.message}"
                    )
                    onAdLoaded()
                }
            }
        )
    }

    fun showAd(onComplete: () -> Unit) {
        val ad = interstitialAd

        if (isShowing) return

        if (ad == null || activity.isFinishing || activity.isDestroyed) {
            onComplete()
            return
        }

        isShowing = true
        interstitialAd = null

        ad.fullScreenContentCallback =
            object : FullScreenContentCallback() {

                override fun onAdDismissedFullScreenContent() {
                    isShowing = false
                    loadAd()
                    onComplete()
                }

                override fun onAdFailedToShowFullScreenContent(
                    error: AdError
                ) {
                    isShowing = false
                    Log.e("INTERSTITIAL", error.message)
                    loadAd()
                    onComplete()
                }
            }

        ad.show(activity)
    }
}
