# spring-cloud-easy-create-project
基于 spring cloud ，快速创建项目的基础包。

[TOC]

## 版本线说明

本项目维护两条版本线：

| 版本路线 | Spring Boot 兼容范围 | Java 基线 | 分支 | 说明 |
|---------|---------------------|-----------|------|------|
| **4.x.x** | Spring Boot **3.4+ / 4.x** | Java 17+ | `master-boot3_4` | 当前主开发线，一个 starter 版本同时兼容 Boot 3.4+ 与 4.x |
| **1.x.x** | Spring Boot **2.x** | Java 8+ | `master` | 旧版本，仅供 Boot 2.x 项目使用，不再新增特性 |

> 4.x.x 路线的核心思路：starter 中所有 Spring/Boot/Jackson 依赖声明为 `optional`，由消费方决定 Boot 版本，编译基线选 Boot 3.4.x（Spring Framework 6.2），仅使用 Framework 6/7 共存 API。

## 1、支持的功能
- Spring Rest 响应输出标准化。
- 响应内容国际化工具。

## 2、快速开始
### 2.1、 引入包到项目中

**4.x.x（Spring Boot 3.4+ / 4.x）**：
```xml
<dependency>
    <groupId>cc.zenfery</groupId>
    <artifactId>spring-cloud-easy-create-project-starter</artifactId>
    <version>4.0.0</version>
</dependency>
```
gradle 方式引入
```gradle
dependencies {
    implementation 'cc.zenfery:spring-cloud-easy-create-project-starter:4.0.0'
}
```

**1.x.x（Spring Boot 2.x，旧项目回退用）**：
```xml
<dependency>
    <groupId>cc.zenfery</groupId>
    <artifactId>spring-cloud-easy-create-project-starter</artifactId>
    <version>1.1.3</version>
</dependency>
```

### 2.2、响应输出标准化
该功能可以帮助采用 Spring Cloud 项目，提供的接口服务统一格式化输出。
引入包后，默认开启响应输出标准化；开启后，默认采用`DefaultCloudResponseHandler`来进行格式化输出。
- 正确响应
```java
  @GetMapping("/hello")
  public Map<String, Object> hello(){
    Map<String, Object> result = new HashMap<>();
    result.put("hello", "hello world! curr time: " + new Date());
    return result;
  }
```
请求输出：
```bash
http http://localhost:8080/hello

HTTP/1.1 200
Status: 0

{
    "hello": "hello world! curr time: Fri Dec 30 11:11:29 CST 2022"
}
```

- 异常响应
```java
  @GetMapping("/hello-exception")
  public String helloException(){
    throw new ResponseException("HelloError", "Sorry, Hello Exception happen!!!");
  }
```
请求输出：
```bash
http http://localhost:8080/hello-exception

HTTP/1.1 500
Error-Code: HelloError
Status: 1

{
    "errorCode": "HelloError",
    "msg": "Sorry, Hello Exception happen!!!",
    "status": 1
}
```

## 3、核心功能
### 3.1、Spring Rest 响应输出标准化
### 3.1.1、 开启/关闭响应自动格式化
- 开启响应自动格式化  
引入包后，默认开启响应自动格式化功能；或显式地指定配置，进行开启。
```properties
easycreateproject.response.enabled = true
```

- 关闭响应自动格式化  
若需要关闭该功能，需要增加配置
```properties
easycreateproject.response.enabled = false
```

### 3.1.2、跳过响应格式化的路径
默认跳过 actuator / springdoc(swagger) / webjars 等端点，不接管其响应格式。若有业务接口（如原始透传、二进制下载等）不希望被格式化，可配置 `exclude-paths` 追加跳过路径，支持 Spring `AntPathMatcher` 通配表达式，逗号分隔：

```properties
# 在内置默认基础上追加跳过路径
easycreateproject.response.exclude-paths = /api/raw/**,/v3/export/**

# 关闭内置默认跳过（actuator/springdoc/webjars），只用上面的用户配置
easycreateproject.response.include-default-excludes = false
```

- `exclude-paths`：逗号分隔的 Ant 通配表达式，默认空。在内置默认基础上追加。
- `include-default-excludes`：是否启用内置默认跳过路径（`/actuator/**`、`/v3/api-docs/**`、`/swagger-ui/**`、`/swagger-resources/**`、`/webjars/**`），默认 `true`。设为 `false` 则只用 `exclude-paths`。
- 不配置时行为与历史版本一致（内置默认跳过生效，无用户追加）。

### 3.1.3、ResponseException
建议应用中，出现异常抛出`cc.zenfery.easycreateproject.response.ResponseException`类型的异常。直接抛出 `ResponseException` 异常，或者自定义 `ResponseException` 类的子类。

> 工具包处理异常的逻辑：
> 
> 根据 errorCode 查找国际化文件`message*.properties`, 找到对应的值赋给 msg 。 
> 
> 若国际化文件中不存在，则会采用 `ResponseException` 中传入的 msg 。


