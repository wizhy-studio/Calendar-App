# Wizhy Calendar ProGuard / R8 Rules

# Keep Kotlin Serialization classes (Navigation 3 NavKeys)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class in.wizhy.calendar.**$$serializer { *; }
-keepclassmembers class in.wizhy.calendar.** {
    *** Companion;
}
-keepclasseswithmembers class in.wizhy.calendar.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room entities & generated database classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
