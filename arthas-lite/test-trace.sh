#!/bin/bash

# 编译测试程序
cd src/main/java
javac com/alibaba/arthas/lite/test/MathGame.java

# 启动测试程序
java com.alibaba.arthas.lite.test.MathGame &
MATH_GAME_PID=$!

# 等待程序启动
sleep 2

echo "MathGame started with PID: $MATH_GAME_PID"
echo "Starting trace..."

# 返回arthas-lite根目录
cd ../../..

# 启动trace跟踪
java -jar target/arthas-lite-3.7.0.jar trace -c com.alibaba.arthas.lite.test.MathGame -m primeFactors

# 停止测试程序
kill $MATH_GAME_PID