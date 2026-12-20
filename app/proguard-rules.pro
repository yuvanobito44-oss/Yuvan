# Keep Firestore models & reflection-deserialized classes intact in release APKs/AABs
-keepattributes Signature
-keepattributes *Annotation*
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class com.example.data.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.Timestamp { *; }
-dontwarn com.google.errorprone.annotations.**
