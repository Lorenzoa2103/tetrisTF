# TecnoBlocks — Versione Android

Porting Android nativo in **Kotlin + Jetpack Compose** del gioco Python [`Lorenzoa2103/tetrisTF`](https://github.com/Lorenzoa2103/tetrisTF) (`branch: android`).

- **Nome App**: TecnoBlocks
- **Application ID / Package**: `com.lorenzoa2103.tecnoblocks`
- **Min SDK**: 24 (Android 7.0) · **Target/Compile SDK**: 36
- **Controlli**: 100% gesture touch sulla griglia (drag orizzontale, tap ruota, drag lento giù = soft drop, flick veloce giù = hard drop)
- **Elementi fedeli all'originale**: braccio robotico a cinematica inversa dal box `PROSSIMO`, baia di carico con muletto TecnoFerrari animato, tema scuro `#292929` / `#A4002A` e logo `tf_logo.png`.

---

## Requisiti locali
- Android SDK (API 36) + `ANDROID_HOME` configurato (oppure Android Studio)
- JDK 17+ (testato con OpenJDK 21)
- Opzionale: [`android` CLI](https://developer.android.com/studio/terms) per `android run` e `android describe`

---

## Comandi di build e test

Esegui dalla cartella `android/`:

```bash
# Test unitari (motore di gioco, wall-kick, 7-bag, IK braccio robotico)
./gradlew testDebugUnitTest

# Analisi statica Lint
./gradlew lintDebug

# APK di debug (installabile subito via sideloading o adb/android run)
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# APK e AAB di release (con R8 minify + shrinkResources)
./gradlew assembleRelease bundleRelease
# Output APK: app/build/outputs/apk/release/app-release.apk
# Output AAB: app/build/outputs/bundle/release/app-release.aab
```

### Installazione rapida su telefono via USB
```bash
android run --apks=app/build/outputs/apk/debug/app-debug.apk
# oppure
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Firma Release & Pubblicazione Google Play

**Non committare mai keystore o password su GitHub!** `android/keystore.properties`, `*.jks` e `*.keystore` sono già esclusi da `.gitignore`.

### 1. Crea la tua chiave definitiva di upload (una sola volta)
```bash
keytool -genkeypair -v \
  -keystore ~/tecnoblocks-upload.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias tecnoblocks
```
Conserva una copia di backup sicura del file `.jks` e delle password.

### 2. Configura `android/keystore.properties` (solo in locale)
```properties
storeFile=/percorso/assoluto/tecnoblocks-upload.jks
storePassword=LA_TUA_PASSWORD
keyAlias=tecnoblocks
keyPassword=LA_TUA_PASSWORD
```
In alternativa puoi passare le variabili d'ambiente `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` e `KEY_PASSWORD` (utile in CI).

### 3. Checklist sintetica Google Play Console
1. Registra un account **Google Play Console** (\$25 una tantum).
2. Crea la nuova app **TecnoBlocks** (`com.lorenzoa2103.tecnoblocks`) e abilita **Play App Signing**.
3. Carica `app/build/outputs/bundle/release/app-release.aab` (il formato `.aab` è obbligatorio per Google Play).
4. Prepara icona 512×512, feature graphic 1024×500, screenshot portrait, classificazione contenuti e URL privacy policy.
5. Per account personali nuovi, completa il **test chiuso** richiesto da Google (12 tester per 14 giorni) prima del rollout in produzione.
6. Prima della pubblicazione pubblica, verifica l'autorizzazione all'uso del logo aziendale TecnoFerrari (`tf_logo.png`).
