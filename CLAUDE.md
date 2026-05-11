# Direnv IntelliJ Plugin

## 项目概述

当前目录是一个独立的 **IntelliJ Platform 插件项目**，使用 **Gradle + Kotlin** 构建。
目标是实现一个支持从 `.envrc` 加载并应用 direnv 环境变量的 IntelliJ 插件。

当前插件信息：

- 插件 ID：`com.example.direnvproclone`
- 插件名称：`Direnv IntelliJ Plugin`

## 技术栈

- IntelliJ Platform 插件，基于 **IntelliJ IDEA Community 2024.1.7** 开发
- Kotlin JVM `1.9.25`
- Gradle IntelliJ Plugin `1.17.4`
- Kotlin Serialization JSON `1.6.3`
- Java Toolchain：**17**

## 构建与测试

在当前目录使用 Gradle Wrapper：

```bash
./gradlew build
./gradlew test
```

常用任务：

```bash
./gradlew runIde
./gradlew buildPlugin
```

生成的可安装插件包：

- `build/distributions/direnv-intellij-plugin-0.1.0.zip`

## 兼容性说明

当前构建配置为：

- `sinceBuild = "241"`
- `untilBuild = ""`

也就是只设置最低兼容版本，不限制最高版本。

## 项目结构

```text
build.gradle.kts
settings.gradle.kts
gradle.properties
src/main/resources/META-INF/plugin.xml
src/main/kotlin/com/example/direnvproclone/
  actions/
  listeners/
  model/
  notifications/
  services/
  util/
src/test/kotlin/com/example/direnvproclone/util/
```

## 已实现功能

### 1. 检测项目根目录 `.envrc`

- 项目打开时检查 `<projectRoot>/.envrc` 是否存在
- 如果存在，会弹出通知，提示可以手动加载

相关文件：

- `src/main/kotlin/com/example/direnvproclone/listeners/ProjectOpenActivity.kt`
- `src/main/kotlin/com/example/direnvproclone/services/DirenvProjectService.kt`

### 2. 右键手动加载 `.envrc`

- 在 Project View 中选中文件名为 `.envrc` 的文件时，会显示 `Load Direnv`
- 点击后会异步加载环境变量

相关文件：

- `src/main/kotlin/com/example/direnvproclone/actions/LoadDirenvAction.kt`
- `src/main/resources/META-INF/plugin.xml`

### 3. 保存后自动重载

- 插件监听文档保存事件
- 当保存的是项目根目录 `.envrc` 时，会自动触发重新加载

相关文件：

- `src/main/kotlin/com/example/direnvproclone/listeners/EnvrcSaveListener.kt`

### 4. 执行 `direnv export json`

插件实际通过命令行调用：

```bash
direnv export json
```

- 输出会被解析成 `Map<String, String>`
- 当前超时时间为 10 秒

相关文件：

- `src/main/kotlin/com/example/direnvproclone/services/DirenvCli.kt`
- `src/main/kotlin/com/example/direnvproclone/util/DirenvJsonParser.kt`
- `src/main/kotlin/com/example/direnvproclone/model/DirenvLoadResult.kt`

### 5. 将环境变量同步到运行配置

- 插件会从 `RunManager` 遍历当前项目中的运行配置
- 对实现了 `CommonProgramRunConfigurationParameters` 的配置，把导入的 direnv 变量合并进环境变量
- 用户手动改过的值会尽量保留，合并逻辑由 `EnvMergeUtil` 负责

相关文件：

- `src/main/kotlin/com/example/direnvproclone/services/DirenvProjectService.kt`
- `src/main/kotlin/com/example/direnvproclone/util/EnvMergeUtil.kt`

### 6. 通知提示

- 加载成功后显示成功通知
- `.envrc` 被 blocked / 需要 `direnv allow` 时显示 warning
- 执行失败、解析失败、找不到根 `.envrc` 时显示 error

相关文件：

- `src/main/kotlin/com/example/direnvproclone/notifications/DirenvNotifier.kt`

## 关键实现说明

### 异步加载

`direnv` 的执行被明确放到了后台线程中，通过 `executeOnPooledThread` 运行，再通过 `invokeLater` 回到 IDE 线程更新状态。
不要把 `direnv` 进程调用重新放回 UI 主线程，否则容易导致 IDEA 卡顿。

### 当前 MVP 范围限制

当前实现是一个 MVP，范围有意收敛：

- 只自动处理 **项目根目录** 的 `.envrc`
- 还没有设置页面
- 还不能自定义 `direnv` 可执行文件路径
- 还没有自动 `allow` / trust 流程
- 还不支持嵌套目录 `.envrc` 解析模型
- 还没有真正的运行时注入扩展

### 当前环境变量应用模型

当前实现方式是：

- **把合并后的环境变量写入已有 Run Configuration 的 envs**

这意味着它还没有使用 `RunConfigurationExtension` 去实现“仅在运行时临时注入环境变量”的模式。

## 测试情况

当前测试只覆盖工具逻辑：

- `DirenvJsonParserTest`
- `EnvMergeUtilTest`

暂时还没有 IntelliJ 集成测试。

## 当前已知验证问题

插件本身可以成功构建，但当前环境里的 sandbox `runIde` 验证过程出现过与核心编译无关的不稳定情况，例如 sandbox 缓存损坏。
如果本地 sandbox 验证不稳定，优先建议把生成的 ZIP 安装到正常的 IDEA 实例中手动测试。

## 后续建议

优先级较高的后续改进方向：

1. 使用 `RunConfigurationExtension` 做真正的运行时环境注入
2. 增加项目服务相关的集成测试
3. 增加设置页，支持 `direnv` 路径和开关配置
4. 补充对更新 IDEA 版本的兼容性验证
5. 如有需要，支持嵌套目录或按工作目录解析 `.envrc`
