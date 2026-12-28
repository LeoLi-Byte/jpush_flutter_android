import org.gradle.api.Action
import org.gradle.api.Project
import org.yaml.snakeyaml.Yaml

val flutterProjectDir = rootProject.projectDir.parentFile
val cfg: Map<String, Any?> =
    Yaml().load<Map<String, Any?>>(flutterProjectDir.resolve("pubspec.yaml").readText()).orEmpty()

// Kotlin DSL is statically typed. These helpers emulate Groovy safe-access expressions
// such as cfg.jpush_android?.huawei?.enable.
fun Map<*, *>?.section(key: String): Map<*, *>? = this?.get(key) as? Map<*, *>

// Match Groovy's `String x = value`: SnakeYAML parses unquoted numeric app IDs and keys
// (Xiaomi, vivo, Honor, etc.) as Int/Long/BigInteger. Groovy converts them implicitly,
// while `as? String` would return null.
fun Map<*, *>?.string(key: String): String = this?.get(key)?.toString().orEmpty()

fun Map<*, *>?.flag(key: String): Boolean = this?.get(key) as? Boolean ?: false

val jPushAndroid = cfg.section("jpush_android")

// JPush settings
val jPushAppKey: String = jPushAndroid.string("app_key")
val jPushChannel: String = jPushAndroid.string("channel")

// Vendor-channel settings: parse each section once and reuse its enable flag and values.
val huawei = jPushAndroid.section("huawei")
val xiaomi = jPushAndroid.section("xiaomi")
val meizu = jPushAndroid.section("meizu")
val vivo = jPushAndroid.section("vivo")
val oppo = jPushAndroid.section("oppo")
val honor = jPushAndroid.section("honor")

val jPushHuaweiEnable: Boolean = huawei.flag("enable")
val jPushXiaomiEnable: Boolean = xiaomi.flag("enable")
val jPushXiaomiAppKey: String = xiaomi.string("app_key")
val jPushXiaomiAppId: String = xiaomi.string("app_id")
val jPushMeiZuEnable: Boolean = meizu.flag("enable")
val jPushMeiZuAppKey: String = meizu.string("app_key")
val jPushMeiZuAppId: String = meizu.string("app_id")
val jPushVivoEnable: Boolean = vivo.flag("enable")
val jPushVivoAppKey: String = vivo.string("app_key")
val jPushVivoAppId: String = vivo.string("app_id")
val jPushOppoEnable: Boolean = oppo.flag("enable")
val jPushOppoAppKey: String = oppo.string("app_key")
val jPushOppoAppId: String = oppo.string("app_id")
val jPushOppoAppSecret: String = oppo.string("app_secret")
val jPushHonorEnable: Boolean = honor.flag("enable")
val jPushHonorAppId: String = honor.string("app_id")

group = "org.leoli.plugin.jpush_flutter_android"
version = "1.1.7"

buildscript {
    fun channelEnabled(pubspecText: String, channel: String): Boolean {
        val lines = pubspecText.lineSequence().iterator()
        val header = Regex("""^(\s*)${Regex.escape(channel)}\s*:\s*(?:#.*)?$""")
        var blockIndent = -1
        while (lines.hasNext()) {
            val line = lines.next()
            val match = header.matchEntire(line)
            if (match != null) {
                blockIndent = match.groupValues[1].length
                break
            }
        }
        if (blockIndent < 0) return false

        var childIndent = -1
        while (lines.hasNext()) {
            val line = lines.next()
            if (line.isBlank() || line.trimStart().startsWith("#")) continue
            val indent = line.indexOfFirst { !it.isWhitespace() }.let { if (it < 0) 0 else it }
            if (indent <= blockIndent) break
            if (childIndent < 0) childIndent = indent
            if (indent != childIndent) continue
            if (Regex("""^enable\s*:""").containsMatchIn(line.trimStart())) {
                return Regex("""^enable\s*:\s*true\b""").containsMatchIn(line.trimStart())
            }
        }
        return false
    }

    val pubspecText = rootProject.projectDir.parentFile!!.resolve("pubspec.yaml").readText()
    val huaweiEnabled = channelEnabled(pubspecText, "huawei")
    val honorEnabled = channelEnabled(pubspecText, "honor")

    val kotlinVersion = "2.2.20"
    repositories {
        google()
        mavenCentral()
        if (huaweiEnabled) maven { url = uri("https://developer.huawei.com/repo/") }
        if (honorEnabled) maven { url = uri("https://developer.hihonor.com/repo") }
    }

    dependencies {
        classpath("com.android.tools.build:gradle:8.11.1")
        classpath("org.yaml:snakeyaml:2.6")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
        if (huaweiEnabled) classpath("com.huawei.agconnect:agcp:1.9.1.301")
    }
}

