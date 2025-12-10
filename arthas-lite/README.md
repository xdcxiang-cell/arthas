# Arthas Lite

轻量版 Arthas，提供基础的线程栈查看和方法调用跟踪功能。

## 功能特性

1. **thread 命令**: 打印所有线程的栈跟踪信息
   - 显示线程ID、名称和状态
   - 完整的调用栈信息
   - 线程状态统计

2. **trace 命令**: 方法执行耗时跟踪
   - 基于 Java Instrumentation 和 ASM 字节码增强
   - 支持类名和方法名正则匹配
   - 实时打印方法执行耗时

## 构建项目

```bash
cd arthas-lite
mvn clean package
```

构建成功后会在 target 目录生成可执行 jar 文件: `arthas-lite-3.7.0.jar`

## 使用方法

### 1. 查看线程栈

```bash
java -jar target/arthas-lite-3.7.0.jar thread
```

### 2. 跟踪方法执行

#### 启动测试程序

```bash
./run.sh
```

#### 在另一个终端执行trace命令

```bash
java --add-opens java.base/java.lang=ALL-UNNAMED \
     --add-opens java.base/java.lang.reflect=ALL-UNNAMED \
     --add-opens java.base/java.security=ALL-UNNAMED \
     -jar target/arthas-lite-3.7.0.jar trace com.alibaba.arthas.lite.test.MathGame primeFactors
```

### 3. 查看帮助信息

```bash
java -jar target/arthas-lite-3.7.0.jar help
```

## 技术实现

1. **字节码增强**: 使用 ASM 9.2 实现方法拦截
2. **Instrumentation**: Java Agent 技术，支持 attach 到运行中的 JVM
3. **命令行解析**: 使用 Apache Commons CLI 处理命令行参数
4. **线程信息**: 使用 JMX ThreadMXBean 获取线程详细信息

## Demo 示例

启动 MathGame 程序后，执行 trace 命令可以看到类似如下输出:

```
[arthas-lite] trace: com.alibaba.arthas.lite.test.MathGame.primeFactors cost 12 ms
[arthas-lite] trace: com.alibaba.arthas.lite.test.MathGame.print cost 1 ms
```

## 注意事项

1. 需要 JDK 8 或以上版本
2. Attach 到目标进程需要相同的用户权限
3. 部分 JVM 可能需要添加额外的 opens 参数才能正常 attach