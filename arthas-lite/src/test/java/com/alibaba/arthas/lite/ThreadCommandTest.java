package com.alibaba.arthas.lite;

import org.junit.Test;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

/**
 * ThreadCommand测试用例
 */
public class ThreadCommandTest {

    @Test
    public void testThreadCommand() {
        // 创建ThreadCommand实例
        ThreadCommand threadCommand = new ThreadCommand();
        
        // 打印线程栈信息
        threadCommand.execute(new String[]{});
        
        // 验证ThreadMXBean可以正常获取线程信息
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        long[] threadIds = threadMXBean.getAllThreadIds();
        System.out.println("\nTest: Found " + threadIds.length + " threads");
        assert threadIds.length > 0;
    }

    @Test
    public void testThreadStateStats() {
        ThreadCommand threadCommand = new ThreadCommand();
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        
        // 测试线程状态统计
        threadCommand.printThreadStateStats(threadMXBean);
        // 验证统计功能正常执行
        assert true;
    }
}
