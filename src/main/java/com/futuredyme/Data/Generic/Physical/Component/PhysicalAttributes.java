package com.futuredyme.Data.Generic.Physical.Component;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class PhysicalAttributes {
    @Column(name = "length")
    private Double length;
    @Column(name = "width")
    private Double width;
    @Column(name = "depth")
    private Double depth;
    @Column(name = "weight")
    private Double weight;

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