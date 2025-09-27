package id.local.tools.ussd

import ads.AdsInit
import ads.BannerView
import ads.Interstitial
import android.os.Bundle
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import core.BaseActivity
import core.copyToClipboard
import core.shareText
import listlite.ListLiteScreen

class MainActivity : BaseActivity() {
  private lateinit var inter: Interstitial
  private var interShown = false

  @Composable
  override fun Content() {
    val seed = remember { assets.open("seed_id.json").reader().readText() }
    val items = remember(seed) {
      try {
        val obj = org.json.JSONObject(seed)
        val arr = obj.getJSONArray("items")
        List(arr.length()) { i -> arr.getString(i) }
      } catch (e: Exception) {
        listOf("*888# Telkomsel", "*123# Indosat")
      }
    }
    Column {
      ListLiteScreen(
        title = getString(R.string.app_name),
        items = items,
        onItemClick = { code ->
          copyToClipboard(this@MainActivity, "USSD", code)
          if (!interShown) { interShown = true; inter.show() }
        },
        searchLabel = getString(R.string.search)
      )
      BannerView(adUnit = getString(R.string.ad_banner))
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AdsInit.init(this)
    inter = Interstitial(this, getString(R.string.ad_interstitial)).also { it.load() }
  }
}
