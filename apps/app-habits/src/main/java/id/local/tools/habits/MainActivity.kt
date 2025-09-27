package id.local.tools.habits

import ads.AdsInit
import ads.BannerView
import ads.Interstitial
import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import core.BaseActivity
import tracker.TrackerRepo

class MainActivity : BaseActivity() {
  private lateinit var inter: Interstitial
  private var interShown = false

  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val repo = remember { TrackerRepo(this) }
    var text by remember { mutableStateOf("") }
    var list by remember { mutableStateOf(repo.getAll()) }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      CenterAlignedTopAppBar(title = { Text(getString(R.string.app_name)) })
      OutlinedTextField(text, { text = it }, label = { Text(getString(R.string.placeholder)) }, modifier = Modifier.fillMaxWidth())
      Button(onClick = {
        if (text.isNotBlank()) {
          repo.add(text.trim()); text = ""; list = repo.getAll()
          if (!interShown) { interShown = true; inter.show() }
        }
      }) { Text(getString(R.string.action_add)) }
      LazyColumn { items(list) { Text(it) } }
      BannerView(adUnit = getString(R.string.ad_banner))
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AdsInit.init(this)
    inter = Interstitial(this, getString(R.string.ad_interstitial)).also { it.load() }
  }
}
