plugins { id("com.android.application") }
android {
 namespace = "io.github.workto0725.cellprayer"
 compileSdk = 36
 defaultConfig {
  applicationId = "io.github.workto0725.cellprayer"
  minSdk = 24
  targetSdk = 36
  versionCode = 1
  versionName = "1.0.0"
 }
 buildTypes { release { isMinifyEnabled = false } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies { implementation("androidx.core:core:1.15.0") }
