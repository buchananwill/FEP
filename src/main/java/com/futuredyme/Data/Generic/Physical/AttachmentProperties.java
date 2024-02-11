package com.futuredyme.Data.Generic.Physical;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class AttachmentProperties {
    @Column(name = "time_to_attach")
    private Integer timeToAttachMs = 0;

    @Column(name = "time_to_detach_ms")
    private Integer timeToDetachMs = 0;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    public Integer getTimeToDetachMs() {
        return timeToDetachMs;
    }

    public void setTimeToDetachMs(Integer timeToDetachMs) {
        this.timeToDetachMs = timeToDetachMs;
    }

    public Integer getTimeToAttachMs() {
        return timeToAttachMs;
    }

    public void setTimeToAttachMs(Integer timeToAttachMs) {
        this.timeToAttachMs = timeToAttachMs;
    }
}