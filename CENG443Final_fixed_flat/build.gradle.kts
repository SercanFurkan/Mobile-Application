// NOTE: Versions may vary by your Android Studio installation.
// If Gradle sync complains, keep your existing project Gradle versions
// and just copy /app/src + manifest + res from this zip.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false

    // ✅ Use KSP for Room instead of KAPT to avoid Windows-only
    // "No native library found for os.name=Windows" crashes during annotation processing.
    // See e.g. the KAPT/Room Windows issue and the common workaround to migrate to KSP. 
    // (StackOverflow answer referencing Google issue trackers)
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
}
