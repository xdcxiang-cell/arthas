package com.alibaba.arthas.lite;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.Comparator;

/**
 * thread命令实现，打印线程栈信息
 */
public class ThreadCommand {

    public void execute() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        long[] threadIds = threadMXBean.getAllThreadIds();
        ThreadInfo[] threadInfos = threadMXBean.getThreadInfo(threadIds, Integer.MAX_VALUE);

        // 按线程状态排序
        Arrays.sort(threadInfos, Comparator.comparing(info -> info.getThreadState().toString()));

        System.out.printf("%-12s %-20s %-15s %s%n", "THREAD ID", "NAME", "STATE", "STACK TRACE");
        System.out.println("----------------------------------------------------------------------------------------------------");

        for (ThreadInfo threadInfo : threadInfos) {
            if (threadInfo == null) {
                continue;
            }

            // 打印线程基本信息
            System.out.printf("%-12d %-20s %-15s %n", 
                    threadInfo.getThreadId(), 
                    threadInfo.getThreadName(),
                    threadInfo.getThreadState());

            // 打印堆栈跟踪
            StackTraceElement[] stackTraceElements = threadInfo.getStackTrace();
            for (StackTraceElement stackTraceElement : stackTraceElements) {
                System.out.printf("%46s at %s.%s(%s:%d)%n", "",
                        stackTraceElement.getClassName(),
                        stackTraceElement.getMethodName(),
                        stackTraceElement.getFileName(),
                        stackTraceElement.getLineNumber());
            }
            System.out.println();
        }

        // 打印线程统计信息
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.printf("Total threads: %d%n", threadInfos.length);
        printThreadStateStats(threadMXBean);
    }

    /**
     * 打印线程状态统计
     */
    private void printThreadStateStats(ThreadMXBean threadMXBean) {
        ThreadInfo[] threadInfos = threadMXBean.dumpAllThreads(false, false);
        int newThreads = 0, runnable = 0, blocked = 0, waiting = 0, timedWaiting = 0, terminated = 0;
        
        for (ThreadInfo info : threadInfos) {
            switch (info.getThreadState()) {
                case NEW:
                    newThreads++;
                    break;
                case RUNNABLE:
                    runnable++;
                    break;
                case BLOCKED:
                    blocked++;
                    break;
                case WAITING:
                    waiting++;
                    break;
                case TIMED_WAITING:
                    timedWaiting++;
                    break;
                case TERMINATED:
                    terminated++;
                    break;
            }
        }

        System.out.printf("NEW: %d, RUNNABLE: %d, BLOCKED: %d, WAITING: %d, TIMED_WAITING: %d%n",
                newThreads,
                runnable,
                blocked,
                waiting,
                timedWaiting);
    }

}