# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.javiimiralles.openmoney.**$$serializer { *; }
-keepclassmembers class com.javiimiralles.openmoney.** {
    *** Companion;
}
-keepclasseswithmembers class com.javiimiralles.openmoney.** {
    kotlinx.serialization.KSerializer serializer(...);
}
