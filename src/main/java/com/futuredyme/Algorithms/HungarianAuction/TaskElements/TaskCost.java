package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

public class TaskCost {
    private int sum = 0;
    private int product = 1;

    public TaskCost() {
    }

    public TaskCost(int sum) {
        this.sum = sum;
    }

    public int getSum() {
        return sum;
    }

    public void modifySum(int value) {
        this.sum = cappedSum(sum, value);
    }

    public static int cappedSum(int a, int b) {
        if (a > 0 && b > 0 && a > Integer.MAX_VALUE - b) {
            return Integer.MAX_VALUE;  // Overflow would occur, return the max value
        }
        return a + b;  // No overflow, return the actual sum
    }


    public int getProduct() {
        return product;
    }

    public void modifyProduct(int value) {
        this.product *= value;
    }

    public int getFinalValue() {

        return sum == Integer.MAX_VALUE ? sum : sum * product;
    }


    public void resetSum() {
        sum = 0;
    }

    public void resetProduct() {
        product = 1;
    }
}
