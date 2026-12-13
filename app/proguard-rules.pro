# AstroRashi ProGuard / R8 Rules
-keepattributes Signature
-keepattributes *Annotation*

# Moshi & Codegen Adapters
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.astronex.app.api.** { *; }
-keep class com.astronex.app.model.** { *; }

# Retrofit & OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Google Play Billing Library
-keep class com.android.billingclient.** { *; }

# Google Mobile Ads & UMP
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.ump.** { *; }

# Retain SourceFile & LineNumberTable for crash diagnostics
-keepattributes SourceFile,LineNumberTable
