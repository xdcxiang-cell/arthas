package com.alibaba.arthas.lite.test;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 测试用的数学游戏程序
 */
public class MathGame {
    private static Random random = new Random();
    private int illegalArgumentCount = 0;

    public static void main(String[] args) throws InterruptedException {
        MathGame game = new MathGame();
        System.out.println("MathGame started, press Ctrl+C to exit.");
        while (true) {
            game.run();
            TimeUnit.SECONDS.sleep(1);
        }
    }

    public void run() throws InterruptedException {
        try {
            int number = random.nextInt() / 10000;
            print(number);
            int primeFactors = primeFactors(number);
            System.out.printf("number: %d, primeFactors: %d%n", number, primeFactors);
        } catch (Exception e) {
            System.out.println("Error running MathGame: " + e.getMessage());
            illegalArgumentCount++;
        }
    }

    public void print(int number) {
        System.out.println("Input number: " + number);
    }

    public int primeFactors(int number) {
        if (number < 2) {
            throw new IllegalArgumentException("number is: " + number + ", must be >= 2");
        }

        int count = 0;
        for (int i = 2; i <= number; i++) {
            while (number % i == 0) {
                count++;
                number = number / i;
            }
        }
        return count;
    }

    public int getIllegalArgumentCount() {
        return illegalArgumentCount;
    }
}