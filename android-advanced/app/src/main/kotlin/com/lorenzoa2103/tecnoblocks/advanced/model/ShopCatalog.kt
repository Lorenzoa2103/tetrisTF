package com.lorenzoa2103.tecnoblocks.advanced.model

/**
 * Pure Kotlin shop & player progression economy manager.
 * Currency: "Piastrelle Digitali TF" (starts at 0, 1 tile per 25 match points).
 */
data class PlayerLoadout(
    val spawner: SpawnerId = SpawnerId.CLASSIC_ARM,
    val arena: ArenaThemeId = ArenaThemeId.PALLET_BAY,
    val blockSkin: BlockSkinId = BlockSkinId.CLASSIC_BEVEL,
    val musicTrack: MusicTrackId = MusicTrackId.LINE_SHIFT_132,
)

data class PlayerProgressState(
    val tilesBalance: Int = 0,
    val ownedSpawners: Set<SpawnerId> = setOf(SpawnerId.CLASSIC_ARM),
    val ownedArenas: Set<ArenaThemeId> = setOf(ArenaThemeId.PALLET_BAY),
    val ownedSkins: Set<BlockSkinId> = setOf(BlockSkinId.CLASSIC_BEVEL),
    val ownedMusic: Set<MusicTrackId> = setOf(MusicTrackId.LINE_SHIFT_132),
    val loadout: PlayerLoadout = PlayerLoadout(),
    val levelStars: Map<Int, Int> = emptyMap(),
    val highScore: Int = 0,
    val isThroneConquered: Boolean = false,
) {
    val totalStars: Int get() = levelStars.values.sum()
    val maxPossibleStars: Int get() = CampaignLevels.ALL.size * 3

    fun isLevelUnlocked(levelNumber: Int): Boolean =
        levelNumber <= 1 || (levelStars[levelNumber - 1] ?: 0) >= 1

    fun highestUnlockedLevel(): Int {
        for (n in 1..CampaignLevels.ALL.size) {
            if ((levelStars[n] ?: 0) == 0) return n
        }
        return CampaignLevels.ALL.size
    }

    fun starsForLevel(levelNumber: Int): Int = levelStars[levelNumber] ?: 0
}

sealed class PurchaseResult {
    data class Success(val updated: PlayerProgressState) : PurchaseResult()
    data object AlreadyOwned : PurchaseResult()
    data object MythicLocked : PurchaseResult()
    data object InsufficientTiles : PurchaseResult()
}

data class MatchSettlement(
    val updatedState: PlayerProgressState,
    val scoreTiles: Int,
    val firstClearBonus: Int,
    val starBonus: Int,
    val totalTilesEarned: Int,
    val isNewHighScore: Boolean,
    val unlockedMythicSet: Boolean,
)

object EconomyManager {
    const val POINTS_PER_TILE = 25
    const val BONUS_PER_NEW_STAR = 20

    fun pointsToTiles(score: Int): Int = score.coerceAtLeast(0) / POINTS_PER_TILE

    fun purchaseSpawner(state: PlayerProgressState, item: SpawnerId): PurchaseResult {
        if (item in state.ownedSpawners) return PurchaseResult.AlreadyOwned
        if (item.mythicRewardOnly) return PurchaseResult.MythicLocked
        if (state.tilesBalance < item.priceTiles) return PurchaseResult.InsufficientTiles
        return PurchaseResult.Success(
            state.copy(
                tilesBalance = state.tilesBalance - item.priceTiles,
                ownedSpawners = state.ownedSpawners + item,
                loadout = state.loadout.copy(spawner = item),
            ),
        )
    }

    fun purchaseArena(state: PlayerProgressState, item: ArenaThemeId): PurchaseResult {
        if (item in state.ownedArenas) return PurchaseResult.AlreadyOwned
        if (item.mythicRewardOnly) return PurchaseResult.MythicLocked
        if (state.tilesBalance < item.priceTiles) return PurchaseResult.InsufficientTiles
        return PurchaseResult.Success(
            state.copy(
                tilesBalance = state.tilesBalance - item.priceTiles,
                ownedArenas = state.ownedArenas + item,
                loadout = state.loadout.copy(arena = item),
            ),
        )
    }

    fun purchaseSkin(state: PlayerProgressState, item: BlockSkinId): PurchaseResult {
        if (item in state.ownedSkins) return PurchaseResult.AlreadyOwned
        if (item.mythicRewardOnly) return PurchaseResult.MythicLocked
        if (state.tilesBalance < item.priceTiles) return PurchaseResult.InsufficientTiles
        return PurchaseResult.Success(
            state.copy(
                tilesBalance = state.tilesBalance - item.priceTiles,
                ownedSkins = state.ownedSkins + item,
                loadout = state.loadout.copy(blockSkin = item),
            ),
        )
    }

