-keepattributes Signature
-keepattributes *Annotation*
-keep class com.ultraloader.admin.data.models.** { *; }
-dontwarn retrofit2.**
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
