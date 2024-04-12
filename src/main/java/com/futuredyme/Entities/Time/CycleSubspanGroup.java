package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Secondary.CycleSubspanGroupDto;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = CycleSubspanGroup.CYCLE_SUBSPAN_GROUP,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "cycleSubspanJoins")
        }
)
@Entity
@Table(name = "cycle_subspan_group")
@Audited
public class CycleSubspanGroup implements
        Comparable<CycleSubspanGroup>,
        CollectionEntity<CycleSubspanGroup, Long, CycleSubspanJoin, CycleSubspan>,
        SelfSerializing<CycleSubspanGroup, CycleSubspanGroupDto, Long> {
    public static final String CYCLE_SUBSPAN_GROUP = "cycleSubspanGroup";
    @Column(name = "size", nullable = false)
    private Integer size;
    @OneToMany(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY, mappedBy = "cycleSubspanGroup")
    private List<CycleSubspanJoin> cycleSubspanJoins = new ArrayList<>();
    @Id
    private Long id; // Generated from the constituent subspans at the moment of this object's instantiation.

    public CycleSubspanGroup(List<CycleSubspan> cycleSubspanList) {
        ArrayList<CycleSubspan> cycleSubspans = new ArrayList<>(cycleSubspanList);
        cycleSubspans.sort(Comparator.naturalOrder());
        this.id = (long) Objects.hash(cycleSubspans);
        cycleSubspanList.forEach(this::addCycleSubspanJoin);

    }

    private void addCycleSubspanJoin(CycleSubspan cycleSubspan) {
        CycleSubspanJoin cycleSubspanJoin = new CycleSubspanJoin(cycleSubspan, this);
        cycleSubspanJoins.add(cycleSubspanJoin);
        cycleSubspan.getCycleSubspanJoins().add(cycleSubspanJoin);

    }

    public CycleSubspanGroup() {
    }

    public List<CycleSubspanJoin> getCycleSubspanJoins() {
        return cycleSubspanJoins;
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

        CycleSubspan subspan_1_from_group_1 = timetablePeriods1.get(0);
        CycleSubspan subspan_1_from_group_2 = timetablePeriods2.get(0);
        CycleSubspan subspan_n_from_group_1 = timetablePeriods1.get(timetablePeriods1.size() - 1);
        CycleSubspan subspan_n_from_group_2 = timetablePeriods2.get(timetablePeriods2.size() - 1);

        int compareFirstPeriods = subspan_1_from_group_1.compareTo(subspan_1_from_group_2);
        int compareLastPeriods = subspan_n_from_group_1.compareTo(subspan_n_from_group_2);
        if (compareFirstPeriods == 0 && compareLastPeriods == 0) return 0;
        if (compareFirstPeriods != 0) return compareFirstPeriods;
        return compareLastPeriods;
    }

    public List<CycleSubspan> getCycleSubspansList() {
        return this.streamPeriods().toList();
    }

    public Long getId() {
        return id;
    }

    public Stream<CycleSubspan> streamPeriods() {
        return cycleSubspanJoins.stream().sorted().map(CycleSubspanJoin::getCycleSubspan);
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanGroup that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public String toString() {
        return "Lesson{" + "timetablePeriods=" + cycleSubspanJoins + ", length=" + getSize() + '}';
    }

    public Integer getSize() {
        if (size != null) return size;
        else return cycleSubspanJoins.size();
    }

    protected void setSize(Integer size) {
        this.size = size;
    }

    @PrePersist
    public void prePersist() {
        List<CycleSubspanJoin> list = cycleSubspanJoins.stream().sorted().toList();
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setJoinOrdinal(i+1);
        }
        this.setSize(cycleSubspanJoins.size());
    }

    public int getCycleDay() {
        return getCycleSubspansList().get(0).getZeroIndexedCycleDay();
    }

    public DayOfWeek getDayOfWeek() {
        if (cycleSubspanJoins.isEmpty())
            throw new IllegalStateException("Group missing joins: has no day of the week.");
        return cycleSubspanJoins.stream().findFirst().get().getCycleSubspan().getDayOfWeek();
    }

    public Cycle getParentCycle() {
        return cycleSubspanJoins.stream().findFirst().orElseThrow().getCycleSubspan().getParentCycle();
    }

    @Override
    public List<CycleSubspanJoin> getIntersectionItems() {
        return getCycleSubspanJoins();
    }

    @Override
    public CycleSubspanGroupDto convertToDto() {
        return CycleSubspanGroupDto.extract(this);
    }
}
