package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocation;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CycleSubspanGroupSnapshot;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.Cache.CycleModel;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = "completeCycleModel",
        attributeNodes = {
                @NamedAttributeNode(value = "cycleSubspans", subgraph = "cycleSubspansGraph"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "cycleSubspansGraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "cycleSubspanJoins", subgraph = "cycleSubspanJoinsGraph"),
                                @NamedAttributeNode(value = "timeSpan", subgraph = "timeSpanGraph"),
                                @NamedAttributeNode(value = "cycle"),
                        }

                ),

                @NamedSubgraph(
                        name = "cycleSubspanJoinsGraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroupGraph"),
                                @NamedAttributeNode(value = "cycleSubspan")
                        }
                        ),
                @NamedSubgraph(
                        name = "cycleSubspanGroupGraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "cycleSubspanJoins")
                        }
                ),
                @NamedSubgraph(
                        name = "timeSpanGraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "startTimeDivision"),
                                @NamedAttributeNode(value = "endTimeDivision")
                        }
                )
        }
)

@Entity
@Audited
public class Cycle implements CycleModel, SelfSerializing<Cycle, CycleDto, Long> {

    @Transient
    private final Map<Integer, List<CycleSubspan>> dayOrdinalCacheMap = new HashMap<>();

    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(cascade = {CascadeType.REMOVE, CascadeType.PERSIST}, mappedBy = "cycle", fetch = FetchType.LAZY, orphanRemoval = true)
//    @Fetch(FetchMode.SUBSELECT)
    private List<CycleSubspan> cycleSubspans = new ArrayList<>();

    @Column(name = "cycle_length_in_weeks")
    private Integer cycleLengthInWeeks;

    @Column(name = "cycle_day_zero")
    private DayOfWeek cycleDayZero;
    @Column(name = "max_group_size", nullable = false)
    private Integer maxGroupSize = 2;

    @OneToMany(mappedBy = "cycle", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Schedule> schedules = new ArrayList<>();

    @OneToMany(mappedBy = "cycle", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<StaticDeliveryAllocation> staticDeliveryAllocations = new ArrayList<>();

    public Cycle(int cycleLengthInWeeks) {
        setCycleLengthInWeeks(cycleLengthInWeeks);
    }

    public Cycle(int cycleLengthInWeeks, DayOfWeek cycleDayZero) {
        this.cycleLengthInWeeks = cycleLengthInWeeks;
        this.cycleDayZero = cycleDayZero;
    }

    public Cycle() {
    }

    public List<StaticDeliveryAllocation> getStaticDeliveryAllocations() {
        return staticDeliveryAllocations;
    }

    public void setStaticDeliveryAllocations(List<StaticDeliveryAllocation> staticDeliveryAllocations) {
        this.staticDeliveryAllocations = staticDeliveryAllocations;
    }

    public List<Schedule> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<Schedule> schedules) {
        this.schedules = schedules;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cycle cycle)) return false;
        return Objects.equals(id, cycle.getId());

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public CycleDto convertToDto() {
        return new CycleDto(
                getId(),
                getCycleLengthInDays(),
                getCycleDayZero(),
                getMaxGroupSize(),
                getCycleLengthInWeeks(),
                getValidCycleSubspanGroupSizes().stream().sorted(Comparator.comparing(Integer::intValue)).toList()
        );
    }

    public DayOfWeek getCycleDayZero() {
        return cycleDayZero;
    }

    /**
     * Need to create a view to compute this.
     * */
    @Deprecated
    public Integer getMaxGroupSize() {
        return maxGroupSize;
    }

    @Override
    public List<CycleSubspan> getCycleSubSpans() {
        return cycleSubspans;
    }

    @Override
    public Stream<CycleSubspan> stream() {
        return cycleSubspans.stream().sorted();
    }

    @Override
    public int getCycleLengthInWeeks() {
        return cycleLengthInWeeks;
    }

    public void setCycleLengthInWeeks(Integer cycleLengthInWeeks) {
        this.cycleLengthInWeeks = cycleLengthInWeeks;
    }

    @Override
    public Integer getCycleLengthInDays() {
        return cycleLengthInWeeks * 7;
    }

    @Override
    public long getCycleLengthInSeconds() {
        return Duration.ofDays(getCycleLengthInDays()).toSeconds();
    }

    public Set<Integer> getValidCycleSubspanGroupSizes() {
        return getCycleSubSpans().stream()
                .map(CycleSubspan::getCycleSubspanJoins)
                .flatMap(List::stream)
                .map(CycleSubspanJoin::getCycleSubspanGroup)
                .map(CycleSubspanGroup::getSize)
                .collect(Collectors.toSet());
    }

    @Override
    public List<CycleSubspanGroup> getValidCycleSubspanGroups() {
        List<CycleSubspanGroup> cycleSubspanGroups = new ArrayList<>();
        for (CycleSubspan cycleSubspan : cycleSubspans) {
            List<CycleSubspanJoin> cycleSubspanJoins = cycleSubspan.getCycleSubspanJoins();
            for (CycleSubspanJoin cycleSubspanJoin : cycleSubspanJoins) {
                CycleSubspanGroup cycleSubspanGroup = cycleSubspanJoin.getCycleSubspanGroup();
                cycleSubspanGroups.add(cycleSubspanGroup);
            }
        }
        return cycleSubspanGroups;
    }

    @Override
    public DayOfWeek getCycleStartDay() {
        return cycleDayZero;
    }

    public void setCycleStartDay(DayOfWeek cycleDayZero) {
        this.cycleDayZero = cycleDayZero;
    }

    @Deprecated
    public void setMaxGroupSize(Integer maxGroupSize) {
        this.maxGroupSize = maxGroupSize;
    }

    public void createCycleSubspanGroupSnapshotList(FeasibilityReport feasibilityReport) {
        new HashSet<>(getValidCycleSubspanGroups()).stream()
                .collect(Collectors.groupingBy(CycleSubspanGroup::getSize))
                .forEach((key, value) -> new CycleSubspanGroupSnapshot(new IntegerScalarProduct(value.size(), key), feasibilityReport));

    }

    public Integer getDayOrdinal(CycleSubspan cycleSubspan) {
        return dayOrdinalCacheMap.computeIfAbsent(cycleSubspan.getZeroIndexedCycleDay(), k -> filterDayList(cycleSubspan)).indexOf(cycleSubspan);
    }

    private List<CycleSubspan> filterDayList(CycleSubspan cycleSubspan) {
        return getCycleSubSpans().stream().filter(cs -> cs.getZeroIndexedCycleDay().equals(cycleSubspan.getZeroIndexedCycleDay()))
                .sorted()
                .toList();
    }

    public CycleSubspan createCycleSubspan(TimeSpan timeSpan, int dayNumber, String name) {
        CycleSubspan cycleSubspan = new CycleSubspan(timeSpan, dayNumber, name, this);
        this.cycleSubspans.add(cycleSubspan);
        voidOrdinalCacheMap(dayNumber);
        return cycleSubspan;
    }

    private void voidOrdinalCacheMap(int dayNumber) {
        dayOrdinalCacheMap.remove(dayNumber);
    }
}
