# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this plugin is

`jpush_flutter_android` is an **Android-only Flutter plugin** that bundles the JPush (极光推送) Android vendor-channel push SDKs (Huawei, Xiaomi, Meizu, vivo, OPPO, Honor). It has no standalone API — it must be used together with the `jpush_flutter` package (the example app pins `jpush_flutter: ^3.6.4`; published compatibility is jpush_flutter 3.6.1+ for plugin 1.1.7 — full table in `README.md`).

**The plugin's real behavior is implemented in `android/build.gradle.kts`, not in Dart/Kotlin runtime code.** There is no Dart public API or MethodChannel; the sole Kotlin class is a no-op `FlutterPlugin` registration entry. The Gradle script does three things:

1. Reads the `jpush_android:` block from the **host app's** `pubspec.yaml` (the parent of the Gradle root project — for development, that block lives in `example/pubspec.yaml`) using SnakeYAML from the buildscript classpath.
2. Conditionally adds `cn.jiguang.sdk.plugin:{huawei,xiaomi,meizu,vivo,oppo,honor}:6.3.1` per `enable:` flag (OPPO additionally pulls gson 2.10.1 and androidx.annotation). **The Jiguang Maven repository and the JPush/JCore core SDK dependencies are deliberately not declared in this plugin** — the mandatory companion package `jpush_flutter` (3.6.1+) already does both: its Gradle script adds `https://maven.jiguang.cn/nexus/content/repositories/releases/` through a `rootProject.allprojects` block that covers every module in the shared Flutter Gradle build (including this one), and it brings `cn.jiguang.sdk:jpush:6.3.1` / `jcore:5.6.0` as explicit dependencies; jiguang artifacts are also mirrored on Maven Central. Hosts using settings-level `dependencyResolutionManagement` with `FAIL_ON_PROJECT_REPOS` must add the Jiguang URL themselves, since no module-level repository declaration works in that mode. When Huawei is enabled it also adds the Huawei Maven repo (`https://developer.huawei.com/repo/`) to both `buildscript` and `rootProject.allprojects`, puts agcp 1.9.1.301 on the buildscript classpath, and applies the `com.huawei.agconnect` plugin; the Honor Maven repo (`https://developer.hihonor.com/repo`, required since jiguang SDK v5.9.0) is added to both repository blocks only when Honor is enabled. This mirrors the per-channel setup in the official JPush Android vendor-channel guide.
3. Injects `manifestPlaceholders` into the host `:app` module's build variants (host needs zero configuration — see next two sections), resolving the jiguang aars' `${...}` manifest placeholders.

Prefixes are added automatically — users must not include them: `MZ-` for Meizu app_key/app_id; `OP-` for OPPO app_key/app_id/app_secret.

### How vendor parameters reach the manifest (important)

The jiguang aars declare meta-data whose values are placeholders, e.g. `<meta-data android:name="XIAOMI_APPKEY" android:value="${XIAOMI_APPKEY}"/>`. The script builds a `placeholdersToInject` map (prefixing Meizu values with `MZ-` and OPPO values with `OP-`) and, inside a `gradle.projectsEvaluated {}` hook, finds the `:app` project (matched by name/path and only when it applies `com.android.application`), iterates its **legacy** `android.applicationVariants`, and puts the map — plus `JPUSH_PKGNAME = variant.applicationId` — into each variant's live `manifestPlaceholders`. It tries, in order: `variant.manifestPlaceholders`, `variant.mergedFlavor.manifestPlaceholders`, each output's `manifestPlaceholders`, and finally falls back to `defaultConfig.manifestPlaceholders`. On AGP 8 only the `mergedFlavor` branch actually matches, but the fallbacks stay as a port of the original Groovy logic. The manifest merge tasks run after `projectsEvaluated`, so the late mutation is picked up and the merged manifest ends up with literal values; `:app` needs zero manifest configuration. This is a direct Kotlin port of the original Groovy `build.gradle` injection: helpers (`groovyRespondsTo`, `groovyHasProperty`, `groovyGetProperty`, `groovyPutAll`, `groovyAllAction`) emulate Groovy dynamic dispatch and use direct `getMethod("putAll")` / `getMethod("all")` reflection calls to avoid generic casts entirely — the script has zero `@Suppress("UNCHECKED_CAST")` annotations. The legacy variant classes are not on the script's compile classpath. Note `DomainObjectCollection.all(Action)` — through `groovyAllAction` — still needs an explicit `org.gradle.api.Action`; the earlier `all { }` alternative would resolve to Kotlin's `Iterable.all(predicate): Boolean`.

