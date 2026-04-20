# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keepattributes Signature
# For using GSON @Expose annotation
-keepattributes *Annotation*

# Gson specific classes
#-keep class sun.misc.Unsafe { *; }
#-keep class com.google.gson.stream.** { *; }

# Application classes that will be serialized/deserialized over Gson
#-keep class com.google.gson.examples.android.model.** { *; }

#-keep class com.android.volley.** { *; }
#-keep class org.apache.commons.logging.**

-keepattributes *Annotation*

-dontwarn org.apache.**

-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*

# square/okio and okhttp3
# Proguard with okio #60 (https://github.com/square/okio/issues/60)
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-keep class okhttp3.** { *; }
-keep class com.shockwave.**

# square/retrofit
# Platform calls Class.forName on types which do not exist on Android to determine platform.
-dontnote retrofit2.Platform
# Platform used when running on RoboVM on iOS. Will not be used at runtime.
# Platform used when running on Java 8 VMs. Will not be used at runtime.
# Retain generic type information for use by reflection by converters and adapters.
-keepattributes Signature
# Retain declared checked exceptions for use by a Proxy instance.
-keepattributes Exceptions

##---------------Begin: proguard configuration for Gson  ----------

# For using GSON @Expose annotation
-keepattributes Annotation

#-keep class com.google.gson.stream.** { *; }

# Application classes that will be serialized/deserialized over Gson
-keep class com.vitalityactive.va.networking.model.** { *; }

# Prevent proguard from stripping interface information from TypeAdapterFactory,
# JsonSerializer, JsonDeserializer instances (so they can be used in @JsonAdapter)
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Prevent R8 from leaving Data object members always null
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule
-keep public enum com.bumptech.glide.load.resource.bitmap.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-dontwarn com.bumptech.glide.load.resource.bitmap.VideoDecoder

#Rules for Google
-keepnames class com.google.android.gms.** {*;}
-dontwarn com.google.android.gms.**
-dontwarn com.google.common.annotations.**
-keep class *.proto.* { *; }
-keep class com.google.android.material.** { *; }
-keep class com.google.auto.value.AutoValue.** { *; }
-keep class com.google.crypto.tink.subtle.** { *; }
-keep class edu.umd.cs.findbugs.annotations.** { *; }

#CrashLytics
-keepattributes SourceFile, LineNumberTable

#Rules for Java 8 and 9 collection classes:
-keep class java9.** { *; }
-dontwarn java9.**
-keep class java8.** { *; }
-dontwarn java8.**

#Rules for specific classes that are mentioned on the menu or layout.xml names
#Use search to see which class files are being used with their exact file names
-keep class androidx.appcompat.widget.SearchView { *; }
-keep class android.widget.ShareActionProvider { *; }
-keep public class * extends androidx.appcompat.widget.SearchView

#Rules for EventBus
#-keepattributes *Annotation*
#-keepclassmembers class ** {
 #   @org.greenrobot.eventbus.Subscribe <methods>;
#}
#-keep enum org.greenrobot.eventbus.ThreadMode { *; }
# Only required if you usenter code heree AsyncExecutor
#-keepclassmembers class * extends org.greenrobot.eventbus.util.ThrowableFailureEvent {
  #  <init>(java.lang.Throwable);
#}

#Rules for AndroidXCore
-keep class androidx.core.app.CoreComponentFactory { *; }
-keep class androidx.appcompat.view.WindowCallbackWrapper { *; }

#Rules for Data classes
-keepclasseswithmembernames class * { native <methods>; }
-keep class com.au.formpanda.network.** { *; }
-keep class com.au.formpanda.common.** { *; }
-keep class com.au.formpanda.feature** { *; }
-keep class com.au.formpanda.base** { *; }
-keep class com.au.formpanda.di** { *; }
-keep class com.au.formpanda.utils** { *;}
-keep class androidx.appcompat.widget.** { *; }
-keep class com.au.formpanda.** { *; }


#Rules for Google Places
-keep class com.google.android.libraries.places.** { *; }
-keep interface com.google.android.libraries.places.** { *; }
-dontwarn com.google.android.libraries.places.**

#Rules for DataTransport (Required for Places SDK)
-keep class com.google.android.datatransport.** { *; }
-keep interface com.google.android.datatransport.** { *; }
-keep class com.google.android.datatransport.runtime.backends.BackendFactory { *; }
-keep class com.google.android.datatransport.cct.CctBackendFactory { *; }
-keep class com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService
-keep class com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver

#Rules for Opening resources from JAR/APK
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

#Rules for Debugging and stack traces, Runtime annotations, type introspection
-keepattributes LocalVariableTable, LocalVariableTypeTable
-keepattributes *Annotation*, Exception, Signature, InnerClasses, EnclosingMethod
-repackageclasses

-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
#-keep class com.au.formpanda** implements android.location.LocationListener { *; }

-keep class com.au.formpanda.service.MyFirebaseMessagingService { *; }
-keepclassmembers class com.au.formpanda.service.JobProcessingWorker {
        public <init>(android.content.Context,androidx.work.WorkerParameters);
    }
# Tink
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# Nimbus JOSE
-keep class com.nimbusds.jose.** { *; }
-dontwarn com.nimbusds.jose.**

# FindBugs
-keep class edu.umd.cs.findbugs.annotations.** { *; }
-dontwarn edu.umd.cs.findbugs.annotations.**

# MSAL
-keep class com.microsoft.identity.** { *; }
-keepclassmembers class com.microsoft.identity.** { *; }
-dontwarn com.microsoft.identity.**

# Microsoft Graph
-keep class com.microsoft.graph.** { *; }
-dontwarn com.microsoft.graph.**

# Work manager
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker

# Add any additional rules from missing_rules.txt here

# Geocoder / Address
-keep class android.location.Geocoder { *; }
-keep class android.location.Address { *; }

# Google Play Services Location
-keep class com.google.android.gms.location.** { *; }
-dontwarn com.google.android.gms.location.**

-keep class com.google.android.gms.common.api.** { *; }
-dontwarn com.google.android.gms.common.api.**

# Android location framework
-keep class android.location.** { *; }
-dontwarn android.location.**

# Keep generic type information
-keepattributes Signature

# Keep Gson TypeToken
-keep class com.google.gson.reflect.TypeToken { *; }

# Keep your model class
-keep class com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse { *; }

# If using data classes, keep fields
-keepclassmembers class com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse {
    <fields>;
}