# Keep Kotlinx Serialization models
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.inkmatrix.**$$serializer { *; }
-keepclassmembers class com.northfield.inkmatrix.** { *** Companion; }
-keepclasseswithmembers class com.northfield.inkmatrix.** { kotlinx.serialization.KSerializer serializer(...); }

# Keep Room entities & database
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep Play Billing v8 & Credentials
-keep class com.android.billingclient.api.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Firebase AI, Auth, Firestore models
-keep class com.google.firebase.** { *; }
-keepclassmembers class com.northfield.inkmatrix.data.cloud.** { *; }
-keepclassmembers class com.northfield.inkmatrix.data.ai.** { *; }

# Keep Glance widget receivers
-keep class com.northfield.inkmatrix.superpower.** { *; }