rootProject.allprojects {
    repositories {
        google()
        mavenCentral()
        if (jPushHuaweiEnable) maven { url = uri("https://developer.huawei.com/repo/") }
        if (jPushHonorEnable) maven { url = uri("https://developer.hihonor.com/repo") }
    }
}

// ==================== Placeholder values ====================

val placeholdersToInject = linkedMapOf<String, String>()
if (jPushAppKey.isNotEmpty()) placeholdersToInject["JPUSH_APPKEY"] = jPushAppKey
if (jPushChannel.isNotEmpty()) placeholdersToInject["JPUSH_CHANNEL"] = jPushChannel
if (jPushXiaomiAppKey.isNotEmpty()) placeholdersToInject["XIAOMI_APPKEY"] = jPushXiaomiAppKey
if (jPushXiaomiAppId.isNotEmpty()) placeholdersToInject["XIAOMI_APPID"] = jPushXiaomiAppId
if (jPushMeiZuAppKey.isNotEmpty()) placeholdersToInject["MEIZU_APPKEY"] = "MZ-${jPushMeiZuAppKey}"
if (jPushMeiZuAppId.isNotEmpty()) placeholdersToInject["MEIZU_APPID"] = "MZ-${jPushMeiZuAppId}"
if (jPushVivoAppKey.isNotEmpty()) placeholdersToInject["VIVO_APPKEY"] = jPushVivoAppKey
if (jPushVivoAppId.isNotEmpty()) placeholdersToInject["VIVO_APPID"] = jPushVivoAppId
if (jPushOppoAppKey.isNotEmpty()) placeholdersToInject["OPPO_APPKEY"] = "OP-${jPushOppoAppKey}"
if (jPushOppoAppId.isNotEmpty()) placeholdersToInject["OPPO_APPID"] = "OP-${jPushOppoAppId}"
if (jPushOppoAppSecret.isNotEmpty()) placeholdersToInject["OPPO_APPSECRET"] =
    "OP-${jPushOppoAppSecret}"
if (jPushHonorAppId.isNotEmpty()) placeholdersToInject["HONOR_APPID"] = jPushHonorAppId

// ==================== Inject placeholders into every app variant ====================

// Kotlin DSL is statically typed, and AGP's legacy variant classes are not on this
// script's compile classpath. The helpers below emulate the original Groovy script's
// dynamic dispatch (metaClass.respondsTo / hasProperty / dynamic property reads plus
// reflective putAll / all calls), so the source never references deprecated AGP types
// directly and needs no @Suppress("UNCHECKED_CAST") because generic casts are avoided.
fun Any?.groovyRespondsTo(methodName: String): Boolean {
    if (this == null) return false
    return this.javaClass.methods.any { it.name == methodName }
}

fun Any?.groovyHasProperty(propertyName: String): Boolean {
    if (this == null) return false
    val capitalized = propertyName.replaceFirstChar { it.uppercase() }
    if (this.javaClass.methods.any { it.parameterCount == 0 && (it.name == "get$capitalized" || it.name == "is$capitalized") }) {
        return true
    }
    var clazz: Class<*>? = this.javaClass
    while (clazz != null) {
        if (clazz.declaredFields.any { it.name == propertyName }) return true
        clazz = clazz.superclass
    }
    return false
}

