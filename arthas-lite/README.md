# Arthas Lite

轻量版Arthas，专注于线程检测与方法调用跟踪功能。

## 功能特性

1. **thread命令**: 打印线程栈信息
2. **trace命令**: 使用AOP技术跟踪方法执行耗时

## 编译构建

```bash
cd arthas-lite
mvn clean package
```

## 使用方法

### 1. 查看所有线程

```bash
java -jar target/arthas-lite.jar thread
```

### 2. 查看指定线程的栈信息

```bash
java -jar target/arthas-lite.jar thread --id <threadId>
```

### 3. 跟踪方法执行耗时

```bash
java -jar target/arthas-lite.jar trace --class-pattern com.alibaba.arthas.lite.test.MathGame --method-pattern run
```

## Demo 使用示例

### 启动MathGame测试程序

```bash
java -cp target/arthas-lite.jar com.alibaba.arthas.lite.test.MathGame
```

### 在另一个终端中启动trace跟踪

```bash
java -jar target/arthas-lite.jar trace --class-pattern com.alibaba.arthas.lite.test.MathGame --method-pattern "run|primeFactors"
```

### 预期输出

```
Enhanced method: com.alibaba.arthas.lite.test.MathGame.run
Enhanced method: com.alibaba.arthas.lite.test.MathGame.primeFactors
Trace started. Press Ctrl+C to stop...
TRACE: com.alibaba.arthas.lite.test.MathGame.run took 12.345 ms
TRACE: com.alibaba.arthas.lite.test.MathGame.primeFactors took 0.123 ms
```

## 实现原理

1. **Thread命令**: 使用JMX的ThreadMXBean获取线程信息和栈跟踪
2. **Trace命令**: 使用Javassist字节码增强技术，在方法调用前后插入计时代码

## 技术栈

- Java 8+
- Maven
- Javassist (字节码操作)
- Taobao Middleware CLI (命令行解析)
