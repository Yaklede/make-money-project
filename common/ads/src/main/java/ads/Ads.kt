package ads

import android.app.Activity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.MobileAds

object AdsInit {
  fun init(activity: Activity) { MobileAds.initialize(activity) }
}

class Interstitial(private val activity: Activity, private val unitId: String) {
  private var ad: com.google.android.gms.ads.interstitial.InterstitialAd? = null

  fun load() {
    com.google.android.gms.ads.interstitial.InterstitialAd.load(
      activity,
      unitId,
      AdRequest.Builder().build(),
      object : com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback() {
        override fun onAdLoaded(p0: com.google.android.gms.ads.interstitial.InterstitialAd) {
          ad = p0
        }
      }
    )
  }

  fun show(after: () -> Unit = {}) {
    val toShow = ad ?: return after()
    toShow.fullScreenContentCallback = object : FullScreenContentCallback() {
      override fun onAdDismissedFullScreenContent() { after() }
    }
    toShow.show(activity)
    ad = null
  }
}

