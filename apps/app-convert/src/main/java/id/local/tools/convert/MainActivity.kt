package id.local.tools.convert

import ads.AdsInit
import ads.BannerView
import ads.Interstitial
import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import core.BaseActivity
import calculator.convertKgToLb
import calculator.convertLbToKg

class MainActivity : BaseActivity() {
  private lateinit var inter: Interstitial
  private var interShown = false

  @Composable
  override fun Content() {
    val kg = remember { mutableStateOf("") }
    val lb = remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(text = getString(R.string.app_name))
      OutlinedTextField(
        value = kg.value,
        onValueChange = { v ->
          kg.value = v.filter { it.isDigit() || it == '.' }
          lb.value = kg.value.toDoubleOrNull()?.let { String.format("%.2f", convertKgToLb(it)) } ?: ""
        },
        label = { Text("kg") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
      )
      OutlinedTextField(
        value = lb.value,
        onValueChange = { v ->
          lb.value = v.filter { it.isDigit() || it == '.' }
          kg.value = lb.value.toDoubleOrNull()?.let { String.format("%.2f", convertLbToKg(it)) } ?: ""
        },
        label = { Text("lb") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
      )
      Button(onClick = {
        if (!interShown) { interShown = true; inter.show() }
      }) { Text(getString(R.string.action_convert)) }
      BannerView(adUnit = getString(R.string.ad_banner))
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AdsInit.init(this)
    inter = Interstitial(this, getString(R.string.ad_interstitial)).also { it.load() }
  }
}

