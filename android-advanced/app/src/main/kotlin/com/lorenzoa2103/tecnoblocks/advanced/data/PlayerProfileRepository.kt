package com.lorenzoa2103.tecnoblocks.advanced.data

import android.content.Context
import android.content.SharedPreferences
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.BlockSkinId
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevel
import com.lorenzoa2103.tecnoblocks.advanced.model.EconomyManager
import com.lorenzoa2103.tecnoblocks.advanced.model.MatchSettlement
import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerLoadout
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.model.PurchaseResult
import com.lorenzoa2103.tecnoblocks.advanced.model.SpawnerId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists player Piastrelle balance (starts at 0), unlocked shop items, equipped loadout,
 * campaign stars, high score, and audio/haptics settings using SharedPreferences.
 */
class PlayerProfileRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readProgressState())
    val state: StateFlow<PlayerProgressState> = _state.asStateFlow()

    var musicEnabled: Boolean
        get() = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MUSIC_ENABLED, value).apply()

    var sfxEnabled: Boolean
        get() = prefs.getBoolean(KEY_SFX_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SFX_ENABLED, value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, value).apply()

    var hasSeenGestureGuide: Boolean
        get() = prefs.getBoolean(KEY_HAS_SEEN_GUIDE, false)
        set(value) = prefs.edit().putBoolean(KEY_HAS_SEEN_GUIDE, value).apply()

    fun purchaseSpawner(item: SpawnerId): PurchaseResult =
        applyPurchase(EconomyManager.purchaseSpawner(_state.value, item))

    fun purchaseArena(item: ArenaThemeId): PurchaseResult =
        applyPurchase(EconomyManager.purchaseArena(_state.value, item))

    fun purchaseSkin(item: BlockSkinId): PurchaseResult =
        applyPurchase(EconomyManager.purchaseSkin(_state.value, item))

    fun purchaseMusic(item: MusicTrackId): PurchaseResult =
        applyPurchase(EconomyManager.purchaseMusic(_state.value, item))

    fun equipSpawner(item: SpawnerId) {
        updateState(EconomyManager.equipSpawner(_state.value, item))
    }

    fun equipArena(item: ArenaThemeId) {
        updateState(EconomyManager.equipArena(_state.value, item))
    }

    fun equipSkin(item: BlockSkinId) {
        updateState(EconomyManager.equipSkin(_state.value, item))
    }

    fun equipMusic(item: MusicTrackId) {
        updateState(EconomyManager.equipMusic(_state.value, item))
    }

    fun settleMatch(
        score: Int,
        isFreePlay: Boolean,
        campaignLevel: CampaignLevel?,
        victory: Boolean,
        earnedStars: Int,
    ): MatchSettlement {
        val settlement = EconomyManager.settleMatch(
            state = _state.value,
            score = score,
            isFreePlay = isFreePlay,
            campaignLevel = campaignLevel,
            victory = victory,
            earnedStars = earnedStars,
        )
        updateState(settlement.updatedState)
        return settlement
    }

    private fun applyPurchase(result: PurchaseResult): PurchaseResult {
        if (result is PurchaseResult.Success) {
            updateState(result.updated)
        }
        return result
    }

    private fun updateState(next: PlayerProgressState) {
        _state.value = next
        saveProgressState(next)
    }

    private fun readProgressState(): PlayerProgressState {
        val spawners = readEnumSet(KEY_OWNED_SPAWNERS, SpawnerId.entries, SpawnerId.CLASSIC_ARM)
        val arenas = readEnumSet(KEY_OWNED_ARENAS, ArenaThemeId.entries, ArenaThemeId.PALLET_BAY)
        val skins = readEnumSet(KEY_OWNED_SKINS, BlockSkinId.entries, BlockSkinId.CLASSIC_BEVEL)
        val music = readEnumSet(KEY_OWNED_MUSIC, MusicTrackId.entries, MusicTrackId.LINE_SHIFT_132)

        val eqSpawner = readEnum(KEY_EQ_SPAWNER, SpawnerId.entries, SpawnerId.CLASSIC_ARM)
            .takeIf { it in spawners } ?: SpawnerId.CLASSIC_ARM
        val eqArena = readEnum(KEY_EQ_ARENA, ArenaThemeId.entries, ArenaThemeId.PALLET_BAY)
            .takeIf { it in arenas } ?: ArenaThemeId.PALLET_BAY
        val eqSkin = readEnum(KEY_EQ_SKIN, BlockSkinId.entries, BlockSkinId.CLASSIC_BEVEL)
            .takeIf { it in skins } ?: BlockSkinId.CLASSIC_BEVEL
        val eqMusic = readEnum(KEY_EQ_MUSIC, MusicTrackId.entries, MusicTrackId.LINE_SHIFT_132)
            .takeIf { it in music } ?: MusicTrackId.LINE_SHIFT_132

        val starsRaw = prefs.getString(KEY_LEVEL_STARS, "") ?: ""
        val starsMap = mutableMapOf<Int, Int>()
        starsRaw.split(";").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val lvl = parts[0].toIntOrNull()
                val st = parts[1].toIntOrNull()
                if (lvl != null && st != null && st in 1..3) {
                    starsMap[lvl] = st
                }
            }
        }

        return PlayerProgressState(
            tilesBalance = prefs.getInt(KEY_TILES_BALANCE, 0).coerceAtLeast(0),
            ownedSpawners = spawners,
            ownedArenas = arenas,
            ownedSkins = skins,
            ownedMusic = music,
            loadout = PlayerLoadout(eqSpawner, eqArena, eqSkin, eqMusic),
            levelStars = starsMap,
            highScore = prefs.getInt(KEY_HIGH_SCORE, 0).coerceAtLeast(0),
            isThroneConquered = prefs.getBoolean(KEY_THRONE_CONQUERED, false),
        )
    }

    private fun saveProgressState(s: PlayerProgressState) {
        val starsSerialized = s.levelStars.entries
            .sortedBy { it.key }
            .joinToString(";") { "${it.key}:${it.value}" }

        prefs.edit()
            .putInt(KEY_TILES_BALANCE, s.tilesBalance)
            .putStringSet(KEY_OWNED_SPAWNERS, s.ownedSpawners.map { it.name }.toSet())
            .putStringSet(KEY_OWNED_ARENAS, s.ownedArenas.map { it.name }.toSet())
            .putStringSet(KEY_OWNED_SKINS, s.ownedSkins.map { it.name }.toSet())
            .putStringSet(KEY_OWNED_MUSIC, s.ownedMusic.map { it.name }.toSet())
            .putString(KEY_EQ_SPAWNER, s.loadout.spawner.name)
            .putString(KEY_EQ_ARENA, s.loadout.arena.name)
            .putString(KEY_EQ_SKIN, s.loadout.blockSkin.name)
            .putString(KEY_EQ_MUSIC, s.loadout.musicTrack.name)
            .putString(KEY_LEVEL_STARS, starsSerialized)
            .putInt(KEY_HIGH_SCORE, s.highScore)
            .putBoolean(KEY_THRONE_CONQUERED, s.isThroneConquered)
            .apply()
    }

    private fun <E : Enum<E>> readEnumSet(key: String, values: List<E>, starter: E): Set<E> {
        val raw = prefs.getStringSet(key, null) ?: return setOf(starter)
        val parsed = raw.mapNotNull { name -> values.firstOrNull { it.name == name } }.toMutableSet()
        parsed.add(starter)
        return parsed
    }

    private fun <E : Enum<E>> readEnum(key: String, values: List<E>, default: E): E {
        val name = prefs.getString(key, null) ?: return default
        return values.firstOrNull { it.name == name } ?: default
    }

    companion object {
        private const val PREFS_NAME = "tecnoblocks_arena_prefs"
        private const val KEY_TILES_BALANCE = "tiles_balance"
        private const val KEY_OWNED_SPAWNERS = "owned_spawners"
        private const val KEY_OWNED_ARENAS = "owned_arenas"
        private const val KEY_OWNED_SKINS = "owned_skins"
        private const val KEY_OWNED_MUSIC = "owned_music"
        private const val KEY_EQ_SPAWNER = "eq_spawner"
        private const val KEY_EQ_ARENA = "eq_arena"
        private const val KEY_EQ_SKIN = "eq_skin"
        private const val KEY_EQ_MUSIC = "eq_music"
        private const val KEY_LEVEL_STARS = "level_stars"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_THRONE_CONQUERED = "throne_conquered"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_SFX_ENABLED = "sfx_enabled"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_HAS_SEEN_GUIDE = "has_seen_gesture_guide"
    }
}
