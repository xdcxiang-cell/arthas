package com.alibaba.arthas.lite;

import javassist.*;
import javassist.bytecode.CodeAttribute;
import javassist.bytecode.LocalVariableAttribute;
import javassist.bytecode.MethodInfo;

import java.io.IOException;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Trace command implementation using Javassist for AOP
 */
public class TraceCommand {
    private String classPattern;
    private String methodPattern;
    
    // Store method execution times
    private ConcurrentHashMap<String, List<Long>> methodTimes = new ConcurrentHashMap<>();

    public void startTrace(String classPattern, String methodPattern) {
        this.classPattern = classPattern;
        this.methodPattern = methodPattern;
        
        // Direct manual transform for testing
        manualTransform();
    }

    private void manualTransform() {
        System.out.println("Manual transform mode");
        ClassPool pool = ClassPool.getDefault();
        
        try {
            CtClass ctClass = pool.get(classPattern);
            CtMethod[] methods = ctClass.getDeclaredMethods();
            
            for (CtMethod method : methods) {
                if (method.getName().matches(methodPattern)) {
                    enhanceMethod(ctClass, method);
                }
            }
            
            ctClass.toClass();
        } catch (Exception e) {
            System.err.println("Failed to transform class: " + e.getMessage());
        }
    }

    private void enhanceMethod(CtClass ctClass, CtMethod method) throws CannotCompileException {
        String methodSignature = ctClass.getName() + "." + method.getName();
        
        // Add field to store start time
        try {
            ctClass.addField(CtField.make("public long __arthasLiteStartTime;", ctClass));
        } catch (Exception e) {
            // Field already exists
        }
        
        // Add timing code
        method.insertBefore("{ long $arthasLiteStartTime = System.nanoTime(); $0.__arthasLiteStartTime = $arthasLiteStartTime; }");
        
        String insertAfterCode = "{ long $arthasLiteEndTime = System.nanoTime(); long $arthasLiteCost = ($arthasLiteEndTime - $0.__arthasLiteStartTime) / 1000000; com.alibaba.arthas.lite.TraceCommand.getInstance().recordTime(\"" + methodSignature + "\" , $arthasLiteCost); System.out.println(\"TRACE: " + methodSignature + " took " + "$arthasLiteCost" + " ms\"); }";
        method.insertAfter(insertAfterCode, true);
        
        System.out.println("Enhanced method: " + methodSignature);
    }

    public void recordTime(String method, long cost) {
        methodTimes.computeIfAbsent(method, k -> new java.util.concurrent.CopyOnWriteArrayList<>()).add(cost);
    }

    public static TraceCommand getInstance() {
        return TraceCommandHolder.INSTANCE;
    }

    private static class TraceCommandHolder {
        private static final TraceCommand INSTANCE = new TraceCommand();
    }

    /**
     * Agent premain for instrumentation
     */
    public static void premain(String agentArgs, Instrumentation inst) {
        if (agentArgs == null || !agentArgs.contains(":")) {
            return;
        }
        
        String[] args = agentArgs.split(":");
        String classPattern = args[0];
        String methodPattern = args[1];
        
        inst.addTransformer(new TraceClassFileTransformer(classPattern, methodPattern));
    }

    /**
     * Class file transformer for trace
     */
    public static class TraceClassFileTransformer implements ClassFileTransformer {
        private String classPattern;
        private String methodPattern;

        public TraceClassFileTransformer(String classPattern, String methodPattern) {
            this.classPattern = classPattern;
            this.methodPattern = methodPattern;
        }

        @Override
        public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                                ProtectionDomain protectionDomain, byte[] classfileBuffer) {
            
            if (!className.replace('/', '.').matches(classPattern.replace("*", ".*"))) {
                return classfileBuffer;
            }

            ClassPool pool = ClassPool.getDefault();
            try {
                CtClass ctClass = pool.makeClass(new java.io.ByteArrayInputStream(classfileBuffer));
                CtMethod[] methods = ctClass.getDeclaredMethods();
                
                for (CtMethod method : methods) {
                    if (method.getName().matches(methodPattern.replace("*", ".*"))) {
                        TraceCommand.getInstance().enhanceMethod(ctClass, method);
                    }
                }
                
                byte[] transformed = ctClass.toBytecode();
                ctClass.detach();
                return transformed;
            } catch (Exception e) {
                e.printStackTrace();
                return classfileBuffer;
            }
        }
    }
}