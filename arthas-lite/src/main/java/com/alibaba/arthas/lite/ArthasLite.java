package com.alibaba.arthas.lite;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.concurrent.Callable;

/**
 * Arthas Lite main entry using picocli
 */
@Command(name = "arthas-lite", mixinStandardHelpOptions = true, version = "1.0",
        description = "Arthas Lite - Lightweight Java thread and trace tool")
public class ArthasLite implements Callable<Integer> {

    @Command(name = "thread", description = "Display thread info, thread stack")
    static class ThreadCommandCli implements Callable<Integer> {

        @Option(names = {"--id", "-i"}, description = "Thread ID to display stack trace")
        Long threadId;

        @Override
        public Integer call() throws Exception {
            ThreadCommand threadCommandInstance = new ThreadCommand();
            if (threadId != null) {
                threadCommandInstance.printThreadStack(threadId);
            } else {
                threadCommandInstance.printAllThreads();
            }
            return 0;
        }
    }

    @Command(name = "trace", description = "Trace the execution time of specified method invocation")
    static class TraceCommandCli implements Callable<Integer> {

        @Option(names = {"--class-pattern", "-c"}, required = true,
                description = "Class name pattern to trace")
        String classPattern;

        @Option(names = {"--method-pattern", "-m"}, required = true,
                description = "Method name pattern to trace")
        String methodPattern;

        @Override
        public Integer call() throws Exception {
            TraceCommand traceCommandInstance = new TraceCommand();
            traceCommandInstance.startTrace(classPattern, methodPattern);

            System.out.println("Trace started. Press Ctrl+C to stop...");
            Thread.currentThread().join();
            return 0;
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new ArthasLite())
                .addSubcommand("thread", new ThreadCommandCli())
                .addSubcommand("trace", new TraceCommandCli())
                .execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        CommandLine.usage(this, System.out);
        return 0;
    }
}