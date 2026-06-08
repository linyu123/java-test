# XSS 防护方案使用说明

本项目支持两种 XSS 防护实现方案，可通过配置文件灵活切换。

## 支持的两种方案

### 1. Jsoup 方案（默认）
- **特点**：轻量级，简单易用
- **适用场景**：基础的 XSS 防护需求
- **依赖**: org.jsoup:jsoup:1.17.2

### 2. AntiSamy 方案
- **特点**：OWASP 官方推荐，策略配置灵活，支持审计日志
- **适用场景**：企业级安全要求，需要精细化控制
- **依赖**: org.owasp.antisamy:antisamy:1.7.5

## 如何切换方案

### 方法 1：修改 application.yml

```yaml
xss:
  # 选择使用的处理器：jsoup 或 antisamy
  sanitizer: jsoup  # 改为 antisamy 即可切换
  antisamy:
    policy: classpath:antisamy-custom.xml
```

### 方法 2：环境变量

```bash
export XSS_SANITIZER=antisamy
java -jar app.jar
```

### 方法 3：命令行参数

```bash
java -jar app.jar --xss.sanitizer=antisamy
```

## 验证当前使用的方案

在应用启动时，控制台会输出：

```
XSS Sanitizer initialized: Jsoup
```

或

```
XSS Sanitizer initialized: AntiSamy
```

在代码中也可以通过以下方式查询：

```java
String currentSanitizer = XssUtils.getCurrentSanitizerName();
System.out.println("当前使用: " + currentSanitizer);
```

## 自定义 AntiSamy 策略

AntiSamy 方案使用 `antisamy-custom.xml` 策略文件，位于 `src/main/resources/`。

可以根据业务需求修改策略文件，例如：

### 允许特定标签的特定属性

```xml
<tag name="div" action="validate">
    <attribute name="contenteditable">
        <literal-list>
            <literal value="true"/>
            <literal value="false"/>
        </literal-list>
    </attribute>
</tag>
```

### 限制 URL scheme

```xml
<common-regexps>
    <regexp name="offsiteURL" value="(https?)://[\p{L}\p{N}\p{Zs}\.\#@\$%\+&amp;;:\-_~,\?=/!\(\)]*"/>
</common-regexps>
```

## 两种方案的对比

| 特性 | Jsoup | AntiSamy |
|------|-------|----------|
| 易用性 | ★★★★★ | ★★★☆☆ |
| 性能 | ★★★★☆ | ★★★☆☆ |
| 策略灵活性 | ★★★☆☆ | ★★★★★ |
| 审计功能 | ✗ | ✓ |
| OWASP 官方推荐 | ✗ | ✓ |
| 企业级合规 | ★★★☆☆ | ★★★★★ |

## 注意事项

1. **切换方案需要重启应用**
2. **两种方案的清理结果可能略有差异**（格式化方式不同）
3. **AntiSamy 需要策略文件**，如果策略文件不存在会回退到内置的 ebay 策略
4. **测试环境** 使用 `application-test.yml` 配置，默认使用 Jsoup

## 测试

运行单元测试验证两种方案：

```bash
# 默认使用 Jsoup
mvn test -Dtest=XssUtilsTest

# 切换到 AntiSamy（修改 application-test.yml 中的 xss.sanitizer）
mvn test -Dtest=XssUtilsTest
```

## 相关文件

- **配置类**: `XssProperties.java`
- **接口**: `XssSanitizer.java`
- **Jsoup 实现**: `JsoupXssSanitizer.java`
- **AntiSamy 实现**: `AntiSamyXssSanitizer.java`
- **工具类**: `XssUtils.java`
- **过滤器**: `XssFilter.java` + `XssHttpServletRequestWrapper.java`
- **策略文件**: `antisamy-custom.xml`
