package tracker

import android.content.Context

class TrackerRepo(private val ctx: Context) {
  private val prefs = ctx.getSharedPreferences("t", Context.MODE_PRIVATE)

  fun add(entry: String) {
    val list = getAll().toMutableList(); list.add(0, entry)
    prefs.edit().putString("list", list.joinToString("\n")).apply()
  }

  fun getAll(): List<String> = prefs.getString("list", "")!!.lines().filter { it.isNotBlank() }
}

