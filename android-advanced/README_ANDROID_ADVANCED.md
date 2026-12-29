# TecnoBlocks Arena (`android-advanced`)

Edizione avanzata stile *Clash Royale* di [`Lorenzoa2103/tetrisTF`](https://github.com/Lorenzoa2103/tetrisTF) sul branch separato **`android-advanced`**, che convive con la versione classica in `android/` (package ID separati, installabili entrambi sullo stesso smartphone).

- **Nome App**: TecnoBlocks Arena
- **Package / Application ID**: `com.lorenzoa2103.tecnoblocks.advanced`
- **Min SDK**: 24 (Android 7.0) · **Target / Compile SDK**: 36
- **Download diretto APK di test**: `android-advanced/TecnoBlocks-Arena-test.apk`

---

## Caratteristiche principali
- **Lobby a 3 tab stile Clash Royale**: `SHOP` | `GIOCA` (anteprima live dell'arena e del macchinario equipaggiati) | `SCALATA AL TRONO`
- **Scalata al Trono — 18 livelli in 6 Arene industriali**:
  1. *Reparto Pallettizzazione* (Liv. 1–3) — Braccio Pallettizzatore TF + Muletto rosso
  2. *Cabina Stampa Digitale UV* (Liv. 4–6) — Stampante a rulli CMYK con sbuffi di vapore + Rulliera motorizzata
  3. *Magazzino Automatico AGV* (Liv. 7–9) — Gru a carroponte con cavi e scintille + Navetta laser AGV
  4. *Cella Olografica Twin* (Liv. 10–12) — Braccio Cyber-Titanio laser + AGV heavy-duty giallo
  5. *Altoforno 900°C* (Liv. 13–15) — Pressa idraulica con getti di fumo + Carrello forno
  6. *Trono di Lava 1200°C* (Liv. 16–18) — Lava animata, lapilli, Artiglio Magma & Oro + Magma Crawler
- **Set Mitico esclusivo "Signore della Fornace"**: sbloccabile gratis solo battendo il **Livello 18** (4 oggetti non acquistabili nello Shop + Badge Corona sulla Home).
- **Moltiplicatori combinati**:
  - Multi-riga istantaneo (`2 = ×2`, `3 = ×3`, `4 = ×4` con pop-up animato, flash e particelle)
  - Scala combo a tempo: `×1.1 (15s) → ×1.25 (12s) → ×1.5 (10s) → ×2.0 (7s) → ×2.5 (5s) → ×3.0 Overdrive (4s)`
- **Economia & Shop**: **Piastrelle Digitali TF** (0 iniziali, `1 Piastrella ogni 25 pt` anche in caso di sconfitta + bonus stelle/1ª vittoria). 4 categorie combinabili liberamente sia nello Shop sia dal menù Impostazioni / Pausa.
- **Audio 100% originale senza copyright**: 5 tracce procedurali synth/industrial (124–152 BPM) + 11 effetti sonori retro (`SoundPool`).
- **Uscita pulita**: pulsante `ESCI DALL'APP` in Impostazioni, Pausa e fine partita.

---

## Comandi di build
Dalla cartella `android-advanced/`:
```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
./gradlew assembleRelease bundleRelease
```
Per la firma definitiva Google Play usa `android-advanced/keystore.properties` (già ignorato da Git) o le variabili d'ambiente `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
