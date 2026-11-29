# Retain Kotlin metadata and annotations for Moshi / Room / Retrofit / Compose
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-keep class kotlin.Metadata { *; }

# Keep app data & API models (Room Entities, DAOs, Moshi JSON models, ViewModel)
-keep class com.example.data.** { *; }
-keep class com.example.api.** { *; }
-keep class com.example.ui.LifeOSViewModel { *; }
-keep class com.example.ui.LifeOSViewModel$** { *; }

# Moshi & KotlinJsonAdapterFactory
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**

# Retrofit & OkHttp
-keepattributes Exceptions
-keep class retrofit2.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Room Database
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Kyant Backdrop & Android Graphics RuntimeShader
-keep class com.kyant.backdrop.** { *; }
-dontwarn com.kyant.backdrop.**

# PDFBox Android & Markdown Renderer
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn com.tom_roush.pdfbox.**
-dontwarn org.bouncycastle.**
-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn com.mikepenz.markdown.**
