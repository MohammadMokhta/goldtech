# Kotlinx serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.goldtech.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.goldtech.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepattributes Signature, Exceptions

# Supabase / Ktor
-dontwarn io.github.jan.supabase.**
-dontwarn io.ktor.**
