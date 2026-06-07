# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Preserve line number information for debugging
-keepattributes SourceFile,LineNumberTable

# Firebase Rules
-keepattributes *Annotation*
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Retrofit & Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keep class com.google.gson.** { *; }

# Keep POJOs to prevent Gson from failing to map fields
-keep class com.nebrasapps.otlb.pojo.** { *; }
-keep class com.nebrasapps.otlb.historyRecyclerView.** { *; }

# Glide
-keep class com.bumptech.glide.** { *; }
-dontwarn com.bumptech.glide.**

# Custom components
-keep class com.nebrasapps.otlb.components.** { *; }
