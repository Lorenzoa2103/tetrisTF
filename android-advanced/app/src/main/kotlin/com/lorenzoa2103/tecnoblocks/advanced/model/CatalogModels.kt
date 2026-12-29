package com.lorenzoa2103.tecnoblocks.advanced.model

/**
 * Pure Kotlin domain models for the TecnoBlocks Arena shop, loadouts, and themes.
 */
enum class Rarity(val labelIt: String, val colorArgb: Long) {
    STARTER("BASE", 0xFF8C92A4L),
    COMMON("COMUNE", 0xFF2ED573L),
    RARE("RARO", 0xFF00B8D4L),
    EPIC("EPICO", 0xFFAB47BCL),
    MYTHIC("MITICO", 0xFFFFB300L),
}

enum class ShopCategory(val labelIt: String) {
    SPAWNER("Macchinari"),
    ARENA("Arene"),
    BLOCK_SKIN("Pezzi"),
    MUSIC("Musica"),
}

enum class BayVehicleType {
    FORKLIFT_RED,
    ROLLER_CONVEYOR,
    LASER_AGV,
    HEAVY_AGV_YELLOW,
    KILN_RAIL_CAR,
    MAGMA_CRAWLER,
}

enum class SpawnerId(
    val displayName: String,
    val description: String,
    val rarity: Rarity,
    val priceTiles: Int,
    val mythicRewardOnly: Boolean = false,
) {
    CLASSIC_ARM(
        displayName = "Braccio Pallettizzatore TF",
        description = "Braccio robotico a 2 giunti rosso TecnoFerrari con pinza articolata.",
        rarity = Rarity.STARTER,
        priceTiles = 0,
    ),
    DIGITAL_PRINTER(
        displayName = "Stampante Digitale a Rulli",
        description = "Testina inkjet CMYK con rulliera motorizzata e sbuffi di vapore animati.",
        rarity = Rarity.COMMON,
        priceTiles = 180,
    ),
    OVERHEAD_CRANE(
        displayName = "Gru a Carroponte",
        description = "Trave gialla/nera da stabilimento con carrello, cavi d'acciaio e scintille.",
        rarity = Rarity.RARE,
        priceTiles = 380,
    ),
    CYBER_TWIN_ARM(
        displayName = "Braccio Cyber-Titanio",
        description = "Articolato hi-tech in titanio con giunti ciano e laser di puntamento.",
        rarity = Rarity.RARE,
        priceTiles = 520,
    ),
    HYDRAULIC_PRESS(
        displayName = "Pressa Idraulica Vapore",
        description = "Pistone verticale corazzato con getti laterali di fumo ad alta pressione.",
        rarity = Rarity.EPIC,
        priceTiles = 850,
    ),
    ROYAL_MAGMA_CLAW(
        displayName = "Artiglio Magma & Oro",
        description = "Premio esclusivo Trono di Lava: ganascia nera e oro con braci incandescenti.",
        rarity = Rarity.MYTHIC,
        priceTiles = 0,
        mythicRewardOnly = true,
    ),
}

enum class ArenaThemeId(
    val displayName: String,
    val description: String,
    val rarity: Rarity,
    val priceTiles: Int,
    val vehicle: BayVehicleType,
    val defaultSpawner: SpawnerId,
    val mythicRewardOnly: Boolean = false,
) {
    PALLET_BAY(
        displayName = "Reparto Pallettizzazione",
        description = "Officina classica TecnoFerrari con muletto elettrico rosso.",
        rarity = Rarity.STARTER,
        priceTiles = 0,
        vehicle = BayVehicleType.FORKLIFT_RED,
        defaultSpawner = SpawnerId.CLASSIC_ARM,
    ),
    DIGITAL_PRINT_LAB(
        displayName = "Cabina Stampa UV",
        description = "Clean-room ceramica con luci UV ciano e rulliera motorizzata.",
        rarity = Rarity.COMMON,
        priceTiles = 150,
        vehicle = BayVehicleType.ROLLER_CONVEYOR,
        defaultSpawner = SpawnerId.DIGITAL_PRINTER,
    ),
    AGV_WAREHOUSE(
        displayName = "Magazzino Automatico AGV",
        description = "Corsie blu-notte con fari industriali e navetta laser TGV.",
        rarity = Rarity.RARE,
        priceTiles = 360,
        vehicle = BayVehicleType.LASER_AGV,
        defaultSpawner = SpawnerId.OVERHEAD_CRANE,
    ),
    HOLO_CELL(
        displayName = "Cella Olografica Twin",
        description = "Gabbia titanio e ambra con reticolo laser e AGV heavy-duty.",
        rarity = Rarity.RARE,
        priceTiles = 480,
        vehicle = BayVehicleType.HEAVY_AGV_YELLOW,
        defaultSpawner = SpawnerId.CYBER_TWIN_ARM,
    ),
    BLAST_FURNACE(
        displayName = "Altoforno 900°C",
        description = "Pareti refrattarie incandescenti, scintille e carrello forno.",
        rarity = Rarity.EPIC,
        priceTiles = 820,
        vehicle = BayVehicleType.KILN_RAIL_CAR,
        defaultSpawner = SpawnerId.HYDRAULIC_PRESS,
    ),
    LAVA_THRONE(
        displayName = "Trono di Lava 1200°C",
        description = "Premio esclusivo Liv. 18: fiumi di magma animati e crawler ignifugo.",
        rarity = Rarity.MYTHIC,
        priceTiles = 0,
        vehicle = BayVehicleType.MAGMA_CRAWLER,
        defaultSpawner = SpawnerId.ROYAL_MAGMA_CLAW,
        mythicRewardOnly = true,
    ),
}

