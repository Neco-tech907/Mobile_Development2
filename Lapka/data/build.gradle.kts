import java.util.Properties

// Модуль data — Android-библиотека. Реализует интерфейсы из domain
// и знает про источники данных: SharedPreferences, Room, TheDogAPI, TheCatAPI, Wikipedia, Firebase, TFLite.
plugins {
    alias(libs.plugins.android.library)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) {
        file.inputStream().use { load(it) }
    }
}

val dogApiKey = localProps.getProperty(
    "THE_DOG_API_KEY",
    "live_ONMytzOPuGPILagjkVXruxq7Lxu41T6h59i2ssLFaXCi5OPo6H3QLY3SNsU7Liyq"
)
val catApiKey = localProps.getProperty(
    "THE_CAT_API_KEY",
    "live_vQv8hVUdtZcB0nveoGgqyUYFqdq3ubAioF5OUmgmImAeA03slrZOItRPkeDgIRBm"
)

android {
    namespace = "ru.mirea.ivanovrr.lapka.data"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "THE_DOG_API_KEY", "\"$dogApiKey\"")
        buildConfigField("String", "THE_CAT_API_KEY", "\"$catApiKey\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    androidResources {
        noCompress += "tflite"
    }
}

dependencies {
    implementation(project(":domain"))

    implementation(libs.annotation)

    // Firebase Authentication — версии всех firebase-библиотек задаёт BoM
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)

    // Retrofit + Gson — загрузка пород из TheDogAPI, TheCatAPI и статей из Википедии
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Room — локальная БД для альбома встреч и коллекции пород
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // TensorFlow Lite — распознавание породы по фото
    implementation(libs.tensorflow.lite)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
