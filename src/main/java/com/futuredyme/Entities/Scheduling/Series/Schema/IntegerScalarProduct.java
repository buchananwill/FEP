package com.futuredyme.Entities.Scheduling.Series.Schema;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class IntegerScalarProduct {
    @Column(name = "dimension_x", nullable = false)
    private Integer dimensionX = 0;
    @Column(name = "dimension_y", nullable = false)
    private Integer dimensionY = 0;


    public IntegerScalarProduct() {
    }

    public IntegerScalarProduct(Integer dimensionX, Integer dimensionY) {
        this.dimensionY = dimensionY;
        this.dimensionX = dimensionX;
    }

    public Integer getDimensionY() {
        return dimensionY;
    }

    public void setDimensionY(Integer dimensionY) {
        this.dimensionY = dimensionY;
    }

    public Integer getDimensionX() {
        return dimensionX;
    }

    public void setDimensionX(Integer dimensionX) {
        this.dimensionX = dimensionX;
    }

    public Integer getArea() {
        return getDimensionX() * getDimensionY();
    }
}