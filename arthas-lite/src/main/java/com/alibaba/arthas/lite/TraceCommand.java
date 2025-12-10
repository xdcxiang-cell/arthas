package com.alibaba.arthas.lite;

import com.sun.tools.attach.AttachNotSupportedException;
import com.sun.tools.attach.VirtualMachine;
import com.sun.tools.attach.VirtualMachineDescriptor;

import java.io.IOException;
import java.io.File;
import java.lang.instrument.Instrumentation;
import java.util.List;
import java.util.Scanner;

/**
 * trace命令实现，跟踪方法执行耗时
 */
public class TraceCommand {

    private String classPattern;
    private String methodPattern;
    private String pid;

    public TraceCommand(String classPattern, String methodPattern, String pid) {
        this.classPattern = classPattern;
        this.methodPattern = methodPattern;
        this.pid = pid;
    }

    public void execute() {
        System.out.println("[arthas-lite] Starting trace command...");
        System.out.printf("[arthas-lite] Class pattern: %s%n", classPattern);
        System.out.printf("[arthas-lite] Method pattern: %s%n", methodPattern);
        System.out.println("[arthas-lite] Press Ctrl+C to exit...");

        try {
            String targetPid = this.pid;
            if (targetPid == null) {
                // 如果没有指定pid，则attach到当前VM
                String name = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
                targetPid = name.split("@")[0];
            }

            System.out.printf("[arthas-lite] Attaching to process %s...%n", targetPid);
            VirtualMachine vm = VirtualMachine.attach(targetPid);
            vm.loadAgent(getAgentJarPath(), classPattern + "|" + methodPattern);

            // 保持程序运行
            new Scanner(System.in).nextLine();

            vm.detach();
        } catch (Exception e) {
            System.err.println("Error starting trace command:");
            e.printStackTrace();
        }
    }

    /**
     * 获取agent jar路径
     */
    private String getAgentJarPath() {
        // 使用绝对路径获取当前jar文件
        try {
            return new File(TraceCommand.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getAbsolutePath();
        } catch (Exception e) {
            //  fallback到相对路径
            return "target/arthas-lite-3.7.0.jar";
        }
    }

    /**
     * Agent premain 方法
     */
    public static void premain(String agentArgs, Instrumentation inst) {
        agentmain(agentArgs, inst);
    }

    /**
     * Agent agentmain 方法
     */
    public static void agentmain(String agentArgs, Instrumentation inst) {
        if (agentArgs == null || !agentArgs.contains("|")) {
            System.err.println("Invalid agent arguments");
            return;
        }

        String[] args = agentArgs.split("\\|");
        String classPattern = args[0];
        String methodPattern = args[1];

        // 添加ClassFileTransformer
        inst.addTransformer(new TraceClassFileTransformer(classPattern, methodPattern), true);

        // 尝试重新转换已加载的类
        try {
            Class<?>[] loadedClasses = inst.getAllLoadedClasses();
            for (Class<?> clazz : loadedClasses) {
                if (!inst.isModifiableClass(clazz)) {
                    continue;
                }
                try {
                    inst.retransformClasses(clazz);
                } catch (Exception e) {
                    // 忽略转换失败的类
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.printf("[arthas-lite] Trace agent loaded successfully, tracing %s#%s%n", classPattern, methodPattern);
    }

}