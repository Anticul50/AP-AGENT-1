plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose"); id("com.chaquo.python") }
android {
 namespace = "ai.accesspower.mobile"
 compileSdk = 35
 defaultConfig { applicationId = "ai.accesspower.mobile"; minSdk = 29; targetSdk = 35; versionCode = 47; versionName = "0.1.45"; ndk { abiFilters += listOf("arm64-v8a", "x86_64") } }
 buildFeatures { compose = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation(platform("androidx.compose:compose-bom:2025.01.00"))
 implementation("androidx.compose.material3:material3")
}

chaquopy { defaultConfig { version = "3.11"; pip { install("rapidfuzz==3.14.3"); install("numpy==1.26.2"); install("requests==2.32.5"); install("beautifulsoup4==4.13.5") } } }
