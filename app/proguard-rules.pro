# Keep Kotlinx Serialization generated serializers & companion classes under R8 full mode
-keepattributes *Annotation*,InnerClasses,Signature
-keepclassmembers class kotlinx.serialization.json.** { *; }
-dontwarn kotlinx.serialization.**
-keep,includedescriptorclasses class com.northfield.quillindex.**$$serializer { *; }
-keepclassmembers class com.northfield.quillindex.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.quillindex.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * {
    <init>(...);
}

# ViewModels & AndroidViewModel @JvmOverloads constructors
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keepattributes Exceptions
-keepclassmembers class com.google.firebase.ai.** { *; }
-keepclassmembers class com.google.firebase.firestore.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Jetpack Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.quillindex.widget.** { *; }
