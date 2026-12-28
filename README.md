# jpush_flutter_android

[![pub package](https://img.shields.io/pub/v/jpush_flutter_android)](https://pub.dev/packages/jpush_flutter_android)
[![GitHub license](https://img.shields.io/github/license/LeoLi-Byte/jpush_flutter_android?label=协议&style=flat-square)](https://github.com/LeoLi-Byte/jpush_flutter_android/blob/main/LICENSE)

集成极光推送 Android 厂商通道 SDK。无独立 Dart API，推送功能请配合 [`jpush_flutter`](https://pub.dev/packages/jpush_flutter) 使用。

## 版本对应

| jpush_flutter | jpush_flutter_android |
|---------------|-----------------------|
| 3.6.1+        | 1.1.8                 |
| 3.6.0+        | 1.1.5                 |
| 3.5.8+        | 1.1.4                 |
| 3.5.7+        | 1.1.0                 |
| 3.4.8+        | 1.0.2                 |
| 3.4.5+        | 1.0.1                 |
| 3.4.3+        | 0.0.10                |
| 3.3.8+        | 0.0.9                 |
| 3.3.2+        | 0.0.7-0.0.8           |
| 3.2.4-3.3.1   | 0.0.5-0.0.6           |
| 3.2.0-3.2.3   | 0.0.4                 |
| 3.1.9         | **不建议使用**        |
| 3.1.8         | 0.0.3                 |
| 3.0.9-3.1.7   | 0.0.1-0.0.2           |

## 快速开始

在 `pubspec.yaml` 中添加依赖和厂商通道配置：

```yaml
dependencies:
  jpush_flutter: ^latest_version
  jpush_flutter_android: ^latest_version

jpush_android:
  app_key: xxx
  channel: xxx # 一般可填写 developer-default
  huawei:
    enable: true
  xiaomi:
    enable: true
    app_key: xxx
    app_id: xxx
  meizu:
    enable: true
    app_key: xxx # 无需添加 MZ- 前缀
    app_id: xxx # 无需添加 MZ- 前缀
  vivo:
    enable: true
    app_key: xxx
    app_id: xxx
  oppo:
    enable: true
    app_key: xxx # 无需添加 OP- 前缀
    app_id: xxx # 无需添加 OP- 前缀
    app_secret: xxx # 无需添加 OP- 前缀
  honor:
    enable: true
    app_id: xxx
```

执行 `flutter pub get`。各通道 `enable` 默认 `false`，插件仅引入已启用的通道，并自动注入 Manifest 占位符，无需修改宿主 Manifest 或 Gradle。

> 除华为外，通道启用后必须填写所需参数，否则 Manifest 合并失败。魅族 `MZ-`、OPPO `OP-` 前缀由插件自动添加。

### 华为通道

参考[参数申请指南](https://docs.jiguang.cn/jpush/client/Android/android_3rd_param#%E5%8D%8E%E4%B8%BA%E5%8F%82%E6%95%B0%E8%8E%B7%E5%8F%96)获取 `agconnect-services.json`，放到宿主 `android/app` 目录。

## 其他配置

- **混淆**：规则已随插件自动合并，无需额外配置。`1.1.3` 及以下版本在 AGP 8.x 下可能因 `-dontoptimize` / `-dontpreverify` 构建失败，请升级至 `1.1.4+`，且不要再手动添加这两个全局选项。
- **权限**：由 JPush 及各厂商 SDK 的 Manifest 自动合并。
- **Maven 仓库**：极光仓库和 JPush/JCore 依赖由 `jpush_flutter` 引入。若使用 `FAIL_ON_PROJECT_REPOS`，需在 settings 中自行添加 `https://maven.jiguang.cn/nexus/content/repositories/releases/`。
- **旧版本**：`1.0.0` 以下需参考对应版本文档手动配置 Manifest 占位符，当前版本无需处理。

## 官方文档

- [厂商通道参数申请](https://docs.jiguang.cn/jpush/client/Android/android_3rd_param)
- [厂商通道 SDK 集成](https://docs.jiguang.cn/jpush/client/Android/android_3rd_guide)
- [厂商通道回执配置](https://docs.jiguang.cn/jpush/client/Android/android_callback)
- [厂商限额及 QPS 限制](https://docs.jiguang.cn/jpush/client/Android/android_3rd_qps)
- [厂商消息分类](https://docs.jiguang.cn/jpush/client/Android/android_channel_id)
