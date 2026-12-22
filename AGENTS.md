# AGENTS.md — spring-cloud-easy-create-project

> 本文件是给 AI 编程助手（kscc / ksxc / codex 等）的项目级指令。进入此项目后，AI 助手须遵循此约束。

## 项目概述

`spring-cloud-easy-create-project` 是一个 Spring Boot starter，提供：
1. **Spring Rest 响应输出标准化**：通过 `ResponseBodyAdvice` + `@ControllerAdvice` 统一封装接口返回（status / errorCode / msg / data）。
2. **响应内容国际化**：基于 `LocaleResolver` + `LocaleChangeInterceptor`，按 errorCode 从 `message*.properties` 取文案。

## 双版本线（最高优先级约束）

本项目维护两条**互不兼容**的版本线，改动前必须先确认在哪个分支：

| 版本路线 | 分支 | Spring Boot | Java | 适用对象 |
|---------|------|-------------|------|---------|
| **4.x.x** | `master-boot3_4` | 3.4+ / 4.x | 17+ | Boot 3.4+ 与 4.x 项目（当前主开发线） |
| **1.x.x** | `master` | 2.x | 8+ | 旧 Boot 2.x 项目（仅维护，不新增特性） |

- 新特性、Bug 修复一律在 `master-boot3_4` 开发。
- **禁止**在 `master` 分支上做 4.x 相关改动，反之亦然。
- 改动前先 `git branch` 确认当前分支。

## 兼容性核心约束（4.x.x 路线，改 starter 时必须遵守）

4.x.x 路线的设计目标：**一个 starter JAR 同时跑在 Boot 3.4+ 和 4.x**。为此 starter 改动须遵守：

