package com.futuredyme.Entities.Time;

import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Formula;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;

import static com.futuredyme.Utils.Maths.correctToZeroIndexing;

@NamedEntityGraph(
        name = CycleSubspan.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "timeSpan", subgraph = "timeSpan.subgraph"),
                @NamedAttributeNode(value = "cycle"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "zeroIndexedCycleDay"),
                @NamedAttributeNode(value = "cycleSubspanJoins", subgraph = "cycleSubspanJoin.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "timeSpan.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "startTimeDivision"),
                                @NamedAttributeNode(value = "endTimeDivision")
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspanJoin.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "cycleSubspanGroup"),
                        }
                )
        }
)
@Entity
@Table(name = "cycle_subspan", uniqueConstraints = {
        @UniqueConstraint(name = "uc_cycle_subspan_time_span_id", columnNames = {"time_span_id", "zero_indexed_cycle_day", "cycle_id"})
})
@Audited
public class CycleSubspan implements
        Comparable<CycleSubspan>,
        LongIdentifiable,
        SelfSerializing<CycleSubspan, CycleSubspanDto, Long>,
        EntityWithType<CycleSubspan, TimeSpan, TimeSpanDto>, Nameable
{

    public static final String GRAPH = "cycleSubspansAndTimeSpansAndCycle";
    public static final String CAMEL_CASE = "cycleSubspan";

    @Getter
    @Basic
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cycle_subspan_seq")
    @SequenceGenerator(name = "cycle_subspan_seq", sequenceName = "cycle_subspan_seq", allocationSize = 1)
    private Long id;

    @Setter
    @Getter
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST})
    @NotNull
    private TimeSpan timeSpan;

    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_id")
    private Cycle cycle;

    @Getter
    @Setter
    @Basic
    private String name;

    @Getter
    @OneToMany(cascade = CascadeType.REMOVE, fetch = FetchType.LAZY, mappedBy = "cycleSubspan")
    @Fetch(FetchMode.SUBSELECT)
    private List<CycleSubspanJoin> cycleSubspanJoins = new ArrayList<>();

    @Formula("""
            (select csi.cycle_subspan_index from cycle_subspan_index csi 
            where csi.id = id)
            """)
    @NotAudited
    private Long cycleSubspanIndex;

    @Transient
    private CycleSubspanGroup singletonGroup = null;

    @Getter
    @Basic
    @Column(name = "zero_indexed_cycle_day")
    @NotNull
    private Integer zeroIndexedCycleDay;

    public CycleSubspan(TimeSpan timeSpan, int zeroIndexedDayNumber, String name, Cycle cycle) {
        this.setCycle(cycle);
        this.timeSpan = timeSpan;
        zeroIndexedCycleDay = zeroIndexedDayNumber;
        this.setName(name);
    }
    public CycleSubspan() {
    }

    @Override
    public int compareTo(@NotNull @org.jetbrains.annotations.NotNull CycleSubspan other) {
        if (this.equals(other)) return 0;

        if (!this.getZeroIndexedCycleDay().equals(other.getZeroIndexedCycleDay()))
            return this.getZeroIndexedCycleDay() - other.getZeroIndexedCycleDay();
        else return this.getTimeSpan().compareTo(other.getTimeSpan());

    }

    private void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public Duration getDuration() {
        return Duration.between(getTimeSpan().getStartTime(), getTimeSpan().getEndTime());
    }

    @Override
    public int hashCode() {

            return Objects.hash(timeSpan, zeroIndexedCycleDay, cycle);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof CycleSubspan other) {
        if (this.id != null && other.getId() != null) return this.id.equals(other.getId());
        else return
                this.getZeroIndexedCycleDay().equals(other.getZeroIndexedCycleDay()) &&
                        this.timeSpan.equals(other.getTimeSpan()) &&
                            this.cycle.equals(other.getCycle());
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
        int valueOfCycleStartDay = cycle.getCycleDayZero().getValue();
        return DayOfWeek.of((zeroIndexedCycleDay + valueOfCycleStartDay) % 7);
    }

    public LocalTime getStartTime() {
        return timeSpan.getStartTime();
    }

    public LocalTime getEndTime() {
        return timeSpan.getEndTime();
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
        if (this.timeSpan != null) {
            this.timeSpan.getCycleSubspans().remove(this);
        }
        this.timeSpan = type;
        type.getCycleSubspans().add(this);
    }

    public Integer getDayOrdinal() {
        return getCycle().getDayOrdinal(this);
    }

    public boolean overlapsWith(LocalTime startTime, LocalTime endTime, Integer zeroIndexedCycleDay) {
        return zeroIndexedCycleDay.equals(getZeroIndexedCycleDay()) && startTime.isBefore(getEndTime()) && endTime.isAfter(getStartTime());
    }

    public short getIndex() {
        long index = getCycleSubspanIndex(); // CONVERT TO ZERO-INDEX
        if (AuctionHouseStateShort.indexExceedsShortRange(index)) throw new IllegalArgumentException("CycleSubspan index exceeds short range. Cannot cast.");
        return (short) index;
    }

    public long getCycleSubspanIndex() {
        return correctToZeroIndexing(cycleSubspanIndex);
    }

}
