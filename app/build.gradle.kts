plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("com.google.devtools.ksp") version "2.0.21-1.0.28"
}

android {
    namespace = "dev.spen.diagnostic"
    compileSdk = 35
    buildToolsVersion = "35.0.0"
    defaultConfig {
        applicationId = "dev.spen.diagnostic"
        minSdk = 34
        targetSdk = 35
        versionCode = 7
        versionName = "0.5.2"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("androidx.datastore:datastore-preferences:1.1.4")
    implementation("androidx.compose.material3:material3:1.3.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    testImplementation("junit:junit:4.13.2")
}

dependencyLocking { lockAllConfigurations() }

// Include only a user-supplied SDK whose terms permit this private build.
val samsungSdk = providers.gradleProperty("samsungSdkDir").orNull
if (samsungSdk != null) {
    val sdkFiles = listOf("sdk-v1.0.0.jar", "spenremote-v1.0.2.jar").map { file("$samsungSdk/$it") }
    require(sdkFiles.all { it.isFile }) { "Provide both authorized Samsung SDK JARs in samsungSdkDir." }
    android.sourceSets.getByName("main").java.srcDir("src/vendor/java")
    dependencies { implementation(files(sdkFiles)) }
}

ksp { arg("room.schemaLocation", file("schemas").absolutePath) }
