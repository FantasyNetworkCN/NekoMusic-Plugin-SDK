# NekoMusic Plugin SDK

NekoMusic 插件开发 API、示例插件与公开 Maven 仓库。

## 直接拉取

公开 Maven 仓库：

```text
https://fantasynetworkcn.github.io/NekoMusic-Plugin-SDK/
```

坐标：

```text
cn.nekocore.nekomusic:plugin-api:1.0.0
```

### Maven

```xml
<repositories>
  <repository>
    <id>nekomusic-plugin-sdk</id>
    <url>https://fantasynetworkcn.github.io/NekoMusic-Plugin-SDK/</url>
  </repository>
</repositories>

<dependency>
  <groupId>cn.nekocore.nekomusic</groupId>
  <artifactId>plugin-api</artifactId>
  <version>1.0.0</version>
  <scope>provided</scope>
</dependency>
```

### Gradle

```kotlin
repositories {
    maven("https://fantasynetworkcn.github.io/NekoMusic-Plugin-SDK/")
}

dependencies {
    compileOnly("cn.nekocore.nekomusic:plugin-api:1.0.0")
}
```

`provided` / `compileOnly` 很重要：插件打包时不能把 NekoMusic API 或后端 JAR 一起打进去。

## 模块

```text
plugin-api/          插件 API，普通插件只需要这个
examples/hello-plugin/ 最小示例插件
pages/               公开 Maven 仓库的首页
```

## 与 NekoMusic 主仓库同步

`plugin-api/src/main/java/com/neko/music/plugin/api/` 是 NekoMusic 后端插件 API 的镜像。
主仓库对应目录：

```text
https://github.com/FantasyNetworkCN/NekoMusic/tree/main/backend/src/main/java/com/neko/music/plugin/api
```

修改插件 API、Hook、路由、事件、调度器或插件开发契约时，必须同时更新两个仓库，并在本仓库执行：

```bash
mvn -B verify
git push origin main
```

破坏性 API 变更必须提升 `plugin-api` 版本，并同步调整插件清单中的 `apiVersion`。

## 示例插件

```bash
mvn -B verify
mvn -B -pl examples/hello-plugin -am package
```

构建产物：

```text
examples/hello-plugin/target/hello-plugin.jar
```

上传到 NekoMusic 后台「插件管理」即可热加载。

示例插件注册的接口：

```text
/api/plugin/hello-plugin/hello
```

## JAR 格式

```text
my-plugin.jar
├── neko-plugin.json
└── com/example/MyPlugin.class
```

`neko-plugin.json`：

```json
{
  "apiVersion": 1,
  "id": "my-plugin",
  "name": "My Plugin",
  "version": "1.0.0",
  "mainClass": "com.example.MyPlugin",
  "description": "示例插件",
  "author": "NekoCore"
}
```

## 完整后端权限

插件运行在 NekoMusic 后端同一个 JVM 中，拥有完整 Java 权限。只使用 `plugin-api` 时不需要后端 JAR；
如果插件直接调用 `com.neko.music.service.*`、`Main` 或其他后端内部类，编译时需要额外 `compileOnly`
对应的后端 JAR，但运行时由 NekoMusic 宿主提供，不能打进插件。

## 发布

- 推送 `v*` tag 或手动运行 **Publish Maven Repository**，会发布到 GitHub Pages 公共 Maven 仓库。
- 手动运行 **Publish GitHub Packages**，会同时发布到 GitHub Packages。

当前版本为 `1.0.0`，对应插件清单中的 `apiVersion: 1`。
