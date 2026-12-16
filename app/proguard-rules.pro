# MengiTex R8 / ProGuard keep rules (preserves Room, Firebase Firestore/Auth, DataStore, OkHttp, Receivers & Services)

-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Preserve Room entities, DAOs, and generated database classes
-keep class com.example.data.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Preserve Firebase Firestore models and Cloud Backup helpers
-keep class com.example.cloud.** { *; }
-keep @androidx.annotation.Keep class * { *; }
-keepclasseswithmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }

# Preserve Android components (Activities, Services, Receivers, Application)
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep class com.example.service.** { *; }

# Preserve Kotlin Coroutines & DataStore
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# OkHttp optional platform warnings
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
