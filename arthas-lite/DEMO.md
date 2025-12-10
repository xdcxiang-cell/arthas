# Arthas Lite 使用演示

## 1. 快速开始

### 1.1 查看所有线程
```bash
./run.sh thread
```

输出示例：
```
Threads Total: 37
ID          NAME                STATE       PRIORITY
1           main                RUNNABLE    5
2           Reference Handler   WAITING     10
3           Finalizer           WAITING     8
4           Signal Dispatcher   RUNNABLE    9
...
```

### 1.2 查看指定线程栈
```bash
./run.sh thread 1
```

输出示例：
```
Thread 1: main
State: RUNNABLE
Stack Trace:
java.base@17.0.10/jdk.internal.misc.Unsafe.park(Native Method)
java.base@17.0.10/java.util.concurrent.locks.LockSupport.park(LockSupport.java:341)
java.base@17.0.10/java.util.concurrent.locks.AbstractQueuedSynchronizer$ConditionNode.block(AbstractQueuedSynchronizer.java:506)
java.base@17.0.10/java.util.concurrent.ForkJoinPool.unmanagedBlock(ForkJoinPool.java:3744)
java.base@17.0.10/java.util.concurrent.ForkJoinPool.managedBlock(ForkJoinPool.java:3694)
...
```

## 2. Trace 方法调用演示

### 2.1 启动测试程序

打开一个新终端，编译并启动 MathGame 测试程序：
```bash
cd /Users/xdc/Documents/data/trae_cn_agent/arthas/arthas-lite
javac src/main/java/com/alibaba/arthas/lite/test/MathGame.java
java com.alibaba.arthas.lite.test.MathGame
```

### 2.2 启动方法跟踪

在 arthas-lite 目录执行：
```bash
./run.sh trace com.alibaba.arthas.lite.test.MathGame primeFactors
```

### 2.3 查看跟踪结果

在测试程序运行时，你会看到类似以下的输出：
```
TRACE: com.alibaba.arthas.lite.test.MathGame.primeFactors took 1.234 ms
TRACE: com.alibaba.arthas.lite.test.MathGame.primeFactors took 0.567 ms
TRACE: com.alibaba.arthas.lite.test.MathGame.primeFactors took 2.345 ms
```

## 3. 高级使用

### 3.1 使用正则表达式匹配类和方法

```bash
# 匹配所有以 Math 开头的类的所有方法
./run.sh trace com.alibaba.arthas.lite.test.Math.* .*
```

### 3.2 结合线程和 trace 排查问题

1.  使用 thread 命令找到最忙的线程
2.  使用 thread <id> 查看线程栈找到热点方法
3.  使用 trace 命令跟踪热点方法的执行耗时

## 4. 实现原理说明

### Thread 命令
- 使用 `java.lang.management.ThreadMXBean` 获取线程信息
- 支持查询所有线程、指定 ID 线程、最忙线程
- 输出线程 ID、名称、状态、优先级和完整栈跟踪

### Trace 命令
- 使用 Javassist 字节码增强实现 AOP 方法跟踪
- 通过 Java Instrumentation 技术动态修改类字节码
- 在方法执行前后插入计时代码，记录执行耗时
- 支持通过 agent 方式 attach 到运行中的 JVM