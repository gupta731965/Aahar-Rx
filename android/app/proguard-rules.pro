-keepattributes Signature
-keepattributes *Annotation*
-keep class com.aaharrx.app.model.** { *; }
-keep class retrofit2.** { *; }
-dontwarn retrofit2.**
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
