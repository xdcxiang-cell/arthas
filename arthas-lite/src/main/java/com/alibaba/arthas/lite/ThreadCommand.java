package com.alibaba.arthas.lite;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.List;

/**
 * Thread command implementation
 */
public class ThreadCommand {
    private static ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();

    /**
     * Print all threads summary
     */
    public void printAllThreads() {
        System.out.println("Threads summary:");
        System.out.println("=========================================================================");
        
        long[] threadIds = threadMXBean.getAllThreadIds();
        ThreadInfo[] threadInfos = threadMXBean.getThreadInfo(threadIds);
        
        for (ThreadInfo threadInfo : threadInfos) {
            if (threadInfo == null) {
                continue;
            }
            
            System.out.printf("ID: %-5d State: %-15s Name: %s\n",
                    threadInfo.getThreadId(),
                    threadInfo.getThreadState(),
                    threadInfo.getThreadName());
        }
        
        System.out.println("\nUse 'thread --id <threadId>' to see full stack trace.");
    }

    /**
     * Print thread stack trace by thread ID
     */
    public void printThreadStack(long threadId) {
        ThreadInfo threadInfo = threadMXBean.getThreadInfo(threadId, Integer.MAX_VALUE);
        
        if (threadInfo == null) {
            System.out.println("Thread not found with ID: " + threadId);
            return;
        }

        System.out.println("Thread stack trace for " + threadInfo.getThreadName() + "(ID: " + threadId + "):");
        System.out.println("=========================================================================");
        System.out.println("\"" + threadInfo.getThreadName() + "\" Id=" + threadInfo.getThreadId() + " " + threadInfo.getThreadState());
        
        if (threadInfo.getLockName() != null) {
            System.out.println("    on " + threadInfo.getLockName());
        }
        if (threadInfo.getLockOwnerName() != null) {
            System.out.println("    owned by " + threadInfo.getLockOwnerName() + " Id=" + threadInfo.getLockOwnerId());
        }

        StackTraceElement[] stackTrace = threadInfo.getStackTrace();
        for (StackTraceElement stackTraceElement : stackTrace) {
            System.out.println("        at " + stackTraceElement.getClassName() + "." +
                    stackTraceElement.getMethodName() + "(" +
                    (stackTraceElement.isNativeMethod() ? "Native Method" :
                            stackTraceElement.getFileName() + ":" + stackTraceElement.getLineNumber()) +")");
        }
    }
}