package com.futuredyme.Data.Generic.Physical;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** TODO Remove this class and related manufacturing models that have no purpose in service business administration?
 * */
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

    public AttachmentProperties setWeighting(Float weighting) {
        this.weighting = weighting;
        return this;
    }

    public Integer getTimeToDetachMs() {
        return timeToDetachMs;
    }

    public AttachmentProperties setTimeToDetachMs(Integer timeToDetachMs) {
        this.timeToDetachMs = timeToDetachMs;
        return this;
    }

    public Integer getTimeToAttachMs() {
        return timeToAttachMs;
    }

    public AttachmentProperties setTimeToAttachMs(Integer timeToAttachMs) {
        this.timeToAttachMs = timeToAttachMs;
        return this;
    }
}