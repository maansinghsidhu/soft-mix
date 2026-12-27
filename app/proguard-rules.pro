# SoftMix R8 Full-Mode Proguard Rules

# Kotlinx Serialization (Signature required for generic List/Map fields under R8 fullMode)
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.softmix.**$$serializer { *; }
-keepclassmembers class com.northfield.softmix.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.softmix.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database Entities, DAOs, Constructors & Generated Impl
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class com.northfield.softmix.data.local.**_Impl { *; }
-keep @androidx.room.Entity class com.northfield.softmix.** { *; }
-keep @androidx.room.Dao interface com.northfield.softmix.** { *; }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Jetpack Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.softmix.widget.** { *; }
