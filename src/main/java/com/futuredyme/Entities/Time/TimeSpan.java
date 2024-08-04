package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.TypeFor;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

/**
 * Hashcode and Equals revert to the database ID after this is assigned. Hash-based collections should be avoided if an entity will be persisted mid-session.
 * The purpose of TimeSpan is to quantise days to the minimum number of boundaries that exist between periodic events.
 * TimeSpans are STRICTLY non-overlapping.
 * If your days have heterogeneous-seeming subdivisions,
 * where divisions on two different days start at the same time, but end at different times,
 * use a smaller division, and group them using the composed-class "periodic".
 */
@Entity
@Table(name = "time_span", uniqueConstraints = {
        @UniqueConstraint(name = "uc_timespan_start_time_id", columnNames = {"start_time_division_id", "end_time_division_id"})
})
@Audited
public class TimeSpan implements Comparable<TimeSpan>, TypeFor<CycleSubspan, TimeSpan, TimeSpanDto> {

    @GeneratedValue
    @Id
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinColumn(name = "start_time_division_id")
    private TimeDivision startTimeDivision;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinColumn(name = "end_time_division_id")
    private TimeDivision endTimeDivision;

    @OneToMany(mappedBy = "timeSpan", fetch = FetchType.LAZY)
    private Collection<CycleSubspan> cycleSubspans = new ArrayList<>();

    @Column(name = "name")
    private String name;

    public TimeSpan(TimeDivision startTimeDivision, TimeDivision endTimeDivision, String name) {
        this.startTimeDivision = startTimeDivision;
        this.endTimeDivision = endTimeDivision;
        this.name = name;
    }

    public TimeSpan(LocalTime startTimeDivision, LocalTime endTimeDivision) {
        if (startTimeDivision.isAfter(endTimeDivision)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        this.startTimeDivision = TimeDivision.Factory.getTimeDivision(startTimeDivision);
        this.endTimeDivision = TimeDivision.Factory.getTimeDivision(endTimeDivision);
    }


    public TimeSpan() {
    }

    public LocalTime getStartTime() {
        return startTimeDivision.getInstant();
    }

    public void setStartTime(LocalTime startTime) {
        this.startTimeDivision = TimeDivision.Factory.getTimeDivision(startTime);
    }

    public LocalTime getEndTime() {
        return endTimeDivision.getInstant();
    }

    public void setEndTime(LocalTime endTime) {
        this.endTimeDivision = TimeDivision.Factory.getTimeDivision(endTime);
    }

    /**
     * In a TimeSpan, compareTo is only considering the starting time.
     * */
    @Override
    public int compareTo(@NotNull TimeSpan other) {
        if (this.equals(other)) return 0;
        int startTimeComparison = this.startTimeDivision.compareTo(other.getStartTimeDivision());
        if (startTimeComparison != 0) return startTimeComparison;
        return this.endTimeDivision.compareTo(other.getEndTimeDivision());
    }

    public TimeDivision getStartTimeDivision() {
        return startTimeDivision;
    }

    protected void setStartTimeDivision(TimeDivision startTimeDivision) {
        this.startTimeDivision = startTimeDivision;
    }

    public TimeDivision getEndTimeDivision() {
        return endTimeDivision;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    protected void setEndTimeDivision(TimeDivision endTimeDivision) {
        this.endTimeDivision = endTimeDivision;
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(startTimeDivision, endTimeDivision);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TimeSpan that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        else
            return this.startTimeDivision.equals(that.getStartTimeDivision()) && endTimeDivision.equals(that.getEndTimeDivision());
    }

    public Collection<CycleSubspan> getCycleSubspans() {
        return cycleSubspans;
    }

    public void setCycleSubspans(Collection<CycleSubspan> cycleSubspan) {
        this.cycleSubspans = cycleSubspan;
    }

    @Override
    public TimeSpanDto convertToDto() {
        return new TimeSpanDto(
                getId(),
                getStartTimeDivision().getId(),
                getStartTimeDivision().getInstant(),
                getEndTimeDivision().getId(),
                getEndTimeDivision().getInstant(),
                getName()
        );
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Collection<CycleSubspan> getEntities() {
        return null;
    }
}
