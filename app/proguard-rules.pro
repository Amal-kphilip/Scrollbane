# Scrollbane R8 Full Mode Proguard Rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# KotlinX Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.amalkphilip.scrollbane.**$$serializer { *; }
-keepclassmembers class com.amalkphilip.scrollbane.** {
    *** Companion;
}
-keepclasseswithmembers class com.amalkphilip.scrollbane.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Tink / ErrorProne compile-only annotations
-dontwarn com.google.errorprone.annotations.**
