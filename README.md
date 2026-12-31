# mingli-utils-kmp

一个 Kotlin Multiplatform 工具库，为 JVM、JavaScript 与各类 Native 平台提供一致的常用工具 API，包括编解码、字节缓冲区、哈希、密码学安全随机数、Bcrypt 密码哈希、JSON 多实现门面、时间、UUID、网络端点、协程桥接等模块。

## 支持的平台

| 平台 | 目标 |
|---|---|
| JVM | `jvm` |
| Android NDK | `androidNativeX64`、`androidNativeX86`、`androidNativeArm32`、`androidNativeArm64` |
| iOS | `iosX64`、`iosArm64`、`iosSimulatorArm64` |
| macOS | `macosArm64` |
| watchOS | `watchosArm32`、`watchosArm64`、`watchosSimulatorArm64`、`watchosDeviceArm64` |
| tvOS | `tvosArm64`、`tvosSimulatorArm64` |
| Linux | `linuxX64`、`linuxArm64` |
| Windows | `mingwX64` |
| Web | `js` |

## 功能模块

| 包 | 说明 |
|---|---|
| `annotation` | 跨平台注解（`@Schema`、`@SpringComponent` 等） |
| `base` | Base2 / Base10 / Base16 / Base64 / Base64Url / Base64NoPadding / Base91 / Base256 编解码 |
| `bcrypt` | Bcrypt 密码哈希，支持全部版本变体（`$2$`、`$2a$`、`$2b$`、`$2x$`、`$2y$`） |
| `buffer` | 基于 kotlinx-io 的字节缓冲区，支持大小端、枚举字节读写与实体映射 |
| `bytes` | 字节顺序、可变长编码、位标志、字符集等字节工具 |
| `collection` | 集合工具扩展 |
| `concurrent` | 并发工具（`Debouncer` 防抖等） |
| `exception` | 完整的 HTTP 状态异常族与 JSON、网络、缓冲区、编解码异常 |
| `file` | 基于 kotlinx-io 的 `Path` 读写扩展 |
| `hash` | MD2 / MD5 / SHA-1 / SHA-2 / SHA-3 全系哈希 |
| `http` | `MediaType` 等 HTTP 常量 |
| `io` | `SIO` 标准输入输出辅助 |
| `json` | `JsonApi` 统一 JSON 门面（Kotlinx / Jackson2 / Jackson3 / Gson / Fastjson2 / mingli-document 六种实现）、`JsonTypeReference` 泛型类型引用与 `JsonItem` 树模型 |
| `network` | `NetworkAddress` / `NetworkPort` / `NetworkEndpoint` 网络三件套与 Ktor Socket 扩展 |
| `objects` | 对象判空与条件执行扩展 |
| `platform` | 平台桥接（可移植序列化标记等） |
| `random` | `SecureRandom` 密码学安全随机数（各平台原生熵源） |
| `suspend` | 协程桥接：跨平台 `runBlocking`、`TaskQueue` 串行任务队列、`withContext` 扩展 |
| `system` | 系统信息（平台、版本等） |
| `thread` | `GlobalThreadPool` 全局线程池（JVM 限并发 IO 池，其余平台退 Default） |
| `time` | `DateTime`、`DateTimeFormatter` 日期时间工具 |
| `uuid` | 不可变 `UUID` 实现 |

## 快速开始

```kotlin
repositories {
    maven { url = uri("https://repository.mingliqiye.com/repository/maven-releases/") }
    maven { url = uri("https://repository.mingliqiye.com/repository/maven-snapshots/") }
}

dependencies {
    implementation("com.mingliqiye.utils:mingli-utils-kmp:1.0.0-SNAPSHOT")
}
```

## 使用示例

### Bcrypt 密码哈希

```kotlin
import com.mingliqiye.utils.bcrypt.Bcrypt
import com.mingliqiye.utils.bcrypt.BcryptVersion

// 生成哈希（随机盐、默认 $2b$ 变体、cost 10）
val hash = Bcrypt.hash("password")

// 校验密码（常数时间比较，抵抗时序侧信道攻击）
Bcrypt.verify("password", hash)        // true
Bcrypt.verify("wrong-password", hash)  // false

// 指定 cost 与版本变体
val hashA = Bcrypt.hash("password", cost = 0x0C, version = BcryptVersion.V2A)

// 生成 gensalt 与按需重哈希
val salt = Bcrypt.genSalt(0x0A, BcryptVersion.V2B)
Bcrypt.needsRehash(hash, 0x0C)         // cost 低于期望时为 true
```

Bcrypt 实现为纯 Kotlin 手写的 EksBlowfish 算法，与 OpenBSD crypt、crypt_blowfish、jBCrypt 等主流实现的输出完全兼容；密码最长使用 72 个 UTF-8 字节，内嵌 0x00 之后的内容不可达，与 C 语言实现的字符串语义一致。

### 密码学安全随机数

```kotlin
import com.mingliqiye.utils.random.SystemSecureRandom

val bytes = SystemSecureRandom.nextBytes(0x10) // 16 字节安全随机数
```

各平台熵源：JVM 使用 `SecureRandom`，JS 使用 Web Crypto，Linux 使用 `/dev/urandom`，Windows 使用 CNG `BCryptGenRandom`，Apple / Android Native 使用 `arc4random`。

### 哈希

```kotlin
import com.mingliqiye.utils.hash.SHA256

val hex = SHA256.hashHex("hello")
SHA256.verifyHash("hello", hex) // true
```

### Base 编解码

```kotlin
import com.mingliqiye.utils.base.BaseType

val encoded = BaseType.BASE64.encode("hello".encodeToByteArray())
val decoded = BaseType.BASE64.decode(encoded)
```

### UUID

```kotlin
import com.mingliqiye.utils.uuid.UUID

val uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000")
```

### JSON（JsonApi 统一门面）

```kotlin
import com.mingliqiye.utils.json.api.JsonApi
import com.mingliqiye.utils.json.api.KotlinxJsonApi
import com.mingliqiye.utils.json.api.type.JsonTypeReference

val api: JsonApi = KotlinxJsonApi()          // 也可换 JacksonJsonApi / Jackson3JsonApi / GsonJsonApi / FastJson2JsonApi / MingliDocumentJsonApi

val user = api.parse("""{"name":"a","age":1}""", User::class)
val users = api.parse("""[{"name":"a","age":1}]""", JsonTypeReference.of<List<User>>())
val text = api.format(user)
```

### 网络端点

```kotlin
import com.mingliqiye.utils.network.NetworkEndpoint
import com.mingliqiye.utils.network.NetworkAddress
import com.mingliqiye.utils.network.NetworkPort

val endpoint = NetworkEndpoint.of("192.168.1.1:8080")   // 或 "[::1]:443"
val address: NetworkAddress = endpoint.address
val port: NetworkPort = endpoint.port
```

### 协程桥接

```kotlin
import com.mingliqiye.utils.suspend.runBlocking

// JVM / Native 委托平台 runBlocking；JS 平台抛 UnsupportedOperationException
val result = runBlocking { "done" }
```

## 构建

- JDK 17
- Kotlin 2.4.10
- Gradle 9.9.1（使用项目自带 wrapper）

```bash
./gradlew build          # 全量构建（含 KDoc 文档）
./gradlew jvmTest        # 运行 JVM 平台测试
./gradlew ktlintCheck    # 代码风格检查
```

## 许可证

本项目基于 [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0.txt) 发布。

Copyright 2026 张北鸣理计算机软件科技工作室
