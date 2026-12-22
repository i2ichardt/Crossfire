package com.example.sanddrain

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class FetchedWebSandArt(
  val quantized: QuantizedSandArt,
  val previewBitmap: Bitmap,
)

/**
 * Fetches a random web image matching a user search term (e.g. "craft teddy bear art")
 * from public open web image search APIs (Openverse + Wikimedia Commons fallback)
 * and converts it into a 4-color, 16-tone Sand Sieve board.
 */
object WebImageSearchService {
  private const val USER_AGENT = "CrossfireArcadeAndroid/1.0 (SandSieveWebPixelArt)"
  private const val CONNECT_TIMEOUT_MS = 8_000
  private const val READ_TIMEOUT_MS = 10_000
  private const val MAX_IMAGE_BYTES = 4 * 1024 * 1024 // 4 MB safety cap
  private const val MAX_PREVIEW_DIM = 320

  private data class ImageCandidate(
    val url: String,
    val fallbackUrl: String?,
    val title: String,
    val sourceName: String,
  )

  private val recentUrls = LinkedHashSet<String>()

  suspend fun fetchRandomSandArt(rawQuery: String): Result<FetchedWebSandArt> =
    withContext(Dispatchers.IO) {
      val query = rawQuery.trim()
      if (query.isEmpty()) {
        return@withContext Result.failure(IllegalArgumentException("Enter a search term first."))
      }

      runCatching {
        val candidates = collectCandidates(query)
        if (candidates.isEmpty()) {
          throw IllegalStateException("No web images found for \"$query\". Try a simpler phrase.")
        }

        // Prefer images we haven't pulled yet during this session
        val unseen = candidates.filterNot { it.url in recentUrls }
        val pool = (if (unseen.isNotEmpty()) unseen else {
          recentUrls.clear()
          candidates
        }).shuffled()

        var lastError: Throwable? = null
        for (candidate in pool.take(7)) {
          val bmp =
            downloadBitmap(candidate.url)
              ?: candidate.fallbackUrl?.let { downloadBitmap(it) }
          if (bmp != null) {
            recentUrls.add(candidate.url)
            if (recentUrls.size > 40) {
              val first = recentUrls.firstOrNull()
              if (first != null) recentUrls.remove(first)
            }
            val cleanTitle = cleanImageTitle(candidate.title, query)
            val (quantized, preview) =
              SandImageQuantizer.bitmapToSandArt(
                bitmap = bmp,
                title = cleanTitle,
                query = query,
                sourceName = candidate.sourceName,
              )
            if (bmp !== preview) bmp.recycle()
            return@runCatching FetchedWebSandArt(quantized = quantized, previewBitmap = preview)
          } else {
            lastError = IllegalStateException("Could not decode image from ${candidate.sourceName}")
          }
        }
        throw lastError ?: IllegalStateException("Failed to load image for \"$query\".")
      }
    }

  private fun collectCandidates(query: String): List<ImageCandidate> {
    val all = ArrayList<ImageCandidate>(32)

    // 1. Primary: Openverse public creative art & photography search
    runCatching { all.addAll(searchOpenverse(query)) }

    // 2. Fallback / supplement: Wikimedia Commons bitmap search
    if (all.size < 6) {
      runCatching { all.addAll(searchWikimediaCommons(query)) }
    }

    // 3. If a multi-word query was very specific and returned nothing, retry with core nouns
    if (all.isEmpty()) {
      val words = query.split(Regex("\\s+")).filter { it.length >= 3 }
      if (words.size >= 3) {
        val simplified = words.take(2).joinToString(" ")
        runCatching { all.addAll(searchOpenverse(simplified)) }
        if (all.size < 4) {
          runCatching { all.addAll(searchWikimediaCommons(simplified)) }
        }
      }
    }

    return all.distinctBy { it.url }
  }

  private fun searchOpenverse(query: String): List<ImageCandidate> {
    val encoded = URLEncoder.encode(query, "UTF-8")
    val endpoint =
      "https://api.openverse.org/v1/images/?q=$encoded&page_size=24&mature=false"
    val body = httpGetString(endpoint, acceptJson = true) ?: return emptyList()
    val root = JSONObject(body)
    val results = root.optJSONArray("results") ?: return emptyList()
    val out = ArrayList<ImageCandidate>(results.length())
    for (i in 0 until results.length()) {
      val item = results.optJSONObject(i) ?: continue
      val thumb = item.optString("thumbnail").trim()
      val fullUrl = item.optString("url").trim()
      val primary = if (thumb.startsWith("http")) thumb else fullUrl
      if (!primary.startsWith("http")) continue
      val title = item.optString("title").trim()
      val source = item.optString("source").trim().ifEmpty { "Openverse" }
      out.add(
        ImageCandidate(
          url = primary,
          fallbackUrl = fullUrl.takeIf { it.startsWith("http") && it != primary },
          title = title,
          sourceName = source.replaceFirstChar { it.uppercase() },
        )
      )
    }
    return out
  }

