# Правила ProGuard/R8 (в учебном проекте минификация отключена)
-keepattributes Signature
-keepattributes *Annotation*

# DTO-модели Gson не должны «сжиматься»
-keep class ru.mirea.newyearquiz.data.remote.** { *; }
