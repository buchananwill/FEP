package com.futuredyme.Data.Generic.ServiceScheduling.Schema;

import jakarta.persistence.Basic;
import jakarta.persistence.Embeddable;

@Embeddable
public class SpanAllocationSize {
    @Basic
    private Integer size;

    public SpanAllocationSize() {
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        if (size < 0) throw new IllegalArgumentException("Size must be greater than 0");
        this.size = size;
    }
}
