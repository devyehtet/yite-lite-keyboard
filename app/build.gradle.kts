plugins {
    id("com.android.application")
}

android {
    namespace = "com.yitelite.keyboard"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.yitelite.keyboard"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            buildConfigField("String", "AD_SERVER_URL", "\"http://10.0.2.2:8787\"")
        }
        release {
            isMinifyEnabled = false
            val adServer = (project.findProperty("yiteliteAdServer") as String?)?.trimEnd('/') ?: ""
            if (!adServer.startsWith("https://")) {
                logger.warn("yiteliteAdServer is not set to an https:// URL in gradle.properties, so release builds will show no ads.")
            }
            buildConfigField("String", "AD_SERVER_URL", "\"$adServer\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.google.myanmartools:myanmar-tools:1.2.0")
    implementation("com.google.mlkit:face-detection:16.1.7")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
}