fun Any?.groovyGetProperty(propertyName: String): Any? {
    if (this == null) return null
    if (this is Map<*, *> && this.containsKey(propertyName)) return this[propertyName]
    val capitalized = propertyName.replaceFirstChar { it.uppercase() }
    this.javaClass.methods.firstOrNull { it.parameterCount == 0 && it.name == "get$capitalized" }
        ?.let { return it.invoke(this) }
    this.javaClass.methods.firstOrNull { it.parameterCount == 0 && it.name == "is$capitalized" }
        ?.let { return it.invoke(this) }
    var clazz: Class<*>? = this.javaClass
    while (clazz != null) {
        val declaringClass: Class<*> = clazz!!
        declaringClass.declaredFields.firstOrNull { it.name == propertyName }?.let {
            it.isAccessible = true
            return it.get(this)
        }
        clazz = declaringClass.superclass
    }
    throw IllegalStateException("Unable to read property: $propertyName")
}

// Reflectively call putAll(Map) on the returned map and all(Action) on
// DomainObjectCollection, avoiding casts from Any? to generic types. No
// @Suppress("UNCHECKED_CAST") is required at call sites.
fun Any?.groovyPutAll(propertyName: String, values: Map<*, *>) {
    groovyGetProperty(propertyName)?.let { target ->
        target.javaClass.getMethod("putAll", Map::class.java).invoke(target, values)
    }
}

fun Any?.groovyAllAction(propertyName: String, action: Action<*>) {
    groovyGetProperty(propertyName)?.let { target ->
        target.javaClass.getMethod("all", Action::class.java).invoke(target, action)
    }
}

/**
 * Injects placeholders for a single variant, including the dynamic JPUSH_PKGNAME.
 * @param variant application variant (ApplicationVariant)
 * @param placeholders base placeholder map without JPUSH_PKGNAME
 */
fun injectPlaceholdersForVariant(variant: Any, placeholders: Map<String, String>) {
    val combinedPlaceholders = LinkedHashMap<String, Any?>()
    combinedPlaceholders["JPUSH_PKGNAME"] = variant.groovyGetProperty("applicationId")?.toString()
    combinedPlaceholders.putAll(placeholders)

    var set = false

    // Strategy 1: use variant.manifestPlaceholders directly.
    try {
        if (variant.groovyRespondsTo("getManifestPlaceholders") || variant.groovyHasProperty("manifestPlaceholders")) {
            variant.groovyPutAll("manifestPlaceholders", combinedPlaceholders)
            set = true
        }
    } catch (e: Exception) {
        println("JPush: strategy 1 failed - ${e.message}")
    }

    // Strategy 2: use variant.mergedFlavor.manifestPlaceholders.
    if (!set) {
        try {
            if (variant.groovyHasProperty("mergedFlavor") && variant.groovyGetProperty("mergedFlavor") != null) {
                variant.groovyGetProperty("mergedFlavor")!!
                    .groovyPutAll("manifestPlaceholders", combinedPlaceholders)
                set = true
            }
        } catch (e: Exception) {
            println("JPush: strategy 2 failed - ${e.message}")
        }
    }

    // Strategy 3: iterate over outputs.
    if (!set) {
        try {
            (variant.groovyGetProperty("outputs") as Iterable<*>).forEach { output ->
                if (output.groovyHasProperty("manifestPlaceholders") && output.groovyGetProperty("manifestPlaceholders") != null) {
                    output.groovyPutAll("manifestPlaceholders", combinedPlaceholders)
                    set = true
                }
            }
        } catch (e: Exception) {
            println("JPush: strategy 3 failed - ${e.message}")
        }
    }

    if (!set) println("JPush: warning - unable to set placeholders for variant ${variant.groovyGetProperty("name")}; check the AGP version")
}

