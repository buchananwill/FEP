package com.futuredyme.Data.HungarianAuction;

public class BidValue {
    private double sum = 0;
    private double product = 1.0;

    public BidValue() {
    }

    public double getSum() {
        return sum;
    }

    public void modifySum(double value) {
        this.sum += value;
    }

    public double getProduct() {
        return product;
    }

    public void modifyProduct(double value) {
        this.product *= value;
    }

    public double getFinalValue() {
        return sum * product;
    }


    public void resetSum() {
        sum = 0;
    }

    public void resetProduct() {
        product = 1;
    }
}
