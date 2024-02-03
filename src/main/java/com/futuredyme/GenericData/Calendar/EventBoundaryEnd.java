package com.futuredyme.GenericData.Calendar;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("E")
@Audited
public class EventBoundaryEnd extends EventBoundary {
    protected EventBoundaryEnd() {
    }

    public EventBoundaryEnd(Event event, LocalDateTime instant) {
        super(event, instant);
    }

    @Override
    public boolean isStart() {
        return false;
    }
}