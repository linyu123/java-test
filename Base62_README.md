# Base62 工具类使用指南

本项目集成了 Base62 编码解码功能，提供了完整的字符串和数字编码解码支持。

## 功能特性

- **字符串编码解码**: 支持包括中文在内的 UTF-8 字符串编码解码
- **数字编码解码**: 支持 long 类型数字（包括负数和边界值）的 Base62 编码解码
- **随机字符串生成**: 生成指定长度的随机 Base62 字符串
- **格式验证**: 验证字符串是否为有效的 Base62 格式
- **异常处理**: 完善的异常处理和错误信息

## 依赖配置

项目已在 `pom.xml` 中添加了以下依赖：

```xml
<dependency>
    <groupId>io.seruco.encoding</groupId>
    <artifactId>base62</artifactId>
    <version>0.1.3</version>
</dependency>
```

## 使用示例

### 1. 字符串编码解码

```java
import com.example.usermanagement.util.Base62Util;

// 编码字符串
String original = "Hello World 你好世界!";
String encoded = Base62Util.encode(original);
String decoded = Base62Util.decode(encoded);

System.out.println("原始: " + original);
System.out.println("编码: " + encoded);
System.out.println("解码: " + decoded);
```

### 2. 数字编码解码

```java
// 编码数字
long number = 123456789L;
String encoded = Base62Util.encodeNumber(number);
long decoded = Base62Util.decodeNumber(encoded);

System.out.println("原始数字: " + number);
System.out.println("编码结果: " + encoded);
System.out.println("解码结果: " + decoded);
```

### 3. 随机字符串生成

```java
// 生成 10 位随机 Base62 字符串
String randomString = Base62Util.generateRandomBase62(10);
System.out.println("随机字符串: " + randomString);
```

### 4. 格式验证

```java
// 验证字符串是否为有效的 Base62 格式
boolean isValid = Base62Util.isValidBase62("abc123XYZ");
System.out.println("是否有效: " + isValid);
```

## 实际应用场景

### 1. 短URL生成
```java
// 将长整型 ID 转换为短字符串
long urlId = 123456789L;
String shortId = Base62Util.encodeNumber(urlId);
// shortId 可以用作短URL的标识符
```

### 2. 会话令牌生成
```java
// 生成随机会话令牌
String sessionToken = Base62Util.generateRandomBase62(32);
```

### 3. 数据压缩传输
```java
// 对JSON数据进行编码以减少传输大小
String jsonData = "{\"userId\":12345,\"userName\":\"张三\"}";
String encoded = Base62Util.encode(jsonData);
// 传输 encoded 数据，接收方使用 decode 还原
```

## API 参考

### 主要方法

| 方法 | 描述 | 参数 | 返回值 | 异常 |
|------|------|------|--------|------|
| `encode(String)` | 编码字符串 | input: 要编码的字符串 | Base62编码字符串 | IllegalArgumentException |
| `decode(String)` | 解码字符串 | encodedInput: Base62编码字符串 | 原始字符串 | IllegalArgumentException |
| `encodeNumber(long)` | 编码数字 | number: 要编码的长整型数字 | Base62编码字符串 | - |
| `decodeNumber(String)` | 解码数字 | encodedNumber: Base62编码数字字符串 | 原始长整型数字 | IllegalArgumentException |
| `generateRandomBase62(int)` | 生成随机字符串 | length: 字符串长度 | 随机Base62字符串 | IllegalArgumentException |
| `isValidBase62(String)` | 验证格式 | input: 要验证的字符串 | 是否为有效Base62格式 | - |

### Base62 字符集
Base62 使用以下 62 个字符：
- 数字: `0-9` (10个字符)
- 大写字母: `A-Z` (26个字符)  
- 小写字母: `a-z` (26个字符)

## 测试

运行 Base62 相关测试：

```bash
mvn test -Dtest=Base62UtilTest
```

测试覆盖了以下场景：
- 字符串编码解码（包括中文、特殊字符、空字符串）
- 数字编码解码（包括正数、负数、边界值）
- 随机字符串生成
- 格式验证
- 异常处理
- 性能测试

## 注意事项

1. **空值处理**: 所有方法都会对 null 输入抛出 `IllegalArgumentException`
2. **字符集限制**: 只支持 Base62 字符集 (0-9, A-Z, a-z)
3. **数字范围**: 支持完整的 long 类型范围，包括 `Long.MIN_VALUE` 和 `Long.MAX_VALUE`
4. **线程安全**: 所有方法都是静态方法，线程安全
5. **性能考虑**: 对于大量数据处理，建议考虑批处理优化

## 更多示例

查看 `Base62UtilExample.java` 文件可以看到更详细的使用示例。