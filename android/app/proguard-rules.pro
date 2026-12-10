# Flutter's Gradle plugin and the plugins' consumer rules already cover most needs.
# Keep this file minimal; add rules only if a release build shows a crash.

# Flutter embedding
-keep class io.flutter.app.** { *; }
-keep class io.flutter.plugin.** { *; }
-keep class io.flutter.util.** { *; }
-keep class io.flutter.view.** { *; }
-keep class io.flutter.embedding.** { *; }
-dontwarn io.flutter.embedding.**

# Plugins: url_launcher, path_provider (used by hive_ce_flutter)
-keep class io.flutter.plugins.urllauncher.** { *; }
-keep class io.flutter.plugins.pathprovider.** { *; }

# Play Core deferred components are referenced by Flutter but not used here
-dontwarn com.google.android.play.core.**

# hive_ce is pure Dart; nothing to keep on the JVM side.
