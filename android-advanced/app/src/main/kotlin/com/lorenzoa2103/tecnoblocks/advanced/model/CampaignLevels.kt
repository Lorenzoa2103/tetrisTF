package com.lorenzoa2103.tecnoblocks.advanced.model

/**
 * Full 18-level "Scalata al Trono" campaign across 6 Industrial Arenas (3 levels each),
 * escalating from the classic palletization bay to the 1200°C Lava Throne boss.
 */
data class CampaignLevel(
    val number: Int,
    val arenaIndex: Int, // 1..6
    val title: String,
    val subtitle: String,
    val arenaTheme: ArenaThemeId,
    val spawner: SpawnerId,
    val initialGravityMultiplier: Double,
    val garbageRows: Int,
    val garbageSeed: Int,
    val targetLines: Int,
    val targetScore: Int,
    val minMultiLineClears: Int = 0,
    val timeLimitSeconds: Int? = null,
    val star2Score: Int,
    val star3Score: Int,
    val firstClearBonusTiles: Int,
) {
    fun evaluateStars(score: Int): Int = when {
        score >= star3Score -> 3
        score >= star2Score -> 2
        else -> 1
    }

    fun objectiveSummary(): String {
        val parts = mutableListOf<String>()
        if (targetLines > 0) parts.add("$targetLines righe")
        if (targetScore > 0) parts.add("$targetScore pt")
        if (minMultiLineClears > 0) parts.add("$minMultiLineClears doppie+")
        if (timeLimitSeconds != null) parts.add("${timeLimitSeconds}s")
        return parts.joinToString(" · ")
    }
}

object CampaignLevels {
    const val TOTAL_LEVELS = 18
    const val ARENA_COUNT = 6

