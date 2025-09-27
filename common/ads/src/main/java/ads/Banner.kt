package ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun BannerView(adUnit: String) {
  AndroidView(factory = { ctx ->
    AdView(ctx).apply {
      setAdSize(AdSize.BANNER)
      setAdUnitId(adUnit)
      loadAd(AdRequest.Builder().build())
    }
  })
}
