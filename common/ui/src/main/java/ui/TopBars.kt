package ui

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun TopBar(title: String) {
  CenterAlignedTopAppBar(title = { Text(title) })
}

