package app.lovecards.fiftytwo

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore by preferencesDataStore("fiftytwo")

class LocalStore(private val context: Context) {
    private val gson = Gson()
    private val nameA = stringPreferencesKey("name_a")
    private val nameB = stringPreferencesKey("name_b")
    private val used = stringSetPreferencesKey("used_ids")
    private val custom = stringPreferencesKey("custom_json")
    private val subscribed = booleanPreferencesKey("subscribed")
    private val premium = booleanPreferencesKey("premium")
    private val adsRemovedKey = booleanPreferencesKey("ads_removed")
    private val favoritesKey = stringSetPreferencesKey("favorite_ids")
    private val unlocksKey = stringPreferencesKey("pack_unlocks")

    private val seenOnboard = booleanPreferencesKey("seen_onboard")
    private val seenGuide = booleanPreferencesKey("seen_play_guide")
    private val seenPaywallKey = booleanPreferencesKey("seen_paywall")
    private val museGenderKey = stringPreferencesKey("muse_gender")
    private val completedGamesKey = intPreferencesKey("completed_games")
    private val lastReviewPromptKey = longPreferencesKey("last_review_prompt_at")

    suspend fun names(): Pair<String, String> {
        val p = context.dataStore.data.first()
        return (p[nameA] ?: "") to (p[nameB] ?: "")
    }

    suspend fun saveNames(a: String, b: String) {
        context.dataStore.edit {
            it[nameA] = a
            it[nameB] = b
        }
    }

    suspend fun usedIds(): Set<String> =
        context.dataStore.data.map { it[used] ?: emptySet() }.first()

    suspend fun addUsed(id: String) {
        context.dataStore.edit { it[used] = (it[used] ?: emptySet()) + id }
    }

    suspend fun clearUsed() {
        context.dataStore.edit { it.remove(used) }
    }

    suspend fun completedGames(): Int =
        context.dataStore.data.first()[completedGamesKey] ?: 0

    suspend fun incrementCompletedGames(): Int {
        var next = 1
        context.dataStore.edit {
            next = (it[completedGamesKey] ?: 0) + 1
            it[completedGamesKey] = next
        }
        return next
    }

    suspend fun lastReviewPromptAt(): Long =
        context.dataStore.data.first()[lastReviewPromptKey] ?: 0L

    suspend fun setLastReviewPromptAt(timestampMs: Long) {
        context.dataStore.edit { it[lastReviewPromptKey] = timestampMs }
    }

    suspend fun customCards(): List<CustomCard> {
        val raw = context.dataStore.data.first()[custom] ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        val type = object : TypeToken<List<CustomCard>>() {}.type
        return try {
            gson.fromJson<List<CustomCard?>?>(raw, type).orEmpty().mapNotNull { it.safeCustom() }
        } catch (error: Exception) {
            Analytics.failure("custom_cards", error)
            emptyList()
        }
    }

    suspend fun saveCustom(list: List<CustomCard>) {
        context.dataStore.edit { it[custom] = gson.toJson(list) }
    }

    suspend fun addCustom(card: CustomCard) {
        saveCustom(customCards() + card)
    }

    suspend fun deleteCustom(id: String) {
        saveCustom(customCards().filterNot { it.id == id })
    }

    suspend fun isPremium(): Boolean {
        val p = context.dataStore.data.first()
        return p[premium] ?: p[subscribed] ?: false
    }

    suspend fun setPremium(value: Boolean) {
        context.dataStore.edit {
            it[premium] = value
            it[subscribed] = value
        }
    }

    suspend fun adsRemoved(): Boolean {
        val p = context.dataStore.data.first()
        return (p[adsRemovedKey] ?: false) || (p[premium] ?: p[subscribed] ?: false)
    }

    suspend fun setAdsRemoved(value: Boolean) {
        context.dataStore.edit { it[adsRemovedKey] = value }
    }

    suspend fun favorites(): Set<String> =
        context.dataStore.data.first()[favoritesKey] ?: emptySet()

    suspend fun setFavorites(ids: Set<String>) {
        context.dataStore.edit { it[favoritesKey] = ids }
    }

    suspend fun packUnlocks(): Map<String, Long> {
        val raw = context.dataStore.data.first()[unlocksKey].orEmpty()
        if (raw.isBlank()) return emptyMap()
        return raw.split(",").mapNotNull { part ->
            val bits = part.split("=")
            if (bits.size != 2) null else bits[1].toLongOrNull()?.let { bits[0] to it }
        }.toMap()
    }

    suspend fun setPackUnlock(id: String, until: Long) {
        val next = packUnlocks().filterValues { it > System.currentTimeMillis() } + (id to until)
        val raw = next.entries.joinToString(",") { "${it.key}=${it.value}" }
        context.dataStore.edit { it[unlocksKey] = raw }
    }

    fun newCustomId() = "custom-${UUID.randomUUID()}"

    private fun CustomCard?.safeCustom(): CustomCard? {
        val card = this ?: return null
        val id = card.id as? String ?: return null
        val text = card.text as? String ?: return null
        if (id.isBlank() || text.isBlank()) return null
        return card.copy(
            id = id,
            text = text,
            packId = card.packId as? String ?: "our_cards",
            mood = card.mood as? String ?: "romantic",
            roundType = card.roundType as? String ?: "know_me",
            intensity = card.intensity as? String ?: "light",
        )
    }

    suspend fun seenOnboarding(): Boolean =
        context.dataStore.data.map { it[seenOnboard] ?: false }.first()

    suspend fun setSeenOnboarding() {
        context.dataStore.edit { it[seenOnboard] = true }
    }

    suspend fun seenPlayGuide(): Boolean =
        context.dataStore.data.map { it[seenGuide] ?: false }.first()

    suspend fun setSeenPlayGuide() {
        context.dataStore.edit { it[seenGuide] = true }
    }

    suspend fun seenPaywall(): Boolean =
        context.dataStore.data.map { it[seenPaywallKey] ?: false }.first()

    suspend fun setSeenPaywall() {
        context.dataStore.edit { it[seenPaywallKey] = true }
    }

    suspend fun museGender(): String =
        context.dataStore.data.first()[museGenderKey] ?: "female"

    suspend fun setMuseGender(value: String) {
        context.dataStore.edit { it[museGenderKey] = if (value.equals("male", true)) "male" else "female" }
    }

    suspend fun clearPersonalData() {
        context.dataStore.edit {
            it.remove(nameA)
            it.remove(nameB)
            it.remove(used)
            it.remove(custom)
            it.remove(museGenderKey)
        }
    }
}
