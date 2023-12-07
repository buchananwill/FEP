package com.futuredyme.Data.Generic.ServiceScheduling.Schema;

import jakarta.persistence.Basic;
import jakarta.persistence.Embeddable;

@Embeddable
public class DeliveryAllocationSize {
    @Basic
    private Integer size;

    public DeliveryAllocationSize() {
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        if (size < 0) throw new IllegalArgumentException("Size must be greater than 0");
        this.size = size;
    }
}