    val ALL: List<CampaignLevel> = listOf(
        // ARENA 1 — Reparto Pallettizzazione (Classic Arm + Red Forklift)
        CampaignLevel(1, 1, "Avvio Turno", "Primi bancali in linea", ArenaThemeId.PALLET_BAY, SpawnerId.CLASSIC_ARM, 0.90, 0, 101, 6, 400, star2Score = 1000, star3Score = 1800, firstClearBonusTiles = 60),
        CampaignLevel(2, 1, "Ritmo Regolare", "Velocità crescente", ArenaThemeId.PALLET_BAY, SpawnerId.CLASSIC_ARM, 1.00, 0, 102, 10, 1000, star2Score = 2000, star3Score = 3400, firstClearBonusTiles = 75),
        CampaignLevel(3, 1, "Collaudo Reparto", "Doppio carico richiesto", ArenaThemeId.PALLET_BAY, SpawnerId.CLASSIC_ARM, 1.10, 0, 103, 12, 1600, minMultiLineClears = 1, star2Score = 3000, star3Score = 4800, firstClearBonusTiles = 100),

        // ARENA 2 — Cabina Stampa Digitale UV (Digital Printer Rollers + Steam)
        CampaignLevel(4, 2, "Stampa Test", "Rulli UV in funzione", ArenaThemeId.DIGITAL_PRINT_LAB, SpawnerId.DIGITAL_PRINTER, 1.15, 0, 201, 12, 2000, star2Score = 3400, star3Score = 5400, firstClearBonusTiles = 110),
        CampaignLevel(5, 2, "Lotto Ceramico", "Almeno 2 doppie+", ArenaThemeId.DIGITAL_PRINT_LAB, SpawnerId.DIGITAL_PRINTER, 1.25, 0, 202, 14, 2800, minMultiLineClears = 2, star2Score = 4400, star3Score = 6800, firstClearBonusTiles = 130),
        CampaignLevel(6, 2, "Picco VivaJet", "Corsa contro il tempo", ArenaThemeId.DIGITAL_PRINT_LAB, SpawnerId.DIGITAL_PRINTER, 1.32, 0, 203, 16, 3600, minMultiLineClears = 2, timeLimitSeconds = 180, star2Score = 5600, star3Score = 8200, firstClearBonusTiles = 160),

        // ARENA 3 — Magazzino Automatico AGV (Overhead Crane + Laser AGV)
        CampaignLevel(7, 3, "Scaffale Alto", "Primi scarti da sgomberare", ArenaThemeId.AGV_WAREHOUSE, SpawnerId.OVERHEAD_CRANE, 1.35, 2, 301, 14, 3400, star2Score = 5400, star3Score = 7800, firstClearBonusTiles = 170),
        CampaignLevel(8, 3, "Corsia Notturna", "Carroponte a pieno carico", ArenaThemeId.AGV_WAREHOUSE, SpawnerId.OVERHEAD_CRANE, 1.45, 2, 302, 16, 4400, minMultiLineClears = 2, star2Score = 6600, star3Score = 9500, firstClearBonusTiles = 190),
        CampaignLevel(9, 3, "Spedizione Lampo", "Tempo limite 170s", ArenaThemeId.AGV_WAREHOUSE, SpawnerId.OVERHEAD_CRANE, 1.52, 3, 303, 18, 5600, minMultiLineClears = 2, timeLimitSeconds = 170, star2Score = 8000, star3Score = 11500, firstClearBonusTiles = 220),

        // ARENA 4 — Cella Olografica Twin-Arm (Cyber Titanium Arm + Heavy AGV)
        CampaignLevel(10, 4, "Allineamento Laser", "Precisione ad alta velocità", ArenaThemeId.HOLO_CELL, SpawnerId.CYBER_TWIN_ARM, 1.60, 3, 401, 16, 6000, star2Score = 8600, star3Score = 12200, firstClearBonusTiles = 230),
        CampaignLevel(11, 4, "Ciclo Twin-Arm", "Catena combo attiva", ArenaThemeId.HOLO_CELL, SpawnerId.CYBER_TWIN_ARM, 1.70, 3, 402, 18, 7600, minMultiLineClears = 3, star2Score = 10800, star3Score = 15000, firstClearBonusTiles = 250),
        CampaignLevel(12, 4, "Overclock Cella", "Sfida a tempo serrato", ArenaThemeId.HOLO_CELL, SpawnerId.CYBER_TWIN_ARM, 1.78, 3, 403, 20, 9200, minMultiLineClears = 3, timeLimitSeconds = 165, star2Score = 13000, star3Score = 18000, firstClearBonusTiles = 280),

        // ARENA 5 — Altoforno Refrattario 900°C (Hydraulic Press + Kiln Rail Car)
        CampaignLevel(13, 5, "Camera Calda", "4 righe di scarto ceramico", ArenaThemeId.BLAST_FURNACE, SpawnerId.HYDRAULIC_PRESS, 1.85, 4, 501, 18, 9500, star2Score = 13200, star3Score = 18000, firstClearBonusTiles = 290),
        CampaignLevel(14, 5, "Pressione Critica", "Combo e vapore continuo", ArenaThemeId.BLAST_FURNACE, SpawnerId.HYDRAULIC_PRESS, 1.95, 4, 502, 20, 11800, minMultiLineClears = 3, star2Score = 16000, star3Score = 22000, firstClearBonusTiles = 310),
        CampaignLevel(15, 5, "Colata Pilota", "5 righe sfalsate · 160s", ArenaThemeId.BLAST_FURNACE, SpawnerId.HYDRAULIC_PRESS, 2.05, 5, 503, 22, 14000, minMultiLineClears = 3, timeLimitSeconds = 160, star2Score = 18500, star3Score = 25000, firstClearBonusTiles = 340),

        // ARENA 6 — Il Trono di Lava 1200°C (Royal Magma Claw + Magma Crawler)
        CampaignLevel(16, 6, "Soglia Magmatica", "Benvenuto nella lava", ArenaThemeId.LAVA_THRONE, SpawnerId.ROYAL_MAGMA_CLAW, 2.15, 5, 601, 20, 15000, minMultiLineClears = 3, star2Score = 20000, star3Score = 27000, firstClearBonusTiles = 350),
        CampaignLevel(17, 6, "Guardia della Fornace", "Velocità estrema", ArenaThemeId.LAVA_THRONE, SpawnerId.ROYAL_MAGMA_CLAW, 2.25, 5, 602, 22, 17500, minMultiLineClears = 4, star2Score = 23500, star3Score = 31000, firstClearBonusTiles = 370),
        CampaignLevel(18, 6, "Il Trono di Lava", "BOSS FINALE · Set Mitico!", ArenaThemeId.LAVA_THRONE, SpawnerId.ROYAL_MAGMA_CLAW, 2.35, 6, 603, 24, 20000, minMultiLineClears = 4, timeLimitSeconds = 180, star2Score = 27000, star3Score = 36000, firstClearBonusTiles = 400),
    )

    fun byNumber(levelNumber: Int): CampaignLevel =
        ALL.firstOrNull { it.number == levelNumber } ?: ALL.first()

    fun levelsForArena(arenaIndex: Int): List<CampaignLevel> =
        ALL.filter { it.arenaIndex == arenaIndex }

    fun arenaThemeForIndex(arenaIndex: Int): ArenaThemeId =
        when (arenaIndex) {
            1 -> ArenaThemeId.PALLET_BAY
            2 -> ArenaThemeId.DIGITAL_PRINT_LAB
            3 -> ArenaThemeId.AGV_WAREHOUSE
            4 -> ArenaThemeId.HOLO_CELL
            5 -> ArenaThemeId.BLAST_FURNACE
            else -> ArenaThemeId.LAVA_THRONE
        }
}