1. **依赖必须 optional**：`starter/pom.xml` 中所有 Spring / Spring Boot / Jackson / Servlet 依赖必须 `<optional>true</optional>`。**不得**把任何具体 Boot 版本硬依赖写死（否则会锁定消费方 Boot 版本，破坏双版本兼容）。新增第三方依赖前先判断是否必须 optional。
2. **只用 Framework 6/7 共存 API**：starter 代码只能使用在 Spring Framework 6.2 与 7.x 中都存在且未 deprecated 的 API。新增 API 调用前先确认两端兼容。
3. **命名空间 jakarta**：一律用 `jakarta.servlet.*`，禁止 `javax.servlet.*`（1.x.x 路线才用 javax）。
4. **自动配置走 AutoConfiguration.imports**：新增自动配置类须：
   - 类上用 `@AutoConfiguration`（不是 `@Configuration`）。
   - 在 `starter/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中登记类全名（每行一个）。
   - **禁止**新增 `spring.factories`（Boot 3+ 已不支持自动配置注册）。
5. **避免默认 bean 冲突**：starter 内自定义 bean 若与 Boot 默认 bean 同名（如 `localeResolver`），须加 `@AutoConfigureBefore(...)` + `@ConditionalOnMissingBean`，让自定义 bean 先注册、Boot 默认退避。

## 模块结构

```
spring-cloud-easy-create-project/
├── pom.xml                 # 根 pom（parent: spring-boot-starter-parent 3.4.0）
├── starter/                # 核心 starter 模块（发布到 Maven Central 的产物）
│   ├── src/main/java/cc/zenfery/easycreateproject/
│   │   ├── response/       # 响应格式化
│   │   │   ├── CloudResponseAutoConfiguration.java   # @AutoConfiguration + ControllerAdvice + ResponseBodyAdvice
│   │   │   ├── CloudResponseHandler.java             # 响应处理器接口
│   │   │   ├── handler/DefaultCloudResponseHandler.java
│   │   │   ├── handler/CamelBodyCloudResponseHandler.java
│   │   │   ├── ResponseException.java                # 业务异常基类
│   │   │   └── Status.java                            # SUCCESS(0)/ERROR(1)
│   │   └── i18n/          # 国际化
│   │       ├── CloudI18nAutoConfiguration.java       # @AutoConfiguration，CookieLocaleResolver + 拦截器
│   │       └── CloudI18nLocaleChangeInterceptor.java # 扩展 LocaleChangeInterceptor，加 timezone 支持
│   └── src/main/resources/META-INF/spring/
│       └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
├── example/
│   ├── boot2x/            # Boot 2.x 示例（1.x.x 路线，勿动）
│   └── boot4x/            # Boot 3.4.x 示例（4.x.x 路线，jakarta 化）
└── README.md
```

## 编码提示

### 响应处理器
- 新增响应格式：实现 `CloudResponseHandler` 接口，注册为 `@Bean`（消费方侧），starter 的 `CloudResponseAutoConfiguration` 会自动选用自定义实现（找不到才用默认 `DefaultCloudResponseHandler`）。
- `CloudResponseAutoConfiguration` 内有两个内部 `@ControllerAdvice`：`ExceptionHandlerControllerAdvice`（异常兜底）与 `CloudCommonResponseBodyAdvice`（正常返回包装）。改其中一个时注意两者的 request attribute 协作（`_STATUS_`/`_ERRORCODE_`/`_MSG_`）。

### Controller 返回类型提示
- 响应格式化依赖 `ResponseBodyAdvice` 包装返回值。Controller **不要直接返回裸 `String`**——`ResponseBodyAdvice` 把 String 包装成 Map 后，Spring MVC 按声明类型 String 预选 `StringHttpMessageConverter` 会报 cast 错误。返回 `Map<String, Object>` 或具体对象/Record 更稳妥。
- 返回 `Map` 时用 `Map<String, Object>` 而非 `Map<String, String>`：泛型值类型会影响 Jackson 的 MapSerializer 预选，声明为 String 但实际塞 Map 会 cast 失败。

### i18n
- 开启 i18n：消费方配置 `easycreateproject.i18n.enabled=true`，并在 classpath 放 `messages.properties`。
- errorCode 的文案查找逻辑：先按 errorCode 查 `message*.properties`，查不到才用 `ResponseException` 传入的 msg。

## 构建与验证

### 环境要求（4.x.x 路线）
- JDK 17+（开发用，推荐通过 sdkman 管理）
- Maven 3.10+（或用项目自带 mvnw）

### 编译 starter
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17 2>/dev/null || echo ~/.sdkman/candidates/java/17.0.21.0+9-zulu)
cd spring-cloud-easy-create-project
mvn -DskipTests -Dgpg.skip=true -pl starter -am clean install
```
> 注意：根 pom 带 `maven-gpg-plugin`，本机若无 gpg 须加 `-Dgpg.skip=true`。

### 验证双版本兼容
1. **Boot 3.4.x**：`example/boot4x`（parent 为 3.4.0）打包启动，验证 `/hello`、`/hello-exception`、i18n。
2. **Boot 4.x**：临时把 `example/boot4x/pom.xml` 的 parent 改为 `4.2.0`，重新打包启动，重复验证。确认无 `NoSuchMethodError` / `ClassNotFoundException` / `BeanDefinitionOverrideException`。
3. 验证完务必把 example parent 改回 `3.4.0`（基线 example 保持 Boot 3.4.x）。

### 验证接口
```bash
curl -i http://localhost:8080/hello              # 期望 Status: 0，CamelBody 格式
curl -i http://localhost:8080/hello-exception   # 期望 Status: 1，Error-Code: HelloError
curl -i "http://localhost:8080/hello-exception?lang=en_US"  # 验证 locale 拦截器
```

## 发布
- starter 发布到 Maven Central（OSSRH）。发布流程需 gpg 签名与 Sonatype 账号，AI 助手不得自行执行发布，需用户明确指示。
- 版本号规则：4.x.x 路线与 Spring Boot 大版本对齐思路（4.0.0 起步）；1.x.x 路线仅 Boot 2.x 维护。
