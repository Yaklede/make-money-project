package id.local.tools.skeleton

import ads.AdsInit
import ads.BannerView
import ads.Interstitial
import android.os.Bundle
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import core.BaseActivity
import listlite.ListLiteScreen

class MainActivity : BaseActivity() {
  private lateinit var inter: Interstitial
  private var interShown = false

  @Composable
  override fun Content() {
    Column {
      ListLiteScreen(
        title = getString(R.string.app_name),
        items = listOf("Item 1", "Item 2"),
        onItemClick = { if (!interShown) { interShown = true; inter.show() } }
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

