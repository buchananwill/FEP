package com.futuredyme.Data.Generic.Physical.State;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Vector {
    @Column(name = "deltaX")
    private Double deltaX = 0D;
    @Column(name = "deltaY")
    private Double deltaY = 0D;
    @Column(name = "deltaZ")
    private Double deltaZ = 0D;

    public Double getDeltaX() {
        return deltaX;
    }

    public void setDeltaX(Double deltaX) {
        this.deltaX = deltaX;
    }

    public Double getDeltaY() {
        return deltaY;
    }

    public void setDeltaY(Double deltaY) {
        this.deltaY = deltaY;
    }

    public Double getDeltaZ() {
        return deltaZ;
    }

    public void setDeltaZ(Double deltaZ) {
        this.deltaZ = deltaZ;
    }

    public Vector() {
    }
}