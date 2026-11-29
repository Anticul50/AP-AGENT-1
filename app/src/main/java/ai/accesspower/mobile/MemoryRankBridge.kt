package ai.accesspower.mobile

import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import org.json.JSONArray

object MemoryRankBridge {
 @Synchronized fun rank(context: Context, query: String, items: List<String>): List<String> = try {
  val bounded = items.takeLast(500)
  if (!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext))
  val result = JSONArray(Python.getInstance().getModule("memory_rank").callAttr("rank", query, JSONArray(bounded).toString()).toString())
  val vector = try { JSONArray(Python.getInstance().getModule("memory_vector").callAttr("rank", query, JSONArray(bounded).toString()).toString()) } catch (_: Exception) { JSONArray() } catch (_: LinkageError) { JSONArray() }
  ((0 until result.length()).mapNotNull { bounded.getOrNull(result.getInt(it)) } + (0 until vector.length()).mapNotNull { bounded.getOrNull(vector.getInt(it)) }).distinct().take(5)
 } catch (_: Exception) { emptyList() } catch (_: LinkageError) { emptyList() }
}
