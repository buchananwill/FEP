package com.futuredyme.Data.Generic.Scheduling.Models;

import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = EntityGraphNames.CYCLE_SUBSPAN_GROUP,
        attributeNodes = {
                @NamedAttributeNode(value = "cycleSubspanGroupId"),
                @NamedAttributeNode(value = "cycleSubspanJoins")
        }
)
@Entity
public class CycleSubspanGroup implements Comparable<CycleSubspanGroup> {


    @OneToMany(cascade = {CascadeType.MERGE}, fetch = FetchType.LAZY, mappedBy = "cycleSubspanGroup")
    private Set<CycleSubspanJoin> cycleSubspanJoins = new HashSet<>();

    @Id
    private Long cycleSubspanGroupId; // Generated from the constituent subspans at the moment of this object's instantiation.

    public CycleSubspanGroup(List<CycleSubspan> periods) {
        ArrayList<CycleSubspan> cycleSubspans = new ArrayList<>(periods);
        cycleSubspans.sort(Comparator.naturalOrder());
        this.cycleSubspanGroupId = (long) Objects.hash(cycleSubspans);
        periods.forEach(this::addCycleSubspanJoin);

    }

    private void addCycleSubspanJoin(CycleSubspan cycleSubspan) {
        CycleSubspanJoin cycleSubspanJoin = new CycleSubspanJoin(cycleSubspan, this);
        cycleSubspanJoins.add(cycleSubspanJoin);
        cycleSubspan.getCycleSubspanJoins().add(cycleSubspanJoin);

    }


    public CycleSubspanGroup() {
    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ofSeconds(0);
        for (CycleSubspanJoin cycleSubspanJoin : this.cycleSubspanJoins) {
            totalDuration = totalDuration.plus(cycleSubspanJoin.getCycleSubspan().getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return getCycleSubSpans().stream().sorted().toList().get(0).getStartTime();
    }

    public Set<CycleSubspan> getCycleSubSpans() {
        return cycleSubspanJoins.stream().map(CycleSubspanJoin::getCycleSubspan).collect(Collectors.toSet());
    }

    public LocalTime getEndTime() {
        List<CycleSubspan> periodList = getCycleSubSpans().stream().sorted().toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(CycleSubspanGroup otherCycleSubspanGroup) {
        if (otherCycleSubspanGroup.equals(this)) return 0;
        List<CycleSubspan> timetablePeriods1 = getCycleSubspansList();
        List<CycleSubspan> timetablePeriods2 = otherCycleSubspanGroup.getCycleSubspansList();

        CycleSubspan period_1_from_combi_1 = timetablePeriods1.get(0);
        CycleSubspan period_1_from_combi_2 = timetablePeriods2.get(0);
        CycleSubspan period_n_from_combi_1 = timetablePeriods1.get(timetablePeriods1.size() - 1);
        CycleSubspan period_n_from_combi_2 = timetablePeriods2.get(timetablePeriods2.size() - 1);

        int compareFirstPeriods = period_1_from_combi_1.compareTo(period_1_from_combi_2);
        int compareLastPeriods = period_n_from_combi_1.compareTo(period_n_from_combi_2);
        if (compareFirstPeriods == 0 && compareLastPeriods == 0) return 0;
        if (compareFirstPeriods != 0) return compareFirstPeriods;
        return compareLastPeriods;
    }

    public List<CycleSubspan> getCycleSubspansList() {
        return this.streamPeriods().toList();
    }

    public Stream<CycleSubspan> streamPeriods() {
        return cycleSubspanJoins.stream().map(CycleSubspanJoin::getCycleSubspan);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanGroupId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanGroup that)) return false;
        return Objects.equals(cycleSubspanGroupId, that.getCycleSubspanGroupId());
    }

    @Override
    public String toString() {
        return "Lesson{" + "timetablePeriods=" + cycleSubspanJoins + ", length=" + getSize() + '}';
    }

    public int getSize() {
        return cycleSubspanJoins.size();
    }

    public int getCycleDay() {
        return getCycleSubspansList().get(0).getZeroIndexedCycleDay();
    }

    public Long getCycleSubspanGroupId() {
        return cycleSubspanGroupId;
    }

    public void setCycleSubspanGroupId(Long combinedCycleTimeSpanId) {
        this.cycleSubspanGroupId = combinedCycleTimeSpanId;
    }

    public DayOfWeek getDayOfWeek() {
        if (cycleSubspanJoins.isEmpty())
            throw new IllegalStateException("Group missing joins: has no day of the week.");
        return cycleSubspanJoins.stream().findFirst().get().getCycleSubspan().getDayOfWeek();
    }
}
