package com.futuredyme.Data.Generic.Roles.Party.Provider;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ClosureAttributes {
    @Column(name = "depth", nullable = false)
    private Integer depth = 1;
    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public ClosureAttributes() {
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }
}