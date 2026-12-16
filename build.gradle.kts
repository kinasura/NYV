// Корневой build-файл проекта «Новогодняя викторина» (Практическая работа №5).
// Плагины объявляются здесь без применения (apply false) и подключаются в app/build.gradle.kts.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
}
