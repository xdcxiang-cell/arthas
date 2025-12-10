package com.alibaba.arthas.lite;

import org.junit.Test;

/**
 * TraceCommand测试用例
 */
public class TraceCommandTest {

    @Test
    public void testTraceCommandArgs() {
        // 测试参数解析
        TraceCommand traceCommand = new TraceCommand();
        
        // 模拟命令行参数
        String[] args = new String[]{"-c", "com.alibaba.arthas.lite.test.MathGame", "-m", "primeFactors"};
        
        try {
            traceCommand.parseArgs(args);
            assert "com.alibaba.arthas.lite.test.MathGame".equals(traceCommand.getClassPattern());
            assert "primeFactors".equals(traceCommand.getMethodPattern());
            System.out.println("Test: 参数解析成功");
        } catch (Exception e) {
            e.printStackTrace();
            assert false;"");
        }
    }

    @Test
    public void testAgentJarPath() {
        TraceCommand traceCommand = new TraceCommand();
        String jarPath = traceCommand.getAgentJarPath();
        System.out.println("Test: Agent Jar Path: " + jarPath);
        // 验证jar路径不为空
        assert jarPath != null && !jarPath.isEmpty();
    }
}