### 3.1.4、 自定义响应格式
工具包自带一些处理器：
- `DefaultCloudResponseHandler` 默认格式处理器。
- `CamelBodyCloudResponseHandler` 驼峰 body 格式处理器。
标准响应字段(status, errorCode, msg, data)全部在 body 中。
```bash
## 正确响应
curl http://localhost:8080/hello -i
HTTP/1.1 200
Status: 0
Content-Type: application/json;charset=UTF-8
Transfer-Encoding: chunked
Date: Thu, 23 Feb 2023 07:28:05 GMT

{"data":{"hello":"hello world"},"status":0}

## 异常响应
{
    "errorCode": "HelloError",
    "msg": "Sorry, Hello Exception happen!!!",
    "status": 1
}
```

若工具包提供的不能满足需要，也可自定义实现。
1. 首先定义接口 `CloudResponseHandler` 的实现类。
2. 将实现注入到 Spring 容器中。
```java
@Configuration
public class ResponseConfiguration {

    @Bean
    public CloudResponseHandler cloudResponseHandler() {
        return new CamelBodyCloudResponseHandler();
    }
}
```

## 4、4.x.x 兼容性改造要点（Spring Boot 3.4+ / 4.x）

4.x.x 路线相对 1.x.x 路线的核心改造（保证一个 starter 同时兼容 Boot 3.4+ 与 4.x）：

- **Java 基线**：8 → 17（Spring Framework 6/7 共同基线）。
- **命名空间**：`javax.servlet.*` → `jakarta.servlet.*`。
- **自动配置注册**：`META-INF/spring.factories` → `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`；配置类 `@Configuration` → `@AutoConfiguration`。
- **依赖 optional 化**：starter 内 Spring/Boot/Jackson 依赖全部声明 `optional`，不锁定消费方 Boot 版本，由消费方引入的 Boot 决定实际版本。
- **移除 Spring Cloud**：去掉未使用的 `spring-cloud-starter-openfeign` 依赖（响应格式化只需 spring-web/webmvc），不再需要 Spring Cloud BOM。
- **Jackson 注解**：`@JsonValue` 包名 `com.fasterxml.jackson.annotation` 在 Jackson 3 中保持不变，无需改动。
- **i18n 模块兼容性修复**：
  - `CookieLocaleResolver`：`setCookieName` → 构造器 `new CookieLocaleResolver(cookieName)`（Spring 6 重构）。
  - 移除 deprecated 的 `RequestContextUtils.getLocaleResolver(request)`，改为注入 `LocaleResolver` bean。
  - `localeResolver` bean 加 `@AutoConfigureBefore(WebMvcAutoConfiguration.class)` + `@ConditionalOnMissingBean`，避免与 Spring 6+ 默认 `localeResolver` 冲突（`BeanDefinitionOverrideException`）。
- **示例模块**：保留 `example/boot2x` 不动；新增 `example/boot4x`（Boot 3.4.x 基线，jakarta 化，含 i18n 验证）。

### 已知限制（原项目就存在，非迁移引入）
- Controller 直接返回 `String` 时，格式化包装会将 body 改为 Map，但 Spring MVC 按 String 返回类型预选了 `StringHttpMessageConverter`，导致类型不匹配。建议 Controller 返回对象/Map 而非裸 String。

## 发布历史
### 4.0.0-SNAPSHOT（开发中）
- 新增：响应格式化跳过路径可配置（`easycreateproject.response.exclude-paths`，Ant 通配 + 逗号分隔），内置默认跳过路径（actuator/springdoc/webjars）可用 `easycreateproject.response.include-default-excludes` 开关。向下兼容：不配置时行为不变。
- 修复：异常响应 HTTP 状态码区分（ResponseException/参数校验→400，其它→500）。
- chore：发布仓库迁移到 Central Publishing Portal（旧 OSSRH 已停用）。

### 4.0.0 2026-12-22
- 升级：兼容 Spring Boot 3.4+ 与 4.x（Spring Framework 6.2/7.x），Java 17 基线。
- 改造：javax → jakarta、spring.factories → AutoConfiguration.imports、依赖 optional 化。
- 移除：未使用的 spring-cloud-starter-openfeign 与 Spring Cloud BOM。
- 修复：i18n 模块 CookieLocaleResolver 构造器、RequestContextUtils deprecated、localeResolver bean 冲突。
- 新增：example/boot4x 示例模块。

### 1.1.3 2024-01-08
- 修改：出现异常优先从国际化message中查找信息，若查找不到，则取异常 ResponseException 中指定的 msg。
- 解决：异常出现时，视图一直返回 "error" 字符串，导致Spring获取错误的消息转器，导致消息转换异常，进而导致不响应开发者格式化结果。

### 1.1.2 2024-01-05
- 优化异常时，msg 的获取逻辑。

### 1.1.0 2023-02-23
- 增加 CamelBodyCloudResponseHandler 格式化处理器。