    fun purchaseMusic(state: PlayerProgressState, item: MusicTrackId): PurchaseResult {
        if (item in state.ownedMusic) return PurchaseResult.AlreadyOwned
        if (item.mythicRewardOnly) return PurchaseResult.MythicLocked
        if (state.tilesBalance < item.priceTiles) return PurchaseResult.InsufficientTiles
        return PurchaseResult.Success(
            state.copy(
                tilesBalance = state.tilesBalance - item.priceTiles,
                ownedMusic = state.ownedMusic + item,
                loadout = state.loadout.copy(musicTrack = item),
            ),
        )
    }

    fun equipSpawner(state: PlayerProgressState, item: SpawnerId): PlayerProgressState =
        if (item in state.ownedSpawners) state.copy(loadout = state.loadout.copy(spawner = item)) else state

    fun equipArena(state: PlayerProgressState, item: ArenaThemeId): PlayerProgressState =
        if (item in state.ownedArenas) state.copy(loadout = state.loadout.copy(arena = item)) else state

    fun equipSkin(state: PlayerProgressState, item: BlockSkinId): PlayerProgressState =
        if (item in state.ownedSkins) state.copy(loadout = state.loadout.copy(blockSkin = item)) else state

    fun equipMusic(state: PlayerProgressState, item: MusicTrackId): PlayerProgressState =
        if (item in state.ownedMusic) state.copy(loadout = state.loadout.copy(musicTrack = item)) else state

    /**
     * Settles end-of-match rewards for both Free Play and Campaign (including defeats!).
     * Beating Level 18 automatically unlocks the exclusive 4-piece Mythic set.
     */
    fun settleMatch(
        state: PlayerProgressState,
        score: Int,
        isFreePlay: Boolean,
        campaignLevel: CampaignLevel?,
        victory: Boolean,
        earnedStars: Int,
    ): MatchSettlement {
        val scoreTiles = pointsToTiles(score)
        val isNewHighScore = isFreePlay && score > state.highScore
        val nextHighScore = if (score > state.highScore) score else state.highScore

        var firstClearBonus = 0
        var starBonus = 0
        var nextStars = state.levelStars
        var nextSpawners = state.ownedSpawners
        var nextArenas = state.ownedArenas
        var nextSkins = state.ownedSkins
        var nextMusic = state.ownedMusic
        var nextConquered = state.isThroneConquered
        var unlockedMythic = false

        if (campaignLevel != null && victory && earnedStars >= 1) {
            val prevStars = state.levelStars[campaignLevel.number] ?: 0
            if (prevStars == 0) {
                firstClearBonus = campaignLevel.firstClearBonusTiles
            }
            val newlyEarnedStars = (earnedStars - prevStars).coerceAtLeast(0)
            starBonus = newlyEarnedStars * BONUS_PER_NEW_STAR
            val updatedMap = state.levelStars.toMutableMap()
            if (earnedStars > prevStars) {
                updatedMap[campaignLevel.number] = earnedStars
            }
            nextStars = updatedMap

            if (campaignLevel.number == CampaignLevels.TOTAL_LEVELS && !state.isThroneConquered) {
                nextConquered = true
                unlockedMythic = true
                nextSpawners = nextSpawners + SpawnerId.ROYAL_MAGMA_CLAW
                nextArenas = nextArenas + ArenaThemeId.LAVA_THRONE
                nextSkins = nextSkins + BlockSkinId.OBSIDIAN_MOLTEN_GOLD
                nextMusic = nextMusic + MusicTrackId.FURNACE_ANTHEM_152
            }
        }

        val totalTiles = scoreTiles + firstClearBonus + starBonus
        val updatedState = state.copy(
            tilesBalance = state.tilesBalance + totalTiles,
            ownedSpawners = nextSpawners,
            ownedArenas = nextArenas,
            ownedSkins = nextSkins,
            ownedMusic = nextMusic,
            levelStars = nextStars,
            highScore = nextHighScore,
            isThroneConquered = nextConquered,
        )

        return MatchSettlement(
            updatedState = updatedState,
            scoreTiles = scoreTiles,
            firstClearBonus = firstClearBonus,
            starBonus = starBonus,
            totalTilesEarned = totalTiles,
            isNewHighScore = isNewHighScore,
            unlockedMythicSet = unlockedMythic,
        )
    }
}
