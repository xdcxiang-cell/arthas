package com.alibaba.arthas.lite;

import org.objectweb.asm.*;
import org.objectweb.asm.commons.AdviceAdapter;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 字节码转换器，实现方法调用跟踪
 */
public class TraceClassFileTransformer implements ClassFileTransformer {

    private static final String START_TIME_VAR = "$arthasLiteStartTime";
    private String classPattern;
    private String methodPattern;
    private Set<String> tracedClasses = new HashSet<>();

    public TraceClassFileTransformer(String classPattern, String methodPattern) {
        this.classPattern = classPattern;
        this.methodPattern = methodPattern;
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain, byte[] classfileBuffer) throws IllegalClassFormatException {

        String javaClassName = className.replace('/', '.');

        // 匹配类名
        if (!Pattern.matches(classPattern.replace("*", ".*"), javaClassName)) {
            return classfileBuffer;
        }

        // 避免重复转换
        if (tracedClasses.contains(javaClassName)) {
            return classfileBuffer;
        }
        tracedClasses.add(javaClassName);

        try {
            ClassReader cr = new ClassReader(classfileBuffer);
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
            ClassVisitor cv = new TraceClassVisitor(cw, methodPattern);
            cr.accept(cv, ClassReader.SKIP_FRAMES);
            return cw.toByteArray();
        } catch (Exception e) {
            System.err.println("Error transforming class: " + javaClassName);
            e.printStackTrace();
            return classfileBuffer;
        }
    }

    /**
     * ClassVisitor，用于访问类并修改方法
     */
    static class TraceClassVisitor extends ClassVisitor {
        private String methodPattern;
        private String className;

        public TraceClassVisitor(ClassVisitor cv, String methodPattern) {
            super(Opcodes.ASM9, cv);
            this.methodPattern = methodPattern;
        }

        @Override
        public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
            this.className = name.replace('/', '.');
            super.visit(version, access, name, signature, superName, interfaces);
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            MethodVisitor mv = cv.visitMethod(access, name, descriptor, signature, exceptions);

            // 匹配方法名
            if (!Pattern.matches(methodPattern.replace("*", ".*"), name) || mv == null) {
                return mv;
            }

            // 跳过抽象方法和本地方法
            if ((access & Opcodes.ACC_ABSTRACT) != 0 || (access & Opcodes.ACC_NATIVE) != 0) {
                return mv;
            }

            return new TraceMethodVisitor(Opcodes.ASM9, mv, access, name, descriptor, className);
        }
    }

    /**
     * MethodVisitor，用于修改方法添加计时逻辑
     */
    static class TraceMethodVisitor extends AdviceAdapter {
        private String methodName;
        private String className;
        private int startTimeVar;

        protected TraceMethodVisitor(int api, MethodVisitor methodVisitor, int access, String name, String descriptor, String className) {
            super(api, methodVisitor, access, name, descriptor);
            this.methodName = name;
            this.className = className;
        }

        @Override
        protected void onMethodEnter() {
            // 在方法开始时记录当前时间
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/System", "nanoTime", "()J", false);
            startTimeVar = newLocal(Type.LONG_TYPE);
            mv.visitVarInsn(Opcodes.LSTORE, startTimeVar);
        }

        @Override
        protected void onMethodExit(int opcode) {
            // 在方法结束时计算耗时并打印
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/System", "nanoTime", "()J", false);
            mv.visitVarInsn(Opcodes.LLOAD, startTimeVar);
            mv.visitInsn(Opcodes.LSUB);

            // 将耗时转换为毫秒
            mv.visitLdcInsn(1000000L);
            mv.visitInsn(Opcodes.LDIV);

            int durationVar = newLocal(Type.LONG_TYPE);
            mv.visitVarInsn(Opcodes.LSTORE, durationVar);

            // 打印跟踪信息
            mv.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
            mv.visitTypeInsn(Opcodes.NEW, "java/lang/StringBuilder");
            mv.visitInsn(Opcodes.DUP);
            mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/StringBuilder", "<init>", "()V", false);
            mv.visitLdcInsn("[arthas-lite] trace: " + className + "." + methodName + " cost ");
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
            mv.visitVarInsn(Opcodes.LLOAD, durationVar);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(J)Ljava/lang/StringBuilder;", false);
            mv.visitLdcInsn(" ms");
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/io/PrintStream", "println", "(Ljava/lang/String;)V", false);
        }
    }
}