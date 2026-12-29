# Keep app classes unobfuscated only where needed by Android framework.
# Jetpack Compose, Activity, and SharedPreferences need no extra rules beyond defaults.
-dontwarn kotlin.Metadata
