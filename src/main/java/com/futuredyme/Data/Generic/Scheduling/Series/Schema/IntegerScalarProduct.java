package com.futuredyme.Data.Generic.Scheduling.Series.Schema;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class IntegerScalarProduct {
    @Column(name = "dimension_y", nullable = false)
    private Integer dimensionY;

    @Column(name = "dimension_x", nullable = false)
    private Integer dimensionX;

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
}