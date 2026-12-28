plugins { id("com.android.application");id("org.jetbrains.kotlin.android") }
android {
 namespace="com.silo.tv";compileSdk=35
 defaultConfig { applicationId="com.silo.tv";minSdk=23;targetSdk=32;versionCode=System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 3;versionName=System.getenv("SILO_VERSION_NAME") ?: "0.3.0" }
 signingConfigs {
  create("release") {
   val keyPath=System.getenv("SILO_KEYSTORE_PATH")
   if (!keyPath.isNullOrBlank()) {
    storeFile=file(keyPath)
    storePassword=System.getenv("SILO_KEYSTORE_PASSWORD")
    keyAlias=System.getenv("SILO_KEY_ALIAS")
    keyPassword=System.getenv("SILO_KEY_PASSWORD")
   }
  }
 }
 buildTypes { debug { applicationIdSuffix=".debug";versionNameSuffix="-debug" };release { signingConfig=signingConfigs.getByName("release");isMinifyEnabled=false;proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"),"proguard-rules.pro") } }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17;targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
dependencies {
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("androidx.appcompat:appcompat:1.7.0")
 implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
 implementation("androidx.media3:media3-exoplayer:1.5.1")
 implementation("androidx.media3:media3-ui:1.5.1")
}