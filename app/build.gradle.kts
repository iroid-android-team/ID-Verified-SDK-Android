import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.idverified.sample"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.idverified.sample"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0-alpha01"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        setProperty(
            "archivesBaseName",
            "ID-Verified-SDK-Android-$versionName-" + formatDateWithOrdinal(Date())
        )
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.idscan)
}


fun formatDateWithOrdinal(date: Date): String {
    val daySuffix = getDaySuffix(date)
    val formattedDate = SimpleDateFormat("d'$daySuffix'MMMyyyy HHmmss", Locale.getDefault()).apply {
        timeZone = TimeZone.getDefault()
    }.format(date)
    return formattedDate
}

fun getDaySuffix(date: Date): String {
    val day = SimpleDateFormat("d", Locale.getDefault()).apply {
        timeZone = TimeZone.getDefault()
    }.format(date)

    val dayInt = day.toInt()
    var suffix = "th"

    if (dayInt in 11..13) return suffix

    val suffixMap = arrayOf(null, "st", "nd", "rd") + (4..20).map { "th" } + arrayOf(
        "st",
        "nd",
        "rd"
    ) + (24..30).map { "th" } + arrayOf("st")

    suffix = suffixMap[dayInt % 100].toString()

    return suffix
}