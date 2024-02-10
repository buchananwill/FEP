package com.futuredyme.Data.Generic.Physical;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Attachment {
    @Column(name = "time_to_attach")
    private Long timeToAttachMs = 0L;

    @Column(name = "time_to_detach_ms")
    private Long timeToDetachMs = 0L;

    public Long getTimeToDetachMs() {
        return timeToDetachMs;
    }

    public void setTimeToDetachMs(Long timeToDetachMs) {
        this.timeToDetachMs = timeToDetachMs;
    }

    public Long getTimeToAttachMs() {
        return timeToAttachMs;
    }

    public void setTimeToAttachMs(Long timeToAttachMs) {
        this.timeToAttachMs = timeToAttachMs;
    }
}