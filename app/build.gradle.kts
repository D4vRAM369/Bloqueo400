plugins { id("com.android.application") }
android {
    namespace = "io.github.d4vram369.bloqueo400"
    compileSdk = 36
    defaultConfig { applicationId = "io.github.d4vram369.bloqueo400"; minSdk = 29; targetSdk = 36; versionCode = 3; versionName = "1.2" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies { testImplementation("junit:junit:4.13.2") }
