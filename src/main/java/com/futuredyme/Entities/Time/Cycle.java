package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.EducationScheduling.Functions.CycleModel;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.hibernate.envers.Audited;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.*;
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
                                @NamedAttributeNode(value = "parentCycle"),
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

    private static final Comparator<CycleSubspanGroup> treeOrderComparator = Comparator
            .comparing(CycleSubspanGroup::getSize)
            .thenComparing(CycleSubspanGroup::compareTo);
    @Id
    @GeneratedValue
    private Long id;
    @OneToMany(cascade = {CascadeType.REMOVE}, mappedBy = "parentCycle", fetch = FetchType.LAZY, orphanRemoval = true)
    private List<CycleSubspan> cycleSubspans = new ArrayList<>();

    private Integer cycleLengthInDays;
    private DayOfWeek cycleDayZero;

    @Column(name = "max_group_size", nullable = false)
    private Integer maxGroupSize = 2;

    @Transient
    private Set<Integer> validCycleSubspanGroupSizes = new HashSet<>();

    public Integer getMaxGroupSize() {
        return maxGroupSize;
    }

    public void setMaxGroupSize(Integer maxGroupSize) {
        this.maxGroupSize = maxGroupSize;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cycle cycle)) return false;
        if (id != null && cycle.getId() != null) return Objects.equals(id, cycle.id);
        return cycleLengthInDays.equals(cycle.getCycleLengthInDays()) && cycleDayZero == cycle.cycleDayZero;
    }

    /**
     * The hashcode uses these two data fields so that {@link CycleSubspan} has a reproducible hashcode/ID.
     * */
    @Override
    public int hashCode() {
        return Objects.hash(cycleLengthInDays, cycleDayZero);
    }

    public Cycle(int cycleLengthInDays) {
        setCycleLengthInDays(cycleLengthInDays);
    }

    public Cycle(int cycleLengthInDays, DayOfWeek cycleDayZero) {
        this.cycleLengthInDays = cycleLengthInDays;
        this.cycleDayZero = cycleDayZero;
    }

    public Cycle() {
    }

    @Override
    public DayOfWeek getCycleStartDay() {
        return cycleDayZero;
    }

    public void addCycleSubspan(CycleSubspan period) {
        if (!period.getParentCycle().equals(this)) throw new IllegalArgumentException("Can only accept periods with this as parent.");
        cycleSubspans.add(period);
    }

    public void addValidSubspanGroupSize(int validLessonTimeSize) {
        validCycleSubspanGroupSizes.add(validLessonTimeSize);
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
        return cycleLengthInDays / DayOfWeek.values().length;
    }

    @Override
    public Integer getCycleLengthInDays() {
        return cycleLengthInDays;
    }

    public void setCycleLengthInDays(Integer cycleLengthInDays) {
        this.cycleLengthInDays = cycleLengthInDays;
    }

    @Override
    public long getCycleLengthInSeconds() {
        return Duration.ofDays(getCycleLengthInDays()).toSeconds();
    }

    public Set<Integer> getValidCycleSubspanGroupSizes() {
        return new HashSet<>(validCycleSubspanGroupSizes);
    }

    @Override
    public List<CycleSubspanGroup> getValidCycleSubspanGroups() {
//        TreeSet<CycleSubspanGroup> cycleSubspanGroups = new TreeSet<>(treeOrderComparator);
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


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DayOfWeek getCycleDayZero() {
        return cycleDayZero;
    }

    public void setCycleStartDay(DayOfWeek cycleDayZero) {
        this.cycleDayZero = cycleDayZero;
    }


    @Override
    public CycleDto convertToDto() {
        return new CycleDto(
                getId(),
                getCycleLengthInDays(),
                getCycleDayZero(),
                getMaxGroupSize()
        );
    }
}
