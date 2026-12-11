# NekoMusic Plugin SDK

NekoMusic 插件开发 API、示例插件与公开 Maven 仓库。

## 直接拉取

公开 Maven 仓库：

```text
https://fantasynetworkcn.github.io/NekoMusic-Plugin-SDK/
```

坐标：

```text
cn.nekocore.nekomusic:plugin-api:1.0.3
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
  <version>1.0.3</version>
  <scope>provided</scope>
</dependency>
```

### Gradle

```kotlin
repositories {
    maven("https://fantasynetworkcn.github.io/NekoMusic-Plugin-SDK/")
}

dependencies {
    compileOnly("cn.nekocore.nekomusic:plugin-api:1.0.3")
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

## 路由

相对路由会自动挂到插件命名空间：

```java
context.routes().get("/hello", handler);
// GET /api/plugin/my-plugin/hello
```

需要固定路径时使用绝对路由：

```java
context.routes().getAbsolute("/api/ad", handler);
```

绝对路由由宿主统一分派，不需要操作 Jetty；插件卸载时自动移除。`/api/admin`、`/api/plugin`、
`/sso`、`/update` 为保留路径，插件不能覆盖。

## 数据库

插件 API 暴露标准 JDBC `DataSource`，无需依赖后端内部类：

```java
try (var connection = context.dataSource().getConnection();
     var statement = connection.prepareStatement("SELECT 1")) {
    statement.execute();
}
```

连接池由 NekoMusic 管理，插件不得关闭返回的 `DataSource` 或全局连接池。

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
  "version": "1.0.3",
  "mainClass": "com.example.MyPlugin",
  "description": "示例插件",
  "author": "NekoCore",
  "admin": {
    "title": "示例设置",
    "icon": "settings",
    "page": "web/index.html"
  }
}
```

`admin.page` 可选，必须是 JAR 内的 HTML 相对路径。声明后后台「运营」会新增插件页面入口，
页面资源通过管理员鉴权接口读取；同目录下的 CSS / JS / 图片可作为相对资源加载。

## 插件后台设置

插件设置页与后台 API 必须使用宿主鉴权：

```java
if (!context.admin().requireAdmin(request, response)) {
    return;
}
```

`context.admin().adminUserId(request)` 与 `adminUsername(request)` 可读取当前管理员身份。
不要自行解析前端传入的角色字段。

## 曲库入库

插件取得音频、封面与歌词后，必须通过宿主入库服务写入曲库：

```java
var result = context.musicIngest().ingest(new PluginMusicIngest.Request(
        audioFile,
        coverFile,
        title,
        artist,
        album,
        language,
        tags,
        durationSeconds,
        null,
        false,
        lyricsContent,
        "lrc"
));
```

宿主负责音频校验、内容过滤、去重、文件落盘、数据库写入与检索索引刷新。插件不得直接写
`music`、`lyrics` 或媒体目录。

## 外部曲目 Fetch Hook

歌单导入未命中站内曲库时，主站会调用：

```text
com.neko.music.service.ExternalFetchBridge.fetch(ExternalFetchRequest, ExternalFetchProgress)
```

插件可在 `before` 阶段接管并替换返回值：

```java
context.hooks()
        .target("com.neko.music.service.ExternalFetchBridge")
        .method("fetch", ExternalFetchRequest.class, ExternalFetchProgress.class)
        .before(call -> HookResult.replace(fetchAndIngest(
                (ExternalFetchRequest) call.arguments()[0],
                (ExternalFetchProgress) call.arguments()[1])))
        .install();
```

## 完整后端权限

插件运行在 NekoMusic 后端同一个 JVM 中，拥有完整 Java 权限。只使用 `plugin-api` 时不需要后端 JAR；
如果插件直接调用 `com.neko.music.service.*`、`Main` 或其他后端内部类，编译时需要额外 `compileOnly`
对应的后端 JAR，但运行时由 NekoMusic 宿主提供，不能打进插件。

## 发布

- 推送 `main` 或手动运行 **Publish Maven Repository**，会发布到 GitHub Pages 公共 Maven 仓库。
- `v*` tag 用于标记版本和创建 GitHub Release。
- 手动运行 **Publish GitHub Packages**，会同时发布到 GitHub Packages。

当前版本为 `1.0.3`，对应插件清单中的 `apiVersion: 1`。
