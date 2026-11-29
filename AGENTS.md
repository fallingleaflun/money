# 简账项目协作规范

## Git 提交规范

- 所有提交必须使用 Conventional Commits 格式：
  `<type>(<scope>): <中文摘要>`
- `<type>` 使用 `feat`、`fix`、`refactor`、`test`、`docs`、`build`、`chore`
  等标准类型。
- `<scope>` 使用受影响的模块或功能区域，例如 `ledger`、`categories`、
  `calculator`、`stats`、`sync`、`ui`、`data`、`build`。
- 提交摘要和正文必须使用中文，并写明本次修改的范围、关键行为变化、数据或
  接口影响，以及实际执行过的验证。
- 不得使用含义模糊的摘要，例如“更新代码”“修复问题”或“完成功能”。
- 一个提交应保持单一目的，不得混入无关格式化、生成文件或用户未要求的修改。

推荐格式：

```text
feat(calculator): 增加带四则运算表达式的手动记账

- 增加纯文本金额表达式解析与两位小数金额转换。
- 在记账页提供数字、运算符、退格和清空操作。
- 覆盖运算优先级、除零和非法表达式测试。

验证：
- 执行 `./gradlew.bat testDebugUnitTest`。
```

## 代码边界

- 金额统一以最小货币单位 `Long` 保存，禁止使用浮点数保存账户金额。
- Room 是应用运行时的本地数据源；GitHub 仅存储可合并的 JSON 快照。
- 删除账目和分类使用 tombstone，确保多设备同步时不会复活已删除数据。
- PAT 只允许经 Android Keystore 加密后落盘，不得写入日志、测试夹具或同步文件。

## 构建与验证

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
