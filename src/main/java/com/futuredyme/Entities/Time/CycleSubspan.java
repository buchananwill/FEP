package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.envers.Audited;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@NamedEntityGraph(
        name = CycleSubspan.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "timeSpan", subgraph = "timeSpan.subgraph"),
                @NamedAttributeNode(value = "parentCycle"),
                @NamedAttributeNode(value = "description"),
                @NamedAttributeNode(value = "zeroIndexedCycleDay"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "timeSpan.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "startTimeDivision"),
                                @NamedAttributeNode(value = "endTimeDivision")
                        }
                )
        }
)

@Entity
@Table(name = "cycle_subspan")
@Audited
public class CycleSubspan implements Comparable<CycleSubspan>, LongIdentifiable, SelfSerializing<CycleSubspan, CycleSubspanDto, Long>, EntityWithType<CycleSubspan, TimeSpan, TimeSpanDto> {

    public static final String GRAPH = "cycleSubspansAndTimeSpansAndParentCycle";
    public static final String CAMEL_CASE = "cycleSubspan";
    @Basic
    @Id
    private Long id; // persistence ID - generated from content of the object at inception.

    public void setTimeSpan(TimeSpan timeSpan) {
        this.timeSpan = timeSpan;
    }

    @ManyToOne (cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @NotNull
    private TimeSpan timeSpan;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_id")
    private Cycle parentCycle;
    @Basic
    private String description;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "cycleSubspan")
    private Set<CycleSubspanJoin> cycleSubspanJoins = new HashSet<>();
    @Transient
    private CycleSubspanGroup singletonGroup = null;
    @Basic
    @NotNull
    private int zeroIndexedCycleDay;
    public CycleSubspan(TimeSpan timeSpan, int zeroIndexedDayNumber, String description, Cycle parentCycle) {
        this.setParentCycle(parentCycle);
        this.timeSpan = timeSpan;
        zeroIndexedCycleDay = zeroIndexedDayNumber;
        this.setDescription(description);
        this.id = (long) (Objects.hash(timeSpan, zeroIndexedDayNumber, parentCycle));
    }



    public CycleSubspan() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public int compareTo(@NotNull @org.jetbrains.annotations.NotNull CycleSubspan other) {
        if (this.equals(other)) return 0;

        if (this.getZeroIndexedCycleDay() != other.getZeroIndexedCycleDay())
            return this.getZeroIndexedCycleDay() - other.getZeroIndexedCycleDay();
        else return this.getTimeSpan().compareTo(other.getTimeSpan());

    }

    public int getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay;
    }

    public TimeSpan getTimeSpan() {
        return timeSpan;
    }

    public Long getId() {
        return id;
    }

    public Cycle getParentCycle() {
        return parentCycle;
    }

    private void setParentCycle(Cycle parentCycle) {
        this.parentCycle = parentCycle;
    }

    public Duration getDuration() {
        return Duration.between(getTimeSpan().getStartTime(), getTimeSpan().getEndTime());
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(timeSpan, zeroIndexedCycleDay, parentCycle);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof CycleSubspan other) {
        if (this.id != null && other.getId() != null) return this.id.equals(other.getId());
        else return
                this.getZeroIndexedCycleDay() == other.getZeroIndexedCycleDay() &&
                        this.timeSpan.equals(other.getTimeSpan()) &&
                            this.parentCycle.equals(other.getParentCycle());
        } else return false;
    }

    @Override
    public String toString() {
        return "Week " + getZeroIndexedWeekNumber() + " " + getDayOfWeek() + ": " + getStartTime() + "-" + getEndTime();
    }

    public int getZeroIndexedWeekNumber() {
        return zeroIndexedCycleDay / DayOfWeek.values().length;
    }

    public DayOfWeek getDayOfWeek() {
        int valueOfCycleStartDay = parentCycle.getCycleDayZero().getValue();
        return DayOfWeek.of((zeroIndexedCycleDay + valueOfCycleStartDay) % 7);
    }

    public LocalTime getStartTime() {
        return timeSpan.getStartTime();
    }

    public LocalTime getEndTime() {
        return timeSpan.getEndTime();
    }

    public Set<CycleSubspanJoin> getCycleSubspanJoins() {
        return cycleSubspanJoins;
    }

    public CycleSubspanGroup getSingletonGroup() {
        if (singletonGroup == null)
                singletonGroup = cycleSubspanJoins.stream().filter(cycleSubspanJoin -> cycleSubspanJoin.getCycleSubspanGroup().getSize()==1).findFirst().orElseThrow().getCycleSubspanGroup();
        return singletonGroup;
    }

    @Override
    public CycleSubspanDto convertToDto() {
        return CycleSubspanDto.extract(this);
    }

    @Override
    public TimeSpan getType() {
        return getTimeSpan();
    }

    @Override
    public void setType(TimeSpan type) {
        // BLANK AS CYCLESUBSPANS ARE CONSIDERED BOUND TO THEIR TIMESPAN
    }
}
