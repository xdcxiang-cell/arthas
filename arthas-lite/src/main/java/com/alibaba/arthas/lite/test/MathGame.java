package com.alibaba.arthas.lite.test;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Demo test class for trace function
 */
public class MathGame {
    private static Random random = new Random();
    private int illegalArgumentCount = 0;

    public static void main(String[] args) throws InterruptedException {
        MathGame game = new MathGame();
        while (true) {
            game.run();
            TimeUnit.SECONDS.sleep(1);
        }
    }

    public void run() throws InterruptedException {
        try {
            int number = random.nextInt();
            print(number);
            int primeFactors = primeFactors(number);
            System.out.printf("number: %d, primeFactors: %d%n", number, primeFactors);
        } catch (Exception e) {
            System.out.println("Exception occurred: " + e.getMessage());
        }
    }

    public void print(int number) throws InterruptedException {
        System.out.println("Processing number: " + number);
        TimeUnit.MILLISECONDS.sleep(10);
    }

    public int primeFactors(int number) {
        if (number < 2) {
            illegalArgumentCount++;
            throw new IllegalArgumentException("number is: " + number + ", need >= 2");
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
}
