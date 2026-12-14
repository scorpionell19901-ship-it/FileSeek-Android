// ملف البناء الجذري: يعرّف إصدارات الإضافات (Plugins) فقط، ويطبّقها كل موديول على حدة.
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    // مترجم Compose المدمج مع Kotlin 2.x
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0" apply false
    // KSP لتوليد كود Room و Hilt (أسرع من kapt)
    id("com.google.devtools.ksp") version "2.1.0-1.0.29" apply false
    // Hilt لحقن التبعيات
    id("com.google.dagger.hilt.android") version "2.53.1" apply false
}
