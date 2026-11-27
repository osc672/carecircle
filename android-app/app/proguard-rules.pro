# CareCircle ProGuard Rules
-keep class com.carecircle.app.data.remote.dto.** { *; }
-keep class com.carecircle.app.data.local.entity.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**
