package core

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

abstract class BaseActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent { AppScaffold { Content() } }
  }
  @Composable abstract fun Content()
}

@Composable
fun AppScaffold(content: @Composable () -> Unit) {
  MaterialTheme { content() }
}

