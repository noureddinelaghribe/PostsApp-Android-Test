# Add project specific ProGuard rules here.

# Keep data model fields used by Gson reflection-based (de)serialization.
-keepclassmembers class com.example.postsapp.model.** {
    <fields>;
}
-keep class com.example.postsapp.model.** { *; }

# Gson specific rules (TypeToken generic signatures must survive shrinking).
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Room entities (annotation-processed, but keep fields to be safe).
-keepclassmembers class com.example.postsapp.data.local.** {
    <fields>;
    <init>(...);
}
