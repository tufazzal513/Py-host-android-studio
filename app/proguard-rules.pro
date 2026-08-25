# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /Users/android-sdk/tools/proguard/proguard-android.txt
# You can edit the list of configurations by modifying the file:
# app/proguard-rules.pro

-keep class com.chaquo.python.** { *; }
-keep class org.eclipse.jgit.** { *; }
-dontwarn org.eclipse.jgit.**
-keepattributes Signature
-keepattributes *Annotation*
