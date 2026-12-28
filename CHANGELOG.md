## 1.1.8

* Updated code comments and Gradle log messages to English across the Android build scripts, ProGuard rules, and example configuration; plugin behavior and SDK dependency versions are unchanged.
* Simplified the `.pubignore` rules for local IDE and build files and refreshed the internal development documentation.

## 1.1.7

* **Breaking:** Removed the unused template `getPlatformVersion` Dart/MethodChannel API and its tests. This package does not provide a standalone Dart API.
* Removed obsolete Android unit-test configuration, unused root Dart lint/test dependencies, stale Flutter migration metadata, and template-only example comments; migrated the deprecated Kotlin `jvmTarget` configuration to the `compilerOptions` DSL.
* Fixed the buildscript's Huawei/Honor enable detection so a missing section or missing `enable` key defaults to disabled, matching the main pubspec parser. The line-based parser now only recognizes a direct child `enable` entry.
* Excluded local IDE and build files from published packages, reorganized the README integration guide, and clarified that the legacy Gradle placeholder setup applies only to `0.0.x`.

## 1.1.6

* Added support for jpush_flutter 3.6.1+.
* Updated JPush Android vendor-channel SDKs to version 6.3.1. The JPush/JCore core dependencies and the Jiguang Maven repository are provided by the companion `jpush_flutter` package and require no extra configuration in this plugin.

## 1.1.5

* Updated JPush Android SDK to version 6.3.0.
* Optimized the consumer ProGuard rules: consolidated the duplicated common options (`-ignorewarnings` / `-keepattributes`) shared by the vendor channels into global rules, removed the redundant declarations from the Huawei and Honor sections, and removed the legacy NIO channel rules.

## 1.1.4

* Fixed a build failure on AGP 8.x (`Global keep option -dontoptimize was specified as a consumerProguardFile`): removed the global options `-dontoptimize` and `-dontpreverify` from the consumer ProGuard rules. These options control the host app's optimization pipeline and are not allowed in consumer configuration files. JPush and the vendor-channel SDKs remain fully protected by the shipped `-keep` rules; host apps using `minifyEnabled true` (R8) need no additional configuration.

## 1.1.3

* Added a `.pubignore` file to exclude `CLAUDE.md` and the `.claude/` directory from the pub.dev package.
* Added a GitHub Actions workflow for automated releases, triggered by tag pushes, which extracts the changelog entry and creates a GitHub Release.

## 1.1.2

* Renamed the Android package from `org.leoli.plugin.jpush.flutter.android` to `org.leoli.plugin.jpush_flutter_android`.

## 1.1.1

* Added support for jpush_flutter 3.5.8.
* Updated JPush Android SDK to version 6.2.1.

## 1.1.0

* Added support for jpush_flutter 3.5.7.
* Migrated the Android build scripts from Groovy to Kotlin DSL (`build.gradle.kts`).
* Renamed the Android package from `com.jpush.flutter.android` to `org.leoli.plugin.jpush.flutter.android`.
* The Huawei AGConnect plugin and the Huawei/Honor Maven repositories are now configured only when the corresponding vendor channel is enabled.

## 1.0.2

* Added support for jpush_flutter 3.4.8.
* Updated JPush Android SDK to version 6.2.0.

## 1.0.1

* Added support for jpush_flutter 3.4.5.
* Removed NIO platform support.

## 1.0.0

* Official release with support for parameter configuration.

## 0.0.11

* Improved score.

## 0.0.10

* Added support for jPush 3.4.3.

## 0.0.9

* Fixed an issue where files could not be downloaded via the Honor channel.

## 0.0.8

* Added support for jPush 3.3.8.

## 0.0.7

* Added support for jPush 3.3.2.

## 0.0.6

* Use a local Maven repository.

## 0.0.5

* Added support for jPush 3.2.4.

## 0.0.4

* Added support for jPush 3.1.9.

## 0.0.3

* Added support for jPush 3.1.8.
* Removed the requirement to add the "MI-" prefix for Xiaomi devices (as per Xiaomi's specifications).

## 0.0.1

* Initial release.