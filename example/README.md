# jpush_flutter_android example

演示如何通过 `jpush_android` 配置块集成 JPush Android 厂商通道。

## 运行

1. 在 `pubspec.yaml` 的 `jpush_android` 中填入需要启用的厂商参数；不需要的通道保持 `enable: false`。
2. 启用华为通道时，将 `agconnect-services.json` 放到 `android/app/` 目录。
3. 执行 `flutter pub get` 和 `flutter run`。

推送初始化、别名、标签、通知和其他推送能力请使用配套的 [`jpush_flutter`](https://pub.dev/packages/jpush_flutter)，本插件不提供独立的 Dart API。
