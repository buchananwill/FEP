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
        this.sum += value;
    }

    public int getProduct() {
        return product;
    }

    public void modifyProduct(int value) {
        this.product *= value;
    }

    public int getFinalValue() {
        return sum * product;
    }


    public void resetSum() {
        sum = 0;
    }

    public void resetProduct() {
        product = 1;
    }
}
