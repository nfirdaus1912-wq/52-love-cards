import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

fun loadSharedParams(): Properties {
    val props = Properties()
    val file = rootProject.file("../shared/parameters.env")
    if (file.exists()) {
        file.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
            .forEach { line ->
                val i = line.indexOf('=')
                props.setProperty(line.substring(0, i).trim(), line.substring(i + 1).trim())
            }
    }
    return props
}

fun Properties.cfg(key: String, fallback: String = ""): String {
    val raw = getProperty(key, fallback).replace("\\", "\\\\").replace("\"", "\\\"")
    return "\"$raw\""
}

fun Properties.cfgOr(key: String, fallback: String): String {
    val raw = getProperty(key, "").trim().ifEmpty { fallback }
    return "\"${raw.replace("\\", "\\\\").replace("\"", "\\\"")}\""
}

val params = loadSharedParams()

android {
    namespace = "app.lovecards.fiftytwo"
    compileSdk = 37
    defaultConfig {
        applicationId = "app.lovecards.fiftytwo"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "1.1"
        buildConfigField("String", "PACKS_URL", params.cfg("PACKS_URL"))
        buildConfigField("String", "IAP_PRODUCT_7DAY", params.cfg("IAP_PRODUCT_7DAY", "app.lovecards.fiftytwo.sub.weekly"))
        buildConfigField("String", "IAP_PRODUCT_MONTHLY", params.cfg("IAP_PRODUCT_MONTHLY", "app.lovecards.fiftytwo.sub.monthly"))
        buildConfigField("String", "IAP_PRODUCT_YEARLY", params.cfg("IAP_PRODUCT_YEARLY", "app.lovecards.fiftytwo.sub.yearly"))
        buildConfigField("String", "IAP_PRODUCT_LIFETIME", params.cfg("IAP_PRODUCT_LIFETIME", "app.lovecards.fiftytwo.lifetime"))
        buildConfigField("String", "IAP_PRODUCT_REMOVE_ADS", params.cfg("IAP_PRODUCT_REMOVE_ADS", "app.lovecards.fiftytwo.removeads"))
        buildConfigField("String", "ADMOB_INTERSTITIAL", params.cfgOr("ADMOB_INTERSTITIAL", "ca-app-pub-3940256099942544/1033173712"))
        buildConfigField("String", "ADMOB_REWARDED", params.cfgOr("ADMOB_REWARDED", "ca-app-pub-3940256099942544/5224354917"))
        manifestPlaceholders["ADMOB_APP_ID"] = params.getProperty("ADMOB_APP_ID", "").trim().ifEmpty { "ca-app-pub-3940256099942544~3347511713" }
        buildConfigField("String", "TERMS_URL", params.cfg("TERMS_URL", "https://dashing-llama-bed5cc.netlify.app/terms.html"))
        buildConfigField("String", "PRIVACY_URL", params.cfg("PRIVACY_URL", "https://dashing-llama-bed5cc.netlify.app/privacy.html"))
        buildConfigField("String", "SUPPORT_EMAIL", params.cfg("SUPPORT_EMAIL", "support@52lovecards.app"))
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.datastore:datastore-preferences:1.2.1")
    implementation("com.google.code.gson:gson:2.14.0")
    implementation("com.android.billingclient:billing-ktx:9.1.0")
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    implementation("com.google.android.play:review-ktx:2.0.2")
    implementation(platform("com.google.firebase:firebase-bom:35.0.2"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}