**Why the deprecated legacy Variant API is still mandatory (do not "modernize" this, and do not move the logic to a host-applied Gradle plugin — the project requires zero host-side configuration):** `example/android/build.gradle.kts` and the Flutter-generated templates (verified in Flutter 3.41.9's kotlin/java templates) contain `subprojects { project.evaluationDependsOn(":app") }`, so this library module's script body runs only after `:app` has fully evaluated. Every non-deprecated injection seam has been empirically verified to fail from that position: (a) registering `androidComponents.onVariants` late throws *"It is too late to add actions as the callbacks already executed"* — note the new `Variant.manifestPlaceholders: MapProperty<String,String>` API exists, the registration window is the problem, not the API surface; (b) writing the non-deprecated DSL `com.android.build.api.dsl.ApplicationExtension.defaultConfig.manifestPlaceholders` post-evaluation is silently ignored because AGP snapshots these into each variant's merged flavor at variant creation — the merge then fails with "no value for <X> is provided"; (c) writing the `ProcessApplicationManifest.manifestPlaceholders` task input fails with "property ... cannot be changed any further" (AGP calls `disallowChanges` during wiring). There is also no Flutter mechanism for a plugin subproject to auto-apply a Gradle plugin into `:app` (the settings-side `dev.flutter.flutter-plugin-loader` only `include`s plugin projects). The legacy `ApplicationVariant.mergedFlavor.manifestPlaceholders` plain mutable JDK map — read by the merge **task at execution time** — is the unique order-tolerant seam. Revisit only when AGP removes it or Flutter drops the `evaluationDependsOn` template.

Gotchas when touching this:

- Placeholder **keys** must match each aar's `${...}` exactly, and the key is not always the meta-data name: vivo declares meta-data `com.vivo.push.api_key` / `com.vivo.push.app_id` backed by **`${VIVO_APPKEY}` / `${VIVO_APPID}`**, and honor's `com.hihonor.push.app_id` is backed by **`${HONOR_APPID}`** — hence the map keys are `VIVO_APPKEY`/`VIVO_APPID`/`HONOR_APPID`. When in doubt, unzip the aar and read its `AndroidManifest.xml`.
- An entry is only added when its parameter is non-empty, and the aar itself is only on the classpath when the channel's `enable:` is true. Enabling a channel but leaving its parameters empty leaves the aar's `${...}` unresolved and fails the manifest merge — `enable: true` without credentials is only fine for Huawei, whose aar declares no `${...}` placeholders (HMS is configured via `agconnect-services.json`).
- When at least one other placeholder is configured, `JPUSH_PKGNAME` is also injected per variant (set to the variant `applicationId`); if `placeholdersToInject` is empty, the entire `projectsEvaluated` hook is skipped. No 6.x aar references `JPUSH_PKGNAME` — SDK 6.x uses the built-in `${applicationId}` — so this is harmless legacy parity, not a required value. `JPUSH_APPKEY` / `JPUSH_CHANNEL` are injected from the pubspec block's top-level `app_key` / `channel` fields (when non-empty), so the host needs no `manifestPlaceholders` of its own; the `build.gradle` snippet in `README.md` is pre-1.0 documentation kept under a clearly marked `0.0.x`-only heading.
- Huawei's agcp classpath (1.9.1.301), Huawei Maven repo, and `com.huawei.agconnect` plugin must be gated together by `huawei.enable`: the buildscript repository resolves agcp, and applying the plugin without its classpath fails. Honor's Maven repo is independently gated by `honor.enable`. When Huawei is disabled, no agconnect plugin is applied.
- The `jpush_android:` block is parsed twice, differently: the script body uses SnakeYAML (SnakeYAML coerces unquoted numeric app_id/app_key values to Int/Long — the `string()` helper calls `toString()` for that reason), while the `buildscript` block runs before that classpath is available and re-parses enable flags with a line-based regex scan (`channelEnabled`). The latter only reads a direct child `enable` entry and defaults to `false` when the section or key is absent, matching `flag()`. Keep both in sync when changing the config schema.
- Verify with `aapt2 dump xmltree --file AndroidManifest.xml <apk>`: every vendor meta-data must carry a literal value and no `${...}` may remain (commented-out nodes in source manifests don't count).

## Commands

Toolchain used for development: Flutter 3.41.9 / Dart 3.11.5, AGP 8.11.1, Gradle 8.14, Kotlin 2.2.20, compileSdk 36, minSdk 24, and Java/Kotlin bytecode target 17.

```bash
flutter pub get
flutter analyze
(cd example && flutter analyze)
dart format .

# Example widget tests; the plugin has no root Dart or Android unit-test suite
(cd example && flutter test)
(cd example && flutter test test/widget_test.dart --plain-name 'example app starts successfully')

# Build the example. Flutter regenerates the gitignored gradlew/wrapper jar if missing.
(cd example && flutter build apk --debug)

# Verify manifest merging / packaging directly once the Gradle wrapper exists
(cd example/android && ./gradlew :app:processDebugMainManifest)
(cd example/android && ./gradlew :app:assembleDebug)
# inspect merged values: aapt2 dump xmltree --file AndroidManifest.xml <apk>

# Example app / integration tests (need an Android device or emulator)
(cd example && flutter run)
(cd example && flutter test integration_test/plugin_integration_test.dart)

# Release package validation from the package root
dart pub publish --dry-run
```

The example enables all six channels with placeholder `xxx` credentials. For Huawei builds, supply `example/android/app/agconnect-services.json` as described in `README.md`; when working on unrelated channels, disable unused sections in `example/pubspec.yaml` to reduce dependency resolution.

## Conventions

- User-facing documentation (`README.md`) and release commit messages are written in Chinese. Source-code comments and developer-facing Gradle log messages are written in English; keep new comments in English.
- Releases follow: bump `version:` in `pubspec.yaml`, add a `CHANGELOG.md` entry, update the compatibility table in `README.md`, then verify with `dart pub publish --dry-run`. `CHANGELOG.md` entries are in English; `README.md` and release commit messages are Chinese.
- Publishing a tag of the form `x.y.z` (e.g. `git tag 1.1.5 && git push --tags`) triggers `.github/workflows/release.yml`, which extracts that version's `## x.y.z` section from `CHANGELOG.md` and creates a GitHub Release — changelog headings must match the tag exactly for extraction to work.
- `.pubignore` excludes `CLAUDE.md` and non-hidden local IDE/build artifacts from the published pub.dev package. Pub already omits hidden paths such as `.claude/`, `.idea/`, `.dart_tool/`, `.gradle/`, `.flutter-plugins-dependencies`, and `.DS_Store`, so do not duplicate those rules. A `.pubignore` replaces rather than extends `.gitignore`, so non-hidden local files such as `*.iml`, `local.properties`, and `build/` must be listed. Keep the common rules aligned across projects.
- The Android package is `org.leoli.plugin.jpush_flutter_android` (renamed from `org.leoli.plugin.jpush.flutter.android`, itself renamed from `com.jpush.flutter.android` in 1.1.0); it is declared in three places that must move together: `pubspec.yaml` (`flutter.plugin.platforms.android.package`), `android/build.gradle.kts` (`namespace`), and the Kotlin source directory path.
- `pubspec.lock` is intentionally gitignored (library package).
- ProGuard keep rules ship through `consumerProguardFiles("proguard-rules.pro")`. Since 1.1.5 the shared `-ignorewarnings` / `-keepattributes` options live in one global block at the top instead of being repeated per channel, and the legacy NIO (蔚来) rules have been removed (that channel was dropped in 1.0.1). Never put `-dontoptimize` / `-dontpreverify` in this file: global keep options are forbidden in consumer ProGuard files and fail the AGP 8.x build with `Global keep option -dontoptimize was specified as a consumerProguardFile` (this was the 1.1.4 hotfix).
