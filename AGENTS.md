# AGENTS.md — SlimefunAccelerator

给在本仓库工作的 AI / 协作者的实操指南，动手前先读完。

## 1. 项目概况

Slimefun4 机器加速附属：读取 `accelerates.yml` 配置，通过监听器对指定机器区块进行加速（额外 ticker / 计时干预），并提供配置重载、查询 ID 等管理命令。

- Bukkit 插件名：`SlimefunAccelerator`（见 `src/main/resources/plugin.yml`）
- 主类：`com.balugaq.slimefunaccelerator.implementation.SlimefunAccelerator`
- 依赖（plugin.yml）：`Slimefun（强依赖），GuizhanLibPlugin（软依赖）`
- Issue 跟踪：<https://github.com/balugaq/SlimefunAccelerator/issues>

## 2. 技术栈与构建

- **构建系统**：Gradle（Kotlin DSL，`build.gradle.kts` + `gradle/libs.versions.toml`），由 Maven 迁移而来（`pom.xml` 已删除）。
- **Java 版本**：`options.release = 21`（编译 Java 21 字节码），运行环境建议 Java 21+。
- **构建命令**：`./gradlew clean build`（本地可用系统 `gradle clean build --console=plain`）。
- **产物**：`build/libs/SlimefunAccelerator-<version>.jar`（shadowJar 产物，已注入版本号），`build/libs/` 之外的 `original`/旧 `target/` 文件不可部署。
- **版本号唯一来源**：`gradle.properties` 的 `version=`，`release.yml` 据此打 `v<version>` 标签发版。
- **plugin.yml 占位符**：为 `${version}`，由 `processResources` 的 `expand(...)` 注入，不要手填固定版本号。

## 3. 代码结构

```
├── src/main/java/com/balugaq/slimefunaccelerator/
│   ├── api/  (2 类) — AcceleratorSettings, Language
│   │   └── 子包: annotations, enums, utils
│   ├── core/  (0 类)
│   │   └── 子包: commands, listeners, managers, services
│   ├── implementation/  (1 类) — SlimefunAccelerator
```

资源文件：`accelerates.yml`、`config.yml`、`lang/en-US.yml`、`lang/zh-CN.yml`、`plugin.yml`

### 核心模块

- `core/listeners/Accelerator`、`ExtraTickerCNVersion`：机器加速实现。
- `api/utils/Accelerates` 与 `core/managers/AcceleratesLoader`：加速配置的解析与加载。
- 主命令：`/slimefunaccelerator`（别名 `/sa`、`/accelerator`）。
- 配置键：`auto-update`、`build-station`、`config-version`、`debug`；加速规则在 `accelerates.yml`。

## 4. 依赖与红线

- Slimefun 相关 API 一律通过 `SlimefunAddon` 规范注册；硬依赖写 `depend`，可选联动写 `softdepend`。
- 当前 Gradle 编译依赖：spigot-api 1.17、Slimefun4 2025.1、GuizhanLibPlugin 1.7.6（均 compileOnly）、bstats-bukkit、ByteBuddy、Lombok。修改依赖请先更新 `gradle/libs.versions.toml`，不要在 `build.gradle.kts` 里硬写坐标。
- `compileJava.options.release` 与 Lombok 版本（当前 1.18.48）需与构建 JDK 匹配；旧 Lombok（<1.18.36）在高版本 JDK 上会注解处理失效。
- 提交前本地验收至少跑通 `gradle clean build`；不要把 `build/`、`.gradle/`、`run/`、`server/` 等产物提交进 git。
- 本仓库的 CI 包含 `build.yml`、`release.yml`、`test-compatibility.yml`，修改 workflow 后确保 `./gradlew` 前有 `chmod +x gradlew`。
