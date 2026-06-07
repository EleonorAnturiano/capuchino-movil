# Add project specific ProGuard rules here.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.scesi.horarios.**$$serializer { *; }
-keepclassmembers class com.scesi.horarios.** {
    *** Companion;
}
-keepclasseswithmembers class com.scesi.horarios.** {
    kotlinx.serialization.KSerializer serializer(...);
}
