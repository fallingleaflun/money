# 简账

一个个人优先、离线优先的 Android 手动记账 App。当前版本聚焦最简单可靠的记账闭环，
不依赖银行或支付平台接入。

## 当前功能

- 手动记录支出和收入
- 新建或编辑支出/收入分类，从常用 Material Design 图标中选图标并自定义图标颜色
- 按使用频率和最近使用排序的快捷分类网格，支持两行快速选择
- 记账金额支持 `+`、`−`、`×`、`÷` 四则运算，并遵循运算优先级
- 按日、周、月、年统计各分类账目
- 使用 Material 3 DatePicker 选择记账日期或统计周期对应日期
- 明细页和统计页支持左右滑动切换上一周期或下一周期
- 全局一键隐藏/显示所有金额
- 青瓷、靛蓝、紫藤、松林、珊瑚、琥珀六套 Material 3 配色
- 跟随系统、浅色、深色三种外观模式，主题选择自动持久化
- JSON 完整备份导入与导出，支持分类、账目和删除状态恢复
- CSV 账目导出，可直接使用 Excel 或 WPS 查看
- 月账目列表按日期分组
- GitHub 私有仓库双向同步
- 分类名称、收支类型、图标、颜色、排序和删除状态随账目一起同步
- 配置完成后每 6 小时自动检查同步，也可手动立即同步
- Room 本地数据库优先，联网失败不影响记账

暂不支持资产账户、预算、生物识别、自动导入账单或账单分享。

## 账本导入与导出

在“设置 → 数据管理”中：

- “导出 JSON”会生成可完整恢复的账本备份。
- “导入 JSON”会把备份与当前账本合并，不会删除现有账目；重复 ID 会合并而不是重复插入。
- “导出 CSV”会生成带 UTF-8 BOM 的表格，包含日期、类型、分类、金额和备注。

JSON 备份不包含 GitHub PAT；PAT 仍只保存在设备 Android Keystore 中。

## 技术栈

- Kotlin 2.0.21
- Jetpack Compose Material 3
- Room、DataStore、WorkManager
- Ktor 3、kotlinx.serialization
- Android API 29–35

## 构建

本机 Android Studio 自带 JDK：

```text
E:\Program Files\AS\jbr
```

Android SDK：

```text
E:\AndroidSDK
```

PowerShell：

```powershell
$env:JAVA_HOME='E:\Program Files\AS\jbr'
$env:ANDROID_HOME='E:\AndroidSDK'
$env:ANDROID_SDK_ROOT='E:\AndroidSDK'
.\gradlew.bat assembleDebug testDebugUnitTest
```

APK 输出：

```text
app\build\outputs\apk\debug\app-debug.apk
```

## GitHub 同步

1. 创建一个只用于简账的 GitHub 私有仓库。
2. 创建 Fine-grained PAT，只授予该仓库的 `Contents: Read and write`。
3. 在 App 的“设置 → GitHub 同步”中填写 owner、仓库名、分支和 PAT。
4. 点击“保存配置”，再点击“立即同步”。

同步文件路径：

```text
money/v1/finance.json
```

PAT 使用 Android Keystore 加密后保存在本机。仓库中的账目 JSON 为明文，因此应使用
私有仓库，并妥善保管 PAT。同步采用实体级更新时间合并；删除账目和分类会保存
tombstone，避免已删除数据在设备间重新出现。

## 验证

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```