enum class BlockSkinId(
    val displayName: String,
    val description: String,
    val rarity: Rarity,
    val priceTiles: Int,
    val mythicRewardOnly: Boolean = false,
) {
    CLASSIC_BEVEL(
        displayName = "Classico Industriale",
        description = "Blocchi smussati a tre toni fedeli alla versione originale.",
        rarity = Rarity.STARTER,
        priceTiles = 0,
    ),
    PORCELAIN_GLAZE(
        displayName = "Gres Porcellanato",
        description = "Piastrelle smaltate lucide con venatura diagonale effetto vetro.",
        rarity = Rarity.COMMON,
        priceTiles = 140,
    ),
    CYBER_NEON(
        displayName = "Neon AGV Cyber",
        description = "Nucleo scuro e doppio bordo luminoso ispirato alle guide laser.",
        rarity = Rarity.RARE,
        priceTiles = 340,
    ),
    RIVETED_STEEL(
        displayName = "Acciaio Bullonato",
        description = "Piastre metalliche spazzolate con quattro rivetti d'angolo.",
        rarity = Rarity.RARE,
        priceTiles = 460,
    ),
    CARBON_CRIMSON(
        displayName = "Carbonio & Cremisi",
        description = "Trama incrociata scura incorniciata da profilo anodizzato rosso TF.",
        rarity = Rarity.EPIC,
        priceTiles = 780,
    ),
    OBSIDIAN_MOLTEN_GOLD(
        displayName = "Ossidiana & Oro Fuso",
        description = "Premio esclusivo Liv. 18: pietra vulcanica con venature magma dorate.",
        rarity = Rarity.MYTHIC,
        priceTiles = 0,
        mythicRewardOnly = true,
    ),
}

enum class MusicTrackId(
    val displayName: String,
    val description: String,
    val bpm: Int,
    val rarity: Rarity,
    val priceTiles: Int,
    val mythicRewardOnly: Boolean = false,
) {
    LINE_SHIFT_132(
        displayName = "Turno di Linea",
        description = "Chiptune arcade-industriale 132 BPM originale in La minore.",
        bpm = 132,
        rarity = Rarity.STARTER,
        priceTiles = 0,
    ),
    VIVAJET_SYNTH_124(
        displayName = "VivaJet Synthwave",
        description = "Groove electro-synth pulito 124 BPM da linea stampa digitale.",
        bpm = 124,
        rarity = Rarity.COMMON,
        priceTiles = 160,
    ),
    AGV_PULSE_138(
        displayName = "Corsia AGV",
        description = "Pulse futuristico 138 BPM con basso rapido e arpeggi laser.",
        bpm = 138,
        rarity = Rarity.RARE,
        priceTiles = 400,
    ),
    HEAVY_PRESS_144(
        displayName = "Pressa Pesante",
        description = "Drive industriale serrato 144 BPM in scala frigia.",
        bpm = 144,
        rarity = Rarity.EPIC,
        priceTiles = 750,
    ),
    FURNACE_ANTHEM_152(
        displayName = "Inno della Fornace",
        description = "Premio esclusivo Liv. 18: boss theme epico 152 BPM a doppia cassa.",
        bpm = 152,
        rarity = Rarity.MYTHIC,
        priceTiles = 0,
        mythicRewardOnly = true,
    ),
}
