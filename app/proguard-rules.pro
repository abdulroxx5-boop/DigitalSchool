# Digital School — R8 keep rules for release builds.
#
# The app persists by enum NAME (ClassLevel, SessionEventType, AttemptKind, FlowPhase,
# backup event/attempt kinds) and by reflection (Room's generated _Impl, kotlinx.serialization
# generated serializers), so those names must survive shrinking/obfuscation verbatim.
# Verified in CI: configuration.txt must list the keeps below (see android-ci verify step).

# --- kotlinx.serialization: generated serializers are found by class name ---
-if class ** implements kotlinx.serialization.KSerializer {
    *** ${1};
}
-keepclassmembernames class **$serializer {
    ***;
}
-keepclasseswithmembers class * implements kotlinx.serialization.KSerializer {
    public static *** serializer(...);
}
-keep,includedescriptorclasses class com.digitalschool.app.data.BackupPayload { *; }
-keep,includedescriptorclasses class com.digitalschool.app.data.*Dto { *; }
-keep,includedescriptorclasses class com.digitalschool.app.data.PackDto { *; }
-keep,includedescriptorclasses class com.digitalschool.app.data.Pack*Dto { *; }
-dontwarn kotlinx.serialization.**

# --- Enum names are storage keys (Room columns, backups, saved-state saver) ---
-keepclassmembernames class * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepnames class * extends java.lang.Enum

# --- Room: database impl is instantiated reflectively by name ---
-keep class com.digitalschool.app.data.AppDatabase_Impl { *; }
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class androidx.room.**_Impl { *; }

# --- Keep class structure useful for stack traces and serialization metadata ---
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-renamesourcefileattribute SourceFile

# --- Platform classes referenced from generated/serialization code ---
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
