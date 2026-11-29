# 简账发行说明

发行构建使用本地 `keystore.properties` 和 `signing/money-release.jks` 签名。
这两个路径已加入 `.gitignore`，不得提交到 GitHub。

## 必须备份

以下文件一旦丢失，将无法为已安装版本发布可覆盖升级的 APK：

- `keystore.properties`
- `signing/money-release.jks`

请将两者离线备份到安全位置。

## 构建发行包

```powershell
$env:JAVA_HOME='E:\Program Files\AS\jbr'
$env:ANDROID_HOME='E:\AndroidSDK'
$env:ANDROID_SDK_ROOT='E:\AndroidSDK'
.\gradlew.bat assembleRelease
```

APK 输出：

```text
app\build\outputs\apk\release\app-release.apk
```

## 验证签名

```powershell
E:\AndroidSDK\build-tools\35.0.0\apksigner.bat verify `
  --verbose --print-certs `
  app\build\outputs\apk\release\app-release.apk
```

当前发行证书 SHA-256：

```text
72e0b16180116dcbc3fd13984339b13cddf46fb4902e82dc02a03904059de6cf
```
