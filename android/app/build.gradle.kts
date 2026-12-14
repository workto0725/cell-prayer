plugins { id("com.android.application") }
android {
 namespace = "io.github.workto0725.cellprayer"
 compileSdk = 36
 defaultConfig {
  applicationId = "io.github.workto0725.cellprayer"
  minSdk = 24
  targetSdk = 36
  versionCode = 3
  versionName = "1.0.2"
 }
 signingConfigs {
  create("release") {
   val ks = System.getenv("CELLPRAYER_KEYSTORE")
   if (ks != null) {
    storeFile = file(ks)
    storePassword = System.getenv("CELLPRAYER_STORE_PASSWORD")
    keyAlias = System.getenv("CELLPRAYER_KEY_ALIAS")
    keyPassword = System.getenv("CELLPRAYER_KEY_PASSWORD")
   }
  }
 }
 buildTypes { release { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("release") } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies { implementation("androidx.core:core:1.15.0") }
