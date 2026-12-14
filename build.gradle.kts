/*
 * ملف بناء موديول التطبيق.
 * كل مكتبة مرفقة بتعليق يوضح سبب استخدامها.
 */
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.fileseek.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.fileseek.app"
        minSdk = 26          // java.nio.file متاح بالكامل من Android 8.0
        targetSdk = 35
        versionCode = 3
        versionName = "3.0.0"
        vectorDrawables { useSupportLibrary = true }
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
    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }

    // ملفات بيانات Tesseract كبيرة ومضغوطة أصلاً؛ لا نعيد ضغطها داخل APK
    androidResources { noCompress += "traineddata" }

    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

// تصدير مخطط قاعدة البيانات لتتبع الترحيلات (Migrations) مستقبلاً
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    // ---------- Jetpack Compose (الإصدارات تُدار عبر BOM) ----------
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // ---------- AndroidX الأساسية ----------
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    // ProcessLifecycleOwner: تشغيل مراقب الملفات فقط حين يكون التطبيق في المقدمة
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // ---------- Hilt: حقن التبعيات ----------
    implementation("com.google.dagger:hilt-android:2.53.1")
    ksp("com.google.dagger:hilt-compiler:2.53.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0") // hiltViewModel()
    implementation("androidx.hilt:hilt-work:1.2.0")               // @HiltWorker
    ksp("androidx.hilt:hilt-compiler:1.2.0")

    // ---------- Room: الفهرس + سجل البحث + نصوص OCR ----------
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // ---------- WorkManager: الفهرسة الدورية و OCR في الخلفية ----------
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // ---------- Coroutines ----------
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // ---------- الشبكة (المساعد الذكي فقط) ----------
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // نستخدم JsonObject/JsonArray فقط، لذا لا حاجة لإضافة serialization plugin
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // ---------- Coil: مصغّرات الصور وعرضها ----------
    implementation("io.coil-kt:coil-compose:2.7.0")

    // ---------- PdfBox-Android: استخراج نص PDF ----------
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")

    // ---------- Tesseract: التعرّف الضوئي على النص العربي والإنجليزي في الصور وملفات PDF الممسوحة ----------
    // (ML Kit لا يدعم العربية، لذلك نستخدم Tesseract على الجهاز)
    implementation("cz.adaptech.tesseract4android:tesseract4android:4.7.0")
}
