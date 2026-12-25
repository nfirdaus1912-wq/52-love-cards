package app.lovecards.fiftytwo

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class PackRepository(private val context: Context) {
    private val gson = Gson()
    private val cacheFile = File(context.filesDir, "packs-cache.json")

    fun cached(): RemoteCatalog = parseFile(cacheFile) ?: StarterCatalog.catalog

    suspend fun refreshRemote(): RemoteCatalog? = withContext(Dispatchers.IO) {
        val remote = fetchRemote() ?: return@withContext null
        cacheFile.writeText(gson.toJson(remote))
        remote
    }

    private fun parseFile(file: File): RemoteCatalog? {
        if (!file.exists()) return null
        return parse(file.readText())
    }

    private fun parse(raw: String): RemoteCatalog? = try {
        val catalog = gson.fromJson(raw, RemoteCatalog::class.java)
        if (catalog == null || catalog.packs.isNullOrEmpty()) null else catalog
    } catch (error: Exception) {
        Analytics.failure("catalog_parse", error)
        null
    }

    private fun fetchRemote(): RemoteCatalog? {
        val base = AppConfig.packsUrl.trim()
        if (base.isBlank()) return null
        val sep = if (base.contains("?")) "&" else "?"
        val url = "$base${sep}t=${System.currentTimeMillis()}"
        return try {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12000
                readTimeout = 12000
                requestMethod = "GET"
                instanceFollowRedirects = true
                useCaches = false
                defaultUseCaches = false
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) {
                Analytics.record("catalog_fetch", "HTTP ${conn.responseCode}")
                return null
            }
            conn.inputStream.bufferedReader().use { parse(it.readText()) }
        } catch (error: Exception) {
            Analytics.failure("catalog_fetch", error)
            null
        }
    }

    fun flatten(catalog: RemoteCatalog, custom: List<CustomCard>): List<Card> {
        val remote = catalog.packs.orEmpty().flatMap { pack ->
            val packId = pack.id as? String ?: return@flatMap emptyList()
            val packName = pack.name as? String ?: "Pack"
            pack.cards.orEmpty().mapNotNull { c ->
                val id = c.id as? String ?: return@mapNotNull null
                val text = c.text as? String ?: return@mapNotNull null
                if (id.isBlank() || text.isBlank()) return@mapNotNull null
                Card(
                    id,
                    packId,
                    packName,
                    text,
                    c.mood as? String ?: "romantic",
                    c.roundType as? String ?: "know_me",
                    c.intensity as? String ?: "light",
                    "remote",
                    c.highlight as? String,
                    c.options?.mapNotNull { it as? String }?.takeIf { it.isNotEmpty() },
                )
            }
        }
        val ours = custom.map {
            Card(it.id, "our_cards", "Our cards", it.text, it.mood, it.roundType, it.intensity, "custom")
        }
        return remote + ours
    }
}
