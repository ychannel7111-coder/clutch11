# Clutch11 Release R8 / ProGuard Rules

# Preserve data models used with Supabase JSON parsing and Compose state
-keep class com.example.data.** { *; }

# Keep OkHttp / Kotlin Coroutines / Serialization annotations & metadata
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Keep Firebase AI Logic & App Check reflection entry points
-keep class com.google.firebase.** { *; }
-keep class com.google.ai.** { *; }
-dontwarn com.google.firebase.**

# Keep Google Mobile Ads SDK & Google Play Billing callbacks
-keep class com.google.android.gms.ads.** { *; }
-keep interface com.google.android.gms.ads.** { *; }
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# Keep DataStore preferences & Coil
-keep class androidx.datastore.** { *; }
-dontwarn coil.**

# Keep line numbers for crash debugging without leaking source filenames
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
