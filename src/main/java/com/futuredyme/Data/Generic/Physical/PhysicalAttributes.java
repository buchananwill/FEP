package com.futuredyme.Data.Generic.Physical;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class PhysicalAttributes {
    @Column(name = "length")
    private Double length = 0D;
    @Column(name = "width")
    private Double width = 0D;
    @Column(name = "depth")
    private Double depth = 0D;
    @Column(name = "weight")
    private Double weight = 0D;

    public Double getLength() {
        return length;
    }

    public void setLength(Double length) {
        this.length = length;
    }

    public Double getWidth() {
        return width;
    }

    public void setWidth(Double width) {
        this.width = width;
    }

    public Double getDepth() {
        return depth;
    }

    public void setDepth(Double depth) {
        this.depth = depth;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public PhysicalAttributes() {
    }
}