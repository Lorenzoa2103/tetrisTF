package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lorenzoa2103.tecnoblocks.advanced.audio.ArenaSoundManager
import com.lorenzoa2103.tecnoblocks.advanced.data.PlayerProfileRepository
import com.lorenzoa2103.tecnoblocks.advanced.engine.GameMode
import com.lorenzoa2103.tecnoblocks.advanced.model.CampaignLevels
import com.lorenzoa2103.tecnoblocks.advanced.model.PurchaseResult
import com.lorenzoa2103.tecnoblocks.advanced.model.ShopCategory
import kotlinx.coroutines.launch

@Composable
fun ArenaAppRoot(
    onExitApp: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val repo = remember { PlayerProfileRepository(context) }
    val progress by repo.state.collectAsState()

    var musicEnabled by remember { mutableStateOf(repo.musicEnabled) }
    var sfxEnabled by remember { mutableStateOf(repo.sfxEnabled) }
    var hapticsEnabled by remember { mutableStateOf(repo.hapticsEnabled) }
    val pagerState = rememberPagerState(initialPage = LobbyTab.HOME.pageIndex, pageCount = { 3 })
    var shopCategory by remember { mutableStateOf(ShopCategory.SPAWNER) }
    var activeGameMode by remember { mutableStateOf<GameMode?>(null) }
    var showHomeSettings by remember { mutableStateOf(false) }

    val soundManager = remember(context) {
        ArenaSoundManager(
            context = context,
            initialTrack = repo.state.value.loadout.musicTrack,
            initialMusicEnabled = repo.musicEnabled,
            initialSfxEnabled = repo.sfxEnabled,
        )
    }

    val exitCleanly: () -> Unit = {
        soundManager.release()
        onExitApp()
    }

    DisposableEffect(lifecycleOwner, soundManager) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> soundManager.onAppBackground()
                Lifecycle.Event.ON_RESUME -> soundManager.onAppForeground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            soundManager.release()
        }
    }

    val gameMode = activeGameMode
    if (gameMode != null) {
        ArenaGameScreen(
            mode = gameMode,
            progress = progress,
            soundManager = soundManager,
            hasSeenGestureGuide = repo.hasSeenGestureGuide,
            musicEnabled = musicEnabled,
            sfxEnabled = sfxEnabled,
            hapticsEnabled = hapticsEnabled,
            onMarkGestureGuideSeen = { repo.hasSeenGestureGuide = true },
            onToggleMusic = {
                musicEnabled = it
                repo.musicEnabled = it
                soundManager.setMusicEnabled(it)
            },
            onToggleSfx = {
                sfxEnabled = it
                repo.sfxEnabled = it
                soundManager.setSfxEnabled(it)
            },
            onToggleHaptics = {
                hapticsEnabled = it
                repo.hapticsEnabled = it
            },
            onEquipMusic = {
                repo.equipMusic(it)
                soundManager.selectTrack(it)
            },
            onEquipSkin = { repo.equipSkin(it) },
            onEquipSpawner = { repo.equipSpawner(it) },
            onEquipArena = { repo.equipArena(it) },
            onSettleMatch = { score, isFreePlay, lvl, victory, stars ->
                repo.settleMatch(score, isFreePlay, lvl, victory, stars)
            },
            onNextLevel = { nextLvl -> activeGameMode = GameMode.Campaign(nextLvl) },
            onReturnHome = {
                activeGameMode = null
                soundManager.setComboIntensity(0)
                soundManager.setDucked(true)
            },
            onExitApp = exitCleanly,
        )
    } else {
        soundManager.setDucked(true)
        soundManager.setComboIntensity(0)
        ClashLobbyShell(
            pagerState = pagerState,
            onSelectTab = { tab ->
                scope.launch { pagerState.animateScrollToPage(tab.pageIndex) }
            },
            progress = progress,
            onOpenSettings = { showHomeSettings = true },
        ) { page, innerPadding ->
            when (LobbyTab.fromPage(page)) {
                LobbyTab.SHOP -> ShopScreen(
                    contentPadding = innerPadding,
                    progress = progress,
                    selectedCategory = shopCategory,
                    onSelectCategory = { shopCategory = it },
                    onBuySpawner = {
                        if (repo.purchaseSpawner(it) is PurchaseResult.Success) soundManager.playPurchase()
                    },
                    onEquipSpawner = { repo.equipSpawner(it) },
                    onBuyArena = {
                        if (repo.purchaseArena(it) is PurchaseResult.Success) soundManager.playPurchase()
                    },
                    onEquipArena = { repo.equipArena(it) },
                    onBuySkin = {
                        if (repo.purchaseSkin(it) is PurchaseResult.Success) soundManager.playPurchase()
                    },
                    onEquipSkin = { repo.equipSkin(it) },
                    onBuyMusic = {
                        if (repo.purchaseMusic(it) is PurchaseResult.Success) {
                            soundManager.playPurchase()
                            soundManager.selectTrack(it)
                        }
                    },
                    onEquipMusic = {
                        repo.equipMusic(it)
                        soundManager.selectTrack(it)
                    },
                    onPreviewMusic = { soundManager.selectTrack(it) },
                )

                LobbyTab.HOME -> HomeArenaScreen(
                    contentPadding = innerPadding,
                    progress = progress,
                    onPlayFreePlay = {
                        soundManager.setDucked(false)
                        activeGameMode = GameMode.FreePlay
                    },
                    onContinueClimb = { levelNumber ->
                        soundManager.setDucked(false)
                        activeGameMode = GameMode.Campaign(CampaignLevels.byNumber(levelNumber))
                    },
                    onOpenShopCategory = { cat ->
                        shopCategory = cat
                        scope.launch { pagerState.animateScrollToPage(LobbyTab.SHOP.pageIndex) }
                    },
                )

                LobbyTab.CLIMB -> ThroneClimbScreen(
                    contentPadding = innerPadding,
                    progress = progress,
                    onPlayLevel = { level ->
                        soundManager.setDucked(false)
                        activeGameMode = GameMode.Campaign(level)
                    },
                )
            }
        }

        if (showHomeSettings) {
            SettingsLoadoutOverlay(
                isInGame = false,
                isCampaignMatch = false,
                progress = progress,
                musicEnabled = musicEnabled,
                sfxEnabled = sfxEnabled,
                hapticsEnabled = hapticsEnabled,
                onToggleMusic = {
                    musicEnabled = it
                    repo.musicEnabled = it
                    soundManager.setMusicEnabled(it)
                },
                onToggleSfx = {
                    sfxEnabled = it
                    repo.sfxEnabled = it
                    soundManager.setSfxEnabled(it)
                },
                onToggleHaptics = {
                    hapticsEnabled = it
                    repo.hapticsEnabled = it
                },
                onEquipMusic = {
                    repo.equipMusic(it)
                    soundManager.selectTrack(it)
                },
                onEquipSkin = { repo.equipSkin(it) },
                onEquipSpawner = { repo.equipSpawner(it) },
                onEquipArena = { repo.equipArena(it) },
                onPrimaryAction = { showHomeSettings = false },
                onExitApp = exitCleanly,
            )
        }
    }
}
