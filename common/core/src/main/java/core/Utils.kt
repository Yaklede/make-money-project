package core

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent

fun shareText(activity: Activity, text: String) {
  val i = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_TEXT, text)
  }
  activity.startActivity(Intent.createChooser(i, null))
}

fun copyToClipboard(ctx: Context, label: String, text: String) {
  val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

