package com.lorenzoa2103.tecnoblocks.advanced.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyAndShopTest {
    @Test
    fun startingBalanceIsZero_andPointsConvertAt25PerTile() {
        val state = PlayerProgressState()
        assertEquals(0, state.tilesBalance)
        assertEquals(100, EconomyManager.pointsToTiles(2500))
        assertEquals(0, EconomyManager.pointsToTiles(24))
    }

    @Test
    fun purchaseValidation_blocksInsufficientFundsAndMythicItems() {
        val state = PlayerProgressState(tilesBalance = 100)
        assertEquals(PurchaseResult.InsufficientTiles, EconomyManager.purchaseSpawner(state, SpawnerId.DIGITAL_PRINTER))
        assertEquals(PurchaseResult.MythicLocked, EconomyManager.purchaseSpawner(state, SpawnerId.ROYAL_MAGMA_CLAW))
        assertEquals(PurchaseResult.AlreadyOwned, EconomyManager.purchaseSpawner(state, SpawnerId.CLASSIC_ARM))

        val rich = state.copy(tilesBalance = 500)
        val bought = EconomyManager.purchaseSpawner(rich, SpawnerId.DIGITAL_PRINTER)
        assertTrue(bought is PurchaseResult.Success)
        val updated = (bought as PurchaseResult.Success).updated
        assertEquals(320, updated.tilesBalance)
        assertTrue(SpawnerId.DIGITAL_PRINTER in updated.ownedSpawners)
        assertEquals(SpawnerId.DIGITAL_PRINTER, updated.loadout.spawner)
    }

    @Test
    fun defeatStillAwardsProportionalTiles_andLevel18VictoryUnlocksMythicSet() {
        val initial = PlayerProgressState()
        val defeat = EconomyManager.settleMatch(
            state = initial,
            score = 1250,
            isFreePlay = false,
            campaignLevel = CampaignLevels.byNumber(3),
            victory = false,
            earnedStars = 0,
        )
        assertEquals(50, defeat.scoreTiles)
        assertEquals(0, defeat.firstClearBonus)
        assertEquals(50, defeat.updatedState.tilesBalance)
        assertFalse(defeat.unlockedMythicSet)

        val win18 = EconomyManager.settleMatch(
            state = defeat.updatedState,
            score = 28000,
            isFreePlay = false,
            campaignLevel = CampaignLevels.byNumber(18),
            victory = true,
            earnedStars = 3,
        )
        assertTrue(win18.unlockedMythicSet)
        val conquered = win18.updatedState
        assertTrue(conquered.isThroneConquered)
        assertTrue(SpawnerId.ROYAL_MAGMA_CLAW in conquered.ownedSpawners)
        assertTrue(ArenaThemeId.LAVA_THRONE in conquered.ownedArenas)
        assertTrue(BlockSkinId.OBSIDIAN_MOLTEN_GOLD in conquered.ownedSkins)
        assertTrue(MusicTrackId.FURNACE_ANTHEM_152 in conquered.ownedMusic)
    }
}
