package org.leoli.plugin.jpush_flutter_android

import io.flutter.embedding.engine.plugins.FlutterPlugin

/**
 * Plugin registration entry point.
 *
 * Vendor-channel dependencies, repositories, and manifest placeholders are configured by the
 * Gradle script. No Dart API or MethodChannel is required, so this class only preserves Flutter
 * plugin registration.
 */
class JPushFlutterAndroidPlugin : FlutterPlugin {
    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) = Unit

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) = Unit
}