/**
 * Injects placeholders into manifestPlaceholders for the specified Android app module.
 * Prefers iterating applicationVariants reflectively (each variant's
 * mergedFlavor.manifestPlaceholders), then falls back to defaultConfig.manifestPlaceholders.
 * @param module application module (Project)
 * @param placeholders base placeholder map without JPUSH_PKGNAME; the caller builds it beforehand
 */
fun injectPlaceholdersForModule(module: Project, placeholders: Map<String, String>) {
    val androidExt = module.extensions.findByName("android")
    if (androidExt == null) {
        println("JPush: module ${module.path} has no Android extension; skipping")
        return
    }

    // Case 1: the module has applicationVariants (newer AGP).
    if (androidExt.groovyHasProperty("applicationVariants")) {
        androidExt.groovyAllAction(
            "applicationVariants",
            Action<Any> { injectPlaceholdersForVariant(this, placeholders) })
    }

    // Case 2: no applicationVariants (older AGP; already filtered to app modules),
    // so fall back to defaultConfig.
    else if (androidExt.groovyGetProperty("defaultConfig")
            ?.groovyGetProperty("manifestPlaceholders") != null
    ) {
        // Try to read applicationId from defaultConfig.
        var appId: String? = null
        val defaultConfig = androidExt.groovyGetProperty("defaultConfig")
        if (defaultConfig.groovyHasProperty("applicationId")) appId =
            defaultConfig.groovyGetProperty("applicationId") as String?

        val combinedPlaceholders = LinkedHashMap<String, Any?>()
        if (appId != null) combinedPlaceholders["JPUSH_PKGNAME"] = appId
        combinedPlaceholders.putAll(placeholders)

        defaultConfig.groovyPutAll("manifestPlaceholders", combinedPlaceholders)
    } else {
        println("JPush: error - unable to access applicationVariants or defaultConfig.manifestPlaceholders")
    }
}

if (placeholdersToInject.isNotEmpty()) {
    gradle.projectsEvaluated {
        rootProject.allprojects(Action<Project> {
            val subproject = this
            if (subproject.name == "app" || subproject.path == ":app") {
                if (subproject.plugins.hasPlugin("com.android.application")) {
                    injectPlaceholdersForModule(subproject, placeholdersToInject)
                } else {
                    println("JPush: project ${subproject.path} is not an Android application module; skipping")
                }
            }
        })
    }
}

// ==================== End of placeholder injection ====================

plugins {
    id("com.android.library")
    id("kotlin-android")
}

if (jPushHuaweiEnable) apply { plugin("com.huawei.agconnect") }

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

android {
    namespace = "org.leoli.plugin.jpush_flutter_android"

    compileSdk = 36

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        minSdk = 24

        // Consumer rules are packaged with the library and applied to the host APK.
        consumerProguardFiles("proguard-rules.pro")
    }
}

dependencies {
    val jPushVersion = "6.3.1"

    // Huawei vendor channel
    if (jPushHuaweiEnable) implementation("cn.jiguang.sdk.plugin:huawei:${jPushVersion}")

    // Xiaomi vendor channel
    if (jPushXiaomiEnable) implementation("cn.jiguang.sdk.plugin:xiaomi:$jPushVersion")

    // Meizu vendor channel
    if (jPushMeiZuEnable) implementation("cn.jiguang.sdk.plugin:meizu:$jPushVersion")

    // vivo vendor channel
    if (jPushVivoEnable) implementation("cn.jiguang.sdk.plugin:vivo:$jPushVersion")

    // OPPO vendor channel
    if (jPushOppoEnable) {
        implementation("cn.jiguang.sdk.plugin:oppo:$jPushVersion")
        implementation("com.google.code.gson:gson:2.10.1")
        implementation("androidx.annotation:annotation:1.1.0")
    }

    // Honor vendor channel
    if (jPushHonorEnable) implementation("cn.jiguang.sdk.plugin:honor:$jPushVersion")
}