  private fun searchWikimediaCommons(query: String): List<ImageCandidate> {
    val encoded = URLEncoder.encode("$query filetype:bitmap", "UTF-8")
    val endpoint =
      "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6" +
        "&gsrsearch=$encoded&gsrlimit=24&prop=imageinfo&iiprop=url|mime&iiurlwidth=320&format=json"
    val body = httpGetString(endpoint, acceptJson = true) ?: return emptyList()
    val root = JSONObject(body)
    val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
    val keys = pages.keys()
    val out = ArrayList<ImageCandidate>(24)
    while (keys.hasNext()) {
      val key = keys.next()
      val page = pages.optJSONObject(key) ?: continue
      val infoArr = page.optJSONArray("imageinfo") ?: continue
      val info = infoArr.optJSONObject(0) ?: continue
      val mime = info.optString("mime").lowercase()
      if (mime != "image/jpeg" && mime != "image/png" && mime != "image/webp") continue
      val thumbUrl = info.optString("thumburl").trim()
      val rawUrl = info.optString("url").trim()
      val primary = if (thumbUrl.startsWith("http")) thumbUrl else rawUrl
      if (!primary.startsWith("http")) continue
      val title = page.optString("title").removePrefix("File:").substringBeforeLast('.')
      out.add(
        ImageCandidate(
          url = primary,
          fallbackUrl = rawUrl.takeIf { it.startsWith("http") && it != primary },
          title = title,
          sourceName = "Wikimedia",
        )
      )
    }
    return out
  }

  private fun httpGetString(urlStr: String, acceptJson: Boolean): String? {
    val bytes = httpGetBytes(urlStr, acceptJson = acceptJson) ?: return null
    return bytes.toString(Charsets.UTF_8)
  }

  private fun downloadBitmap(urlStr: String): Bitmap? {
    val bytes = httpGetBytes(urlStr, acceptJson = false) ?: return null
    if (bytes.isEmpty()) return null

    // Probe bounds first so large photos never OOM
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sample = 1
    while (bounds.outWidth / sample > MAX_PREVIEW_DIM * 2 && bounds.outHeight / sample > MAX_PREVIEW_DIM * 2) {
      sample *= 2
    }
    val decodeOpts =
      BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
  }

  private fun httpGetBytes(urlStr: String, acceptJson: Boolean): ByteArray? {
    var currentUrl = urlStr
    repeat(4) {
      var conn: HttpURLConnection? = null
      try {
        val url = URL(currentUrl)
        val protocol = url.protocol.lowercase()
        if (protocol != "https" && protocol != "http") return null
        conn = (url.openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          instanceFollowRedirects = true
          connectTimeout = CONNECT_TIMEOUT_MS
          readTimeout = READ_TIMEOUT_MS
          setRequestProperty("User-Agent", USER_AGENT)
          if (acceptJson) {
            setRequestProperty("Accept", "application/json")
          }
        }
        val code = conn.responseCode
        if (code in 300..399) {
          val next = conn.getHeaderField("Location") ?: return null
          currentUrl = URL(url, next).toString()
          return@repeat
        }
        if (code !in 200..299) return null
        return readBounded(conn.inputStream, MAX_IMAGE_BYTES)
      } catch (_: Throwable) {
        return null
      } finally {
        conn?.disconnect()
      }
    }
    return null
  }

  private fun readBounded(stream: InputStream, maxBytes: Int): ByteArray {
    stream.use { input ->
      val out = ByteArrayOutputStream()
      val buf = ByteArray(8192)
      var total = 0
      while (true) {
        val n = input.read(buf)
        if (n <= 0) break
        total += n
        if (total > maxBytes) {
          throw IllegalStateException("Image exceeded size cap")
        }
        out.write(buf, 0, n)
      }
      return out.toByteArray()
    }
  }

  private fun cleanImageTitle(raw: String, fallbackQuery: String): String {
    val cleaned =
      raw
        .replace('_', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
    val chosen = if (cleaned.length >= 3) cleaned else fallbackQuery
    return if (chosen.length > 42) chosen.take(39).trimEnd() + "..." else chosen
  }
}
