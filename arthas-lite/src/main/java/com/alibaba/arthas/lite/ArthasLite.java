package com.alibaba.arthas.lite;

import org.apache.commons.cli.*;

import java.util.Arrays;

/**
 * Arthas Lite主程序入口
 */
public class ArthasLite {

    public static void main(String[] args) {
        System.out.println("Arthas Lite - Lightweight Java Diagnostic Tool");
        System.out.println("-------------------------------------------------------------------\n");

        if (args.length == 0) {
            printHelp();
            return;
        }

        // 创建命令行选项
        Options options = new Options();

        // thread命令
        CommandLineParser parser = new DefaultParser();
        try {
            String command = args[0];
            String[] commandArgs = Arrays.copyOfRange(args, 1, args.length);

            switch (command) {
                case "thread":
                    handleThreadCommand();
                    break;
                case "trace":
                    handleTraceCommand(commandArgs);
                    break;
                case "help":
                default:
                    printHelp();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error parsing command line arguments: " + e.getMessage());
            printHelp();
        }
    }

    /**
     * 处理thread命令
     */
    private static void handleThreadCommand() {
        ThreadCommand threadCommand = new ThreadCommand();
        threadCommand.execute();
    }

    /**
     * 处理trace命令
     */
    private static void handleTraceCommand(String[] args) {
        if (args.length < 2) {
            System.err.println("Invalid trace command usage.");
            System.err.println("Usage: trace [-p <pid>] <class-pattern> <method-pattern>");
            System.err.println("Example: trace -p 12345 com.alibaba.arthas.lite.test.MathGame primeFactors");
            return;
        }

        String pid = null;
        String classPattern;
        String methodPattern;
        
        if (args[0].equals("-p") && args.length >=4) {
            pid = args[1];
            classPattern = args[2];
            methodPattern = args[3];
        } else {
            classPattern = args[0];
            methodPattern = args[1];
        }

        TraceCommand traceCommand = new TraceCommand(classPattern, methodPattern, pid);
        traceCommand.execute();
    }

    /**
     * 打印帮助信息
     */
    private static void printHelp() {
        System.out.println("Usage: java -jar arthas-lite-3.7.0.jar <command> [options]");
        System.out.println();
        System.out.println("Commands:");
        System.out.println("  thread          Display all thread stack traces");
        System.out.println("  trace           Trace method execution time");
        System.out.println("  help            Show this help message");
        System.out.println();
        System.out.println("Trace command usage:");
        System.out.println("  trace <class-pattern> <method-pattern>");
        System.out.println("  Example: trace com.alibaba.arthas.lite.test.MathGame *");
        System.out.println();
    }

}