package com.futuredyme.EntityViews.time;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Table(name = "cycle_subspan_start_end_time_view")
@Entity
@Immutable
public class CycleSubspanView implements LongIdentifiable {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "cycle_id")
    private Long cycleId;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "name")
    private String name;

    @Column(name = "zero_indexed_cycle_day")
    private Integer zeroIndexedCycleDay;

    @Column(name = "cycle_day_zero")
    private Short cycleDayZero;

    public Short getCycleDayZero() {
        return cycleDayZero;
    }

    public Long getCycleId() {
        return cycleId;
    }

    public Long getId() {
        return id;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getName() {
        return name;
    }

    public Integer getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay;
    }

    // TODO implement this???
    public Integer getDayOrdinal() {
        return -1;
    }

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.of(1+(getCycleDayZero()+getZeroIndexedCycleDay()) % 7);
    }

}
