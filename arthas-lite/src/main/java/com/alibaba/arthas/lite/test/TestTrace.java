package com.alibaba.arthas.lite.test;

import com.alibaba.arthas.lite.TraceCommand;

/**
 * Direct test for trace functionality
 */
public class TestTrace {
    
    public void testMethod() {
        try {
            Thread.sleep((long) (Math.random() * 100));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) throws Exception {
        // Create trace command instance
        TraceCommand traceCommand = TraceCommand.getInstance();
        
        // Enhance the test method
        traceCommand.startTrace("com.alibaba.arthas.lite.test.TestTrace", "testMethod");
        
        // Create test instance
        TestTrace test = new TestTrace();
        
        // Run test methods
        for (int i = 0; i < 10; i++) {
            System.out.println("Running test " + (i + 1));
            test.testMethod();
        }
        
        System.out.println("Test completed!");
    }
}