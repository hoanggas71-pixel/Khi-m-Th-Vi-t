# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Preserve generic signatures, annotations, inner classes & debug line numbers
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep BuildConfig fields (Secrets Gradle Plugin & FileProvider authorities)
-keep class com.example.BuildConfig { *; }

# Keep domain models, enums, and state holders for Gson/JSON/Firebase reflection
-keep class com.example.SpaModelsKt { *; }
-keep class com.example.DV { *; }
-keep class com.example.Luot { *; }
-keep class com.example.NV { *; }
-keep class com.example.KH { *; }
-keep class com.example.Goi { *; }
-keep class com.example.DK { *; }
-keep class com.example.TC { *; }
-keep class com.example.TaiKhoan { *; }
-keep class com.example.TenantInfo { *; }
-keep class com.example.AiChatMessage { *; }
-keep class com.example.SystemAiConfig { *; }
-keep class com.example.FontScaleMode { *; }
-keep class com.example.ContrastThemeMode { *; }
-keep class com.example.TimerAlertType { *; }
-keep class com.example.TimerAlertEvent { *; }
-keep class com.example.QuyenHan { *; }
-keep class com.example.VaiTro { *; }
-keep class com.example.SystemRole { *; }
-keep class com.example.TrangThaiTaiKhoan { *; }
-keep class com.example.LoaiTC { *; }
-keep class com.example.BoLocThoiGian { *; }
-keep class com.example.vietqr.** { *; }

# Room entities, DAOs, converters & database
-keep class com.example.data.local.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# Firebase Firestore, Auth, Messaging & AI SDK
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-keep class com.example.fcm.SpaFirebaseMessagingService { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.errorprone.annotations.**

# Gson / Reflection
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.Expose <fields>;
}

# Kotlin Coroutines & Compose runtime
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**
-dontwarn org.jetbrains.annotations.**
