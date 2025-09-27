package listlite

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListLiteScreen(
  title: String,
  items: List<String>,
  onItemClick: (String) -> Unit = {},
  searchLabel: String = "Cari…",
) {
  var q by remember { mutableStateOf("") }
  val filtered = remember(q, items) { items.filter { it.contains(q, ignoreCase = true) } }

  Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text(title) }) }) { pad ->
    Content(pad, q, { q = it }, filtered, onItemClick, searchLabel)
  }
}

@Composable
private fun Content(
  pad: PaddingValues,
  q: String,
  onQChange: (String) -> Unit,
  filtered: List<String>,
  onItemClick: (String) -> Unit,
  searchLabel: String
) {
  Column(Modifier.padding(pad).fillMaxSize()) {
    OutlinedTextField(value = q, onValueChange = onQChange, label = { Text(searchLabel) }, modifier = Modifier.padding(12.dp))
    LazyColumn { items(filtered) { Text(it, Modifier.padding(16.dp).clickable { onItemClick(it) }) } }
  }
}
